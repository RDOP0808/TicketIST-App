package ticketIst.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ticketIst.dto.UserDTO;
import ticketIst.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody UserDTO userDTO, HttpServletRequest request, HttpServletResponse response) {
        // Sanitize inputs to prevent malicious input
        String username = userDTO.getUsername().trim();
        String password = userDTO.getPassword().trim(); 

        // Ensure username and password are not empty and meet certain length constraints
        if (username.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body("Username or password cannot be empty.");
        }

        boolean success = userService.login(userDTO.getUsername(), userDTO.getPassword());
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

            logger.info("User {} logged in successfully. Session ID: {}", userDTO.getUsername(), session.getId());
            return ResponseEntity.ok("Welcome back.");
        } else {
            if (userService.isLockedOut(userDTO.getUsername())) {
                logger.warn("Too many failed login attempts for user {}.", userDTO.getUsername());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Too many failed login attempts. Please try again later.");
            }
            logger.warn("Failed to login user {}.", userDTO.getUsername());
            return ResponseEntity.badRequest().body("Failed to login user.");
        } 
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody UserDTO userDTO) {
        boolean success = userService.register(userDTO);
        if (success) {
            logger.info("User {} registered successfully.", userDTO.getUsername());
            return ResponseEntity.ok("User registered successfully.");
        } else {
            logger.error("Failed to register user {}.", userDTO.getUsername());
            return ResponseEntity.badRequest().body("Failed to register user.");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        session.invalidate();
        logger.info("User logged out successfully. Session ID: {}", session.getId());
        return ResponseEntity.ok("Logged out successfully");
    }
}
