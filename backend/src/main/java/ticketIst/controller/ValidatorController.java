package ticketIst.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ticketIst.dto.TicketDto;
import ticketIst.dto.UserDTO;
import ticketIst.model.Ticket;
import ticketIst.service.UserService;
import ticketIst.service.ValidatorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class ValidatorController {
    private static final Logger logger = LoggerFactory.getLogger(ValidatorController.class);

    private final ValidatorService validatorService;
    private final UserService userService;

    @Autowired
    public ValidatorController(ValidatorService validatorService, UserService userService) {
        this.validatorService = validatorService;
        this.userService = userService;
    }

    @PostMapping("/loginAsValidator")
    public ResponseEntity<String> login(@RequestBody UserDTO userDTO,HttpServletRequest request ,HttpServletResponse response) {
         // Sanitize inputs to prevent malicious input
         String username = userDTO.getUsername().trim();
         String password = userDTO.getPassword().trim(); 
 
         // Ensure username and password are not empty and meet certain length constraints
         if (username.isEmpty() || password.isEmpty()) {
             logger.warn("Username or password is empty.");
             return ResponseEntity.badRequest().body("Username or password cannot be empty.");
         }

        boolean success = validatorService.login(userDTO.getUsername(), userDTO.getPassword());
        if (success) {
            UserDTO userDetails = userService.findUserByUsername(userDTO.getUsername());

            HttpSession session = request.getSession(true);
            session.setAttribute("userId", userDetails.getId());
            session.setAttribute("username", userDetails.getUsername());
            session.setMaxInactiveInterval(30*60);
            
            Cookie sessionCookie = new Cookie("JSESSIONID", session.getId());
            sessionCookie.setHttpOnly(false);
            sessionCookie.setSecure(false);  // Set to true if using HTTPS
            sessionCookie.setPath("/");
            sessionCookie.setMaxAge(30 * 60);
            sessionCookie.setDomain("127.0.0.1");
            
            response.setHeader("Set-Cookie", "JSESSIONID=" + session.getId() + "; Path=/; SameSite=None; Secure");
            response.addCookie(sessionCookie);

            logger.info("Validator logged in successfully. Session ID: {}", session.getId());
            return ResponseEntity.ok("Welcome back.");
        } else {
            if (validatorService.isLockedOut(userDTO.getUsername())) {
                logger.warn("Too many failed login attempts for user {}.", userDTO.getUsername());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many failed login attempts. Please try again later.");
            }
            logger.warn("Failed to login user {}.", userDTO.getUsername());
            return ResponseEntity.badRequest().body("Failed to login user.");
        } 
    }

    @PostMapping("/createTicket")
    public ResponseEntity<String> createTicket(@RequestBody TicketDto ticketDto, HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            logger.warn("User is not logged in.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
        }

        int validatorId = (int) session.getAttribute("userId");

        try {
            if (ticketDto == null) {
                logger.warn("Invalid ticket data.");
                return ResponseEntity.badRequest().body("Invalid ticket data.");
            }
            
            if (ticketDto.getEventId() <= 0 || ticketDto.getPrice() == null || ticketDto.getPrice().isEmpty()) {
                logger.warn("Event ID and Price are required.");
                return ResponseEntity.badRequest().body("Event ID and Price are required.");
            }
            boolean isCreated = validatorService.createTicket(ticketDto, validatorId);
    
            if (isCreated) {
                logger.info("Ticket created successfully.");
                return ResponseEntity.ok("Ticket created successfully.");
            } else {
                logger.warn("Failed to create the ticket.");
                return ResponseEntity.badRequest().body("Failed to create the ticket.");
            }
        } catch (Exception e) {
            logger.error("An error occurred while creating the ticket: {}", e.getMessage());
            return ResponseEntity.status(500).body("An error occurred while creating the ticket: " + e.getMessage());
        }
    }

    @GetMapping("/getTicket/{ticketId}")
    public ResponseEntity<?> getTicket(@PathVariable int ticketId) {
        Ticket ticket = validatorService.findTicketById(ticketId);
        if (ticket == null) {
            logger.warn("Ticket not found with ID {}", ticketId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ticket not found.");
        }
        logger.info("Ticket found with ID {}", ticketId);
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/validateTicket/{ticketId}")
    public ResponseEntity<?> validateTicket(@PathVariable int ticketId) {
        if (ticketId <= 0) {
            logger.warn("Invalid ticket ID {}", ticketId);
            return ResponseEntity.badRequest().body("Invalid ticket ID");
        }
        try {
            TicketDto ticketDto = validatorService.validateTicket(ticketId);
            TicketDto preFinalTicketDto = validatorService.transformValidationCodeInClientVerificationCode(ticketDto);
            TicketDto finalTicketDto = validatorService.getOwnerPhoneNumber(ticketDto, ticketId);
            logger.info("Ticket validated successfully with ID {}", ticketId);
            return ResponseEntity.ok(finalTicketDto);
        } catch (IllegalArgumentException e) {
            logger.warn("Validation failed for ticket ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("An error occurred while validating the ticket with ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while validating the ticket.");
        }
    }

    @PostMapping("/tickTicket/{ticketId}")
    public ResponseEntity<?> tickTicket(@PathVariable int ticketId) {
        if (ticketId <= 0 ) {
            logger.warn("Invalid ticket ID {}", ticketId);
            return ResponseEntity.badRequest().body("Invalid ticket ID");
        }
        try {
            validatorService.markAsUsed(ticketId);
            logger.info("Ticket validated successfully with ID {}", ticketId);
            return ResponseEntity.ok("Ticket validated successfully!");
        } catch (IllegalArgumentException e) {
            logger.warn("Validation failed for ticket ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("An error occurred while validating the ticket with ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while validating the ticket.");
        }
    }


}
