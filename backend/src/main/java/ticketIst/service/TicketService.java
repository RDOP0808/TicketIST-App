package ticketIst.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import ticketIst.dto.EventDto;
import ticketIst.dto.TicketDto;
import ticketIst.model.Event;
import ticketIst.model.Ticket;
import ticketIst.model.User;
import ticketIst.repository.EventRepository;
import ticketIst.repository.TicketRepository;
import ticketIst.repository.UserRepository;
import ticketIst.utils.HashUtil;
import ticketIst.utils.SignatureUtil;
import static ticketIst.utils.ValidationCodeUtil.generateValidationCode;

@Service
public class TicketService {
    private final EventRepository eventRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final KeyStoreService keyStoreService;
    private final SignatureUtil signatureUtil;
    private final HashUtil hashUtil;

    private static final Logger logger = LoggerFactory.getLogger(TicketService.class);

    @Autowired
    public TicketService(UserRepository userRepository, EventRepository eventRepository, 
            TicketRepository ticketRepository, KeyStoreService keyStoreService, 
            SignatureUtil signatureUtil, HashUtil hashUtil) {
        this.eventRepository = eventRepository;
        this.ticketRepository = ticketRepository;
        this.keyStoreService = keyStoreService;
        this.signatureUtil = signatureUtil;
        this.hashUtil = hashUtil;
        this.userRepository = userRepository;
    }
    

    public List<EventDto> getAllEvents() {
        logger.info("Retrieving all events.");
        List<Event> events = eventRepository.findAll();
        List<EventDto> eventDtos = new ArrayList<>();
        for (Event event : events) {
            EventDto eventDto = new EventDto();
            eventDto.setId(event.getId());
            eventDto.setName(event.getName());
            eventDto.setDate(event.getDate());
            eventDtos.add(eventDto);
        }
        logger.info("Retrieved all events.");
        return eventDtos;
    }

    public TicketDto findTicketById(int id) {
        logger.info("Finding ticket by ID {}", id);
        Ticket ticket = ticketRepository.findTicketById(id);
        if (ticket != null) {
            logger.info("Ticket found with ID {}", id);
            return convertToDto(ticket);
        }
        logger.warn("Ticket not found with ID {}", id);
        return null;
    }

    @Transactional
    public void createTicket(TicketDto ticket,int buyerId) throws Exception {
        logger.info("Creating ticket for buyer ID {}", buyerId);
        Ticket originalTicket = ticketRepository.findTicketById(ticket.getId());
        originalTicket.setOnSale(false);
        originalTicket.setUnusable(true);
        ticketRepository.save(originalTicket);
        

        Ticket newTicket = new Ticket();
        newTicket.setEventId(originalTicket.getEventId());
        newTicket.setPurchaseDate(LocalDateTime.now());
        newTicket.setSeat(originalTicket.getSeat());
        newTicket.setOnSale(false);
        newTicket.setUnusable(false);
        newTicket.setValidated(false);
        newTicket.setOwnerId(buyerId);
        newTicket.setSellerId(String.valueOf(originalTicket.getOwnerId()));
        String price = ticket.getPrice();
        Ticket encTicket = encryptTicket(newTicket, buyerId, price);
        ticketRepository.save(encTicket);
        logger.info("Ticket created successfully with ID {}", newTicket.getId());
    }

    public Ticket encryptTicket(Ticket newTicket, int buyerId, String price) throws Exception{
        logger.info("Encrypting ticket with ID {}", newTicket.getId());
        // Generate a symmetric key for ticket
        keyStoreService.createAndStoreTicketKey(String.valueOf(newTicket.getId()));
        SecretKey ticketKey = keyStoreService.getTicketKey(String.valueOf(newTicket.getId()));
        
        // Encrypt sensitive fields  for owner
        User buyer = userRepository.findById(buyerId);
        SecretKey ownerKey = keyStoreService.getSellerKey(String.valueOf(buyerId));
        String encryptedOwnerName = keyStoreService.encryptData(buyer.getName(), ownerKey);
        String encryptedPrice = keyStoreService.encryptData(price, ownerKey);
        String encryptedSellerId = keyStoreService.encryptData(newTicket.getSellerId(), ownerKey);
        
        newTicket.setOwnerName(encryptedOwnerName);
        newTicket.setPrice(encryptedPrice);
        newTicket.setSellerId(encryptedSellerId);


        // Encrypt sensitive fields for validator Validation Code and Owner's Name with validator key
        String validationCode = generateValidationCode();
        String encryptedValidationCode = keyStoreService.encryptData(validationCode, keyStoreService.getValidatorPublicKey());
        String encryptedOwnersName = keyStoreService.encryptData(buyer.getName(), keyStoreService.getValidatorPublicKey());
        newTicket.setValidationCode(encryptedValidationCode);
        newTicket.setOwnerNameForValidator(encryptedOwnersName);
        

        // Compute the hash for integrity
        String dataToHash = newTicket.toString();
        String dataHash = hashUtil.computeSHA256(dataToHash);
        newTicket.setDataHash(dataHash);

        // Sign the hash
        byte[] signature = signatureUtil.signData(dataHash, keyStoreService.getValidatorPrivateKey());
        newTicket.setSignature(signature);
        
        logger.info("Ticket encrypted successfully with ID {}", newTicket.getId());
        return newTicket;
    }


    public List<TicketDto> getTicketsByEvent(int eventId) {
        logger.info("Retrieving tickets for event ID {}", eventId);
        List<Ticket> tickets = ticketRepository.findByEventId(eventId);
        List<TicketDto> ticketDtos = new ArrayList<>();
        for (Ticket ticket : tickets) {
            TicketDto ticketDto = new TicketDto();
            ticketDto.setId(ticket.getId());
            ticketDto.setSeat(ticket.getSeat());
            ticketDto.setEventDate(eventRepository.findById((long) ticket.getEventId()).getDate());
            ticketDto.setEventName(eventRepository.findById((long) ticket.getEventId()).getName());
            ticketDtos.add(ticketDto);
        }
        logger.info("Retrieved tickets for event ID {}", eventId);
        return ticketDtos;
    }

    public List<TicketDto> findTicketsByUser(int userId) {
        logger.info("Retrieving tickets for user ID {}", userId);
        List<Ticket> tickets = ticketRepository.findByOwnerId(userId);
        List<TicketDto> ticketDtos = new ArrayList<>();
        for (Ticket ticket : tickets) {
            TicketDto ticketDto = convertToDto(ticket);
            ticketDtos.add(ticketDto);
        }
        logger.info("Retrieved tickets for user ID {}", userId);
        return ticketDtos;
    }

    public List<TicketDto> findUsableTicketsByUser(int userId){
        logger.info("Retrieving usable tickets for user ID {}", userId);
        List<TicketDto> tickets = findTicketsByUser(userId);
        Iterator<TicketDto> iterator = tickets.iterator();
    
        while (iterator.hasNext()) {
            TicketDto ticket = iterator.next();
            if (ticket.getUnusable()) {
                iterator.remove();
            }
        }
        logger.info("Retrieved usable tickets for user ID {}", userId);
        return tickets;
    }


    public void sellTicket(int ticketId, Double newPrice) throws Exception {
        logger.info("Listing ticket for resale with ID {}", ticketId);
        Ticket ticket = ticketRepository.findTicketById(ticketId);

        if (ticket == null) {
            logger.warn("Ticket not found with ID {}", ticketId);
            throw new IllegalArgumentException("Ticket not found.");
        }

        if (ticket.isOnSale()) {
            logger.warn("Ticket is already on sale with ID {}", ticketId);
            throw new IllegalArgumentException("Ticket is already on sale.");
        }

        ticket.setOnSale(true);

        SecretKey sellerKey = keyStoreService.getSellerKey(String.valueOf(ticket.getOwnerId()));

        String encryptedPrice = keyStoreService.encryptData(String.valueOf(newPrice), sellerKey);
        ticket.setPrice(encryptedPrice);

        String dataToHash = ticket.toString();
        String dataHash = hashUtil.computeSHA256(dataToHash);
        ticket.setDataHash(dataHash);

        byte[] signature = signatureUtil.signData(dataHash, keyStoreService.getValidatorPrivateKey());
        ticket.setSignature(signature);

        ticketRepository.save(ticket);
        logger.info("Ticket listed for resale successfully with ID {}", ticketId);
    }

    public TicketDto useTicket(int ticketId, int userId) throws Exception {
        logger.info("Using ticket with ID {}", ticketId);
        Ticket ticket = ticketRepository.findTicketById(ticketId);
        if (ticket == null) {
            logger.warn("Ticket not found with ID {}", ticketId);
            throw new IllegalArgumentException("Ticket not found.");
        }
        if ( ticket.getOwnerId() != userId){
            logger.warn("User {} not allowed to use ticket with ID {}", userId, ticketId);
            throw new IllegalArgumentException("User not allowed.");
        }

        return getTicketDataForUse(ticket);
    }

    public TicketDto getTicketDataForUse( Ticket ticket) throws Exception{
        logger.info("Getting ticket data for use with ID {}", ticket.getId());
        TicketDto ticketDto = new TicketDto();
        String ownerName = getDecryptedOwnerName(ticket);
        String validationCode = ticket.getValidationCode();
        String decryptedValidationCode = keyStoreService.decryptData(validationCode, keyStoreService.getValidatorPrivateKey());
        String code;
        // Extract the first 3 characters and the last 3 characters of the validation code
        if (decryptedValidationCode != null && decryptedValidationCode.length() >= 6) {
            code = decryptedValidationCode.substring(0, 3) + decryptedValidationCode.substring(decryptedValidationCode.length() - 3);
        } else {
            logger.warn("Invalid validation code for ticket ID {}", ticket.getId());
            throw new IllegalArgumentException("Invalid validation code: must be at least 6 characters long.");
        }
        ticketDto.setOwnerName(ownerName);
        ticketDto.setValidationCode(code);
        ticketDto.setPhoneNumber(getValidatorPhoneNumber());

        logger.info("Ticket data retrieved for use with ID {}", ticket.getId());
        return ticketDto;
    }

    public List<TicketDto> getAllTickets() throws Exception {
        logger.info("Retrieving all tickets.");
        List<Ticket> tickets = ticketRepository.findAll();
        List<TicketDto> ticketDtos = new ArrayList<>();

        for (Ticket ticket : tickets) {
            ticket.setPrice(getDecryptedPriceOfTicketId(ticket.getId()));
            ticketDtos.add(convertToDto(ticket));
        }

        logger.info("Retrieved all tickets.");
        return ticketDtos;
    }

    private TicketDto convertToDto(Ticket ticket) {
        TicketDto ticketDto = new TicketDto();
        ticketDto.setId(ticket.getId());
        ticketDto.setSeat(ticket.getSeat());
        ticketDto.setPrice(ticket.getPrice());
        ticketDto.setPurchaseDate(ticket.getPurchaseDate());
        ticketDto.setOwnerName(ticket.getOwnerName());
        ticketDto.setEventDate(eventRepository.findById((long) ticket.getEventId()).getDate());
        ticketDto.setEventName(eventRepository.findById((long) ticket.getEventId()).getName());
        ticketDto.setOnSale(ticket.isOnSale());
        ticketDto.setUnusable(ticket.isUnusable());
        return ticketDto;
    }

    public boolean purchaseTicket(int ticketId, int userId) throws Exception {
        logger.info("Purchasing ticket with ID {}", ticketId);
        Ticket ticket = ticketRepository.findTicketById(ticketId);
        if (ticket == null) {
            logger.warn("Ticket not found with ID {}", ticketId);
            return false;
        }
        List<Ticket> users_tickets = ticketRepository.findByOwnerId(userId);
        if (users_tickets.size()>=6 ){
            int active_tickets = 0;
            for (Ticket user_ticket : users_tickets) {
                if (!user_ticket.isUnusable()) {
                    active_tickets++;
                }
            }
            if(active_tickets>=6){
                logger.warn("User {} has reached the maximum number of active tickets.", userId);
                return false;
            }
        }
        if (ticket.isOnSale()) {
            //VER SE A SIGN ESTA BEM
            TicketDto decTicket = decryptTicketForOwner(ticketId);
            createTicket(decTicket, userId);
            logger.info("Ticket purchased successfully with ID {}", ticketId);
            return true;
        }
        logger.warn("Ticket is not on sale with ID {}", ticketId);
        return false;
    }

    public boolean ownerMatchesUser(int userId, int ticketId) {
        logger.info("Checking if user {} owns ticket with ID {}", userId, ticketId);
        Ticket realTicket = ticketRepository.findTicketById(ticketId);
        boolean matches = realTicket != null && realTicket.getOwnerId() == userId;
        if (matches) {
            logger.info("User {} owns ticket with ID {}", userId, ticketId);
        } else {
            logger.warn("User {} does not own ticket with ID {}", userId, ticketId);
        }
        return matches;
    }

    public String getDecryptedPriceOf(Ticket ticket) throws Exception{
        logger.info("Decrypting price for ticket with ID {}", ticket.getId());
        String encryptedPrice = ticket.getPrice();
        SecretKey sellerKey = keyStoreService.getSellerKey(String.valueOf(ticket.getOwnerId()));
        String decryptedPrice = keyStoreService.decryptData(encryptedPrice, sellerKey);
        logger.info("Decrypted price for ticket with ID {}", ticket.getId());
        return decryptedPrice;
    }


    public String getDecryptedPriceOfTicketId(int id) throws Exception{
        logger.info("Decrypting price for ticket with ID {}", id);
        Ticket ticket = ticketRepository.findTicketById(id);
        return getDecryptedPriceOf(ticket);
    }

    public String getDecryptedOwnerName(Ticket ticket) throws Exception{
        logger.info("Decrypting owner name for ticket with ID {}", ticket.getId());
        String encryptedOwnerName = ticket.getOwnerName();
        SecretKey sellerKey = keyStoreService.getSellerKey(String.valueOf(ticket.getOwnerId()));
        String text =  keyStoreService.decryptData(encryptedOwnerName, sellerKey);
        logger.info("Decrypted owner name for ticket with ID {}", ticket.getId());
        return text;

    }

    public String getDecryptedSellerId (Ticket ticket) throws Exception{
        logger.info("Decrypting seller ID for ticket with ID {}", ticket.getId());
        String encryptedSellerId = ticket.getSellerId();
        SecretKey sellerKey = keyStoreService.getSellerKey(String.valueOf(ticket.getOwnerId()));
        String decryptedSellerId = keyStoreService.decryptData(encryptedSellerId, sellerKey);
        logger.info("Decrypted seller ID for ticket with ID {}", ticket.getId());
        return decryptedSellerId;
    }

    public TicketDto decryptTicketForOwner(int ticketId) throws Exception{
        logger.info("Decrypting ticket for owner with ID {}", ticketId);
        Ticket encryptedTicket = ticketRepository.findTicketById(ticketId);
        Event  event = eventRepository.findById(encryptedTicket.getEventId());

        TicketDto decTicket = new TicketDto();
        decTicket.setId(encryptedTicket.getId());
        decTicket.setEventId(encryptedTicket.getEventId());
        decTicket.setSeat(encryptedTicket.getSeat());
        decTicket.setPrice(getDecryptedPriceOf(encryptedTicket));
        decTicket.setPurchaseDate(encryptedTicket.getPurchaseDate());
        decTicket.setOwnerName(getDecryptedOwnerName(encryptedTicket));
        decTicket.setSellerId(getDecryptedSellerId(encryptedTicket));
        decTicket.setEventDate(event.getDate());
        decTicket.setEventName(event.getName());
        decTicket.setOnSale(encryptedTicket.isOnSale());
        decTicket.setUnusable(encryptedTicket.isUnusable());

        logger.info("Decrypted ticket for owner with ID {}", ticketId);
        return decTicket;
    }

    public String getValidatorPhoneNumber(){
        logger.info("Retrieving validator phone number.");
        String phoneNumber = userRepository.findByIsValidator(true).getPhone();
        logger.info("Retrieved validator phone number.");
        return phoneNumber;
    }

}