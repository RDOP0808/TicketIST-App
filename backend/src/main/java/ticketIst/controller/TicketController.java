package ticketIst.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import ticketIst.dto.TicketDto;
import ticketIst.service.TicketService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class TicketController {

    private final TicketService ticketService;
    private static final Logger logger = LoggerFactory.getLogger(TicketController.class);

    @Autowired
    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/myTickets")
    public ResponseEntity<?> findMyTickets(HttpServletRequest request) {

        HttpSession session = request.getSession(false);
        
        logger.info("Session ID in /myTickets: {}", request.getSession().getId());
        
        if (session==null || session.getAttribute("userId")==null){
            List<TicketDto> tickets_list = new ArrayList();
            return ResponseEntity.ok(tickets_list);
        }else{
            int userId = (int) session.getAttribute("userId");
            logger.info("Session ID in /myTickets: {}", session.getId());
            List<TicketDto> encrypted_tickets = ticketService.findUsableTicketsByUser(userId);
            for (TicketDto ticket : encrypted_tickets) {
                try {
                    ticket.setPrice(ticketService.getDecryptedPriceOfTicketId(ticket.getId()));
                } catch (Exception e) {
                    logger.error("Error decrypting price for ticket ID {}: {}", ticket.getId(), e.getMessage());
                }
            }
            return ResponseEntity.ok(encrypted_tickets);
        }
    }

    @PutMapping("/myTickets/{ticketId}")
    public ResponseEntity<?> sellTicket( @PathVariable int ticketId, @RequestParam("new_price") String new_price, HttpServletRequest request) {
        double newPrice = Double.parseDouble(new_price);
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            logger.warn("User is not logged in.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
        }

        int userId = (int) session.getAttribute("userId");

        try {
            TicketDto ticket = ticketService.findTicketById(ticketId);

            if (ticket == null) {
                logger.warn("Ticket not found with ID {}", ticketId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Ticket not found.");
            }

            if (ticketService.ownerMatchesUser( userId,  ticket.getId() )==false) {
                logger.warn("User {} does not own ticket ID {}", userId, ticketId);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You do not own this ticket.");
            }

            if (newPrice > Double.valueOf(ticketService.getDecryptedPriceOfTicketId(ticketId))) {
                logger.warn("New price cannot be higher than the original price for ticket ID {}", ticketId);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("New price cannot be higher than the original price.");
            }

            ticketService.sellTicket(ticketId, newPrice);
            logger.info("Ticket listed for resale successfully with ID {}", ticketId);
            return ResponseEntity.ok("Ticket listed for resale successfully!");
        } catch (IllegalArgumentException e) {
            logger.warn("Error listing ticket for resale with ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            logger.error("An error occurred while listing the ticket for resale with ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while listing the ticket for resale.");
        }
    }


    @PostMapping("/useTicket/{ticketId}")
    public ResponseEntity<?> useTicket(@PathVariable int ticketId, HttpServletRequest request) throws Exception {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            logger.warn("User is not logged in.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
        }

        int userId = (int) session.getAttribute("userId");

        if (ticketId <= 0 ) {
            logger.warn("Invalid ticket ID {}", ticketId);
            throw new IllegalArgumentException("Invalid ticket ID");
        }
        try {
            TicketDto ticketDto = ticketService.useTicket(ticketId, userId);
            logger.info("Ticket used successfully with ID {}", ticketId);
            return ResponseEntity.ok(ticketDto);
        } catch (NumberFormatException e) {
            logger.warn("Invalid ticket ID {}", ticketId);
            throw new IllegalArgumentException("Invalid ticket.");
        }
    }

    @GetMapping("/tickets/onSale")
    public List<TicketDto> getTicketsOnSale() throws Exception {
        List<TicketDto> ticketsOnSale = ticketService.getAllTickets()
                            .stream()
                            .filter(TicketDto::isOnSale)
                            .collect(Collectors.toList());
        logger.info("Retrieved tickets on sale.");
        return ticketsOnSale;
    }

    @PostMapping("/tickets/{ticketId}/buy")
    public ResponseEntity<String> buyTicket(@PathVariable int ticketId, HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            logger.warn("User is not logged in.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User is not logged in.");
        }

        int userId = (int) session.getAttribute("userId");

        try {
            boolean isPurchased = ticketService.purchaseTicket(ticketId, userId);
            if (isPurchased) {
                logger.info("Ticket purchased successfully with ID {}", ticketId);
                return ResponseEntity.ok("Ticket purchased successfully!");
            } else {
                logger.warn("Ticket purchase failed for ticket ID {}", ticketId);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ticket purchase failed.");
            }
        } catch (Exception e) {
            logger.error("An error occurred during the purchase of ticket ID {}: {}", ticketId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred during the purchase.");
        }
    }
}
