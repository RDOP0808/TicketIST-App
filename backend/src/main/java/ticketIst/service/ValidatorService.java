package ticketIst.service;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import ticketIst.dto.TicketDto;
import ticketIst.model.Ticket;
import ticketIst.model.User;
import ticketIst.repository.TicketRepository;
import ticketIst.repository.UserRepository;
import ticketIst.utils.HashUtil;
import ticketIst.utils.SignatureUtil;
import static ticketIst.utils.ValidationCodeUtil.generateValidationCode;

@Service
public class ValidatorService {
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final KeyStoreService keyStoreService;
    private final PasswordEncoder passwordEncoder;
    private final SignatureUtil signatureUtil;
    private final HashUtil hashUtil;
    private final ConcurrentHashMap<String, Integer> failedAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> lockoutTime = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(ValidatorService.class);

    @Autowired
    public ValidatorService(UserRepository userRepository, TicketRepository ticketRepository,
                             KeyStoreService keyStoreService, SignatureUtil signatureUtil, 
                             HashUtil hashUtil) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
        this.keyStoreService = keyStoreService;
        this.signatureUtil = signatureUtil;
        this.hashUtil = hashUtil;
        this.passwordEncoder = new BCryptPasswordEncoder(12);
    }

    public Ticket findTicketById(int ticketId) {
        Optional<Ticket> ticketOptional = ticketRepository.findById((long) ticketId);
        if (ticketOptional.isPresent()) {
            logger.info("Ticket found with ID {}", ticketId);
        } else {
            logger.warn("Ticket not found with ID {}", ticketId);
        }
        return ticketOptional.orElse(null);
    }  

    public boolean isLockedOut(String username) {
        boolean lockedOut = lockoutTime.containsKey(username) && lockoutTime.get(username) > System.currentTimeMillis();
        if (lockedOut) {
            logger.warn("User {} is locked out.", username);
        }
        return lockedOut;
    }

    public boolean login(String username, String password) {
        logger.info("Attempting to log in user {}", username);
        if (isLockedOut(username)) {
            logger.warn("User {} is locked out and cannot login.", username);
            return false;
        }

        boolean user_found = userRepository.findByUsername(username)
            .map(user -> passwordEncoder.matches(password, user.getPassword()))
            .orElse(false);

        if (user_found) {
            failedAttempts.remove(username);
            lockoutTime.remove(username);
            Optional<User> userOptional = userRepository.findByUsername(username);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                if (user.getIsValidator() == true) {
                    logger.info("User {} logged in successfully as validator.", username);
                    return true;
                }
            }
        } else {
            failedAttempts.merge(username, 1, Integer::sum);
            if (failedAttempts.get(username) >= 3) {
                lockoutTime.put(username, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(15));
                logger.warn("User {} is locked out after 3 failed login attempts.", username);
            } else {
                logger.warn("Failed login attempt {} for user {}.", failedAttempts.get(username), username);
            }
        }

        return false;
    }

    public boolean createTicket(TicketDto ticketDto, int validatorId) {
        logger.info("Creating ticket for validator ID {}", validatorId);
        try {
            Ticket ticket = new Ticket();
            ticket.setEventId(ticketDto.getEventId());
            ticket.setSeat(ticketDto.getSeat());
            ticket.setOnSale(true);
            ticket.setUnusable(false);
            ticket.setPurchaseDate(LocalDateTime.now());
            ticket.setValidated(false);
            ticket.setOwnerId(validatorId);
            // Generate a symmetric key for ticket
            keyStoreService.createAndStoreTicketKey(String.valueOf(ticket.getId()));
            SecretKey ticketKey = keyStoreService.getTicketKey(String.valueOf(ticket.getId()));
            // Encrypt sensitive fields for owner
            SecretKey ownerKey = keyStoreService.getSellerKey(String.valueOf(validatorId));
            String ownerNameForValidator = userRepository.findById(validatorId).getName();
            PrivateKey privateKey = keyStoreService.getValidatorPrivateKey();
            PublicKey publicKey = keyStoreService.getValidatorPublicKey();
            

            // Encrypt sensitive fields for validator Validation Code and Owner's Name with validator key
            String validationCode = generateValidationCode();

            String encryptedValidationCode = keyStoreService.encryptData(validationCode, publicKey);
            String encryptedOwnerNameForValidator = keyStoreService.encryptData(ownerNameForValidator, publicKey);
            ticket.setValidationCode(encryptedValidationCode);
            ticket.setOwnerNameForValidator(encryptedOwnerNameForValidator);

            String encryptedPrice = keyStoreService.encryptData(ticketDto.getPrice(), ownerKey);
            ticket.setPrice(encryptedPrice);
            String encryptedOwnerName = keyStoreService.encryptData("VALIDATOR", ownerKey);
            ticket.setOwnerName(encryptedOwnerName);
            String encryptedSellerId = keyStoreService.encryptData(String.valueOf(validatorId), ownerKey);
            ticket.setSellerId(encryptedSellerId);

            // Compute the hash for integrity
            String dataToHash = ticket.toString();
            String dataHash = hashUtil.computeSHA256(dataToHash);
            ticket.setDataHash(dataHash);
            // Sign the hash
            byte[] signature = signatureUtil.signData(dataHash, privateKey);
            ticket.setSignature(signature);
            ticketRepository.save(ticket);
            logger.info("Ticket created successfully with ID {}", ticket.getId());
            return true;
        } catch (Exception e) {
            logger.error("An error occurred while creating the ticket: {}", e.getMessage());
            return false;
        }
    }

    public TicketDto validateTicket(int ticketId) throws Exception {
        logger.info("Validating ticket with ID {}", ticketId);
        Ticket ticket = findTicketById(ticketId);
        if (ticket == null) {
            throw new Exception("Ticket not found");
        }
        if (ticket.isValidated()) {
            throw new Exception("Ticket already validated");
        }
        if (ticket.isUnusable()) {
            throw new Exception("Ticket is unusable");
        }
        byte[] signature = ticket.getSignature();
        String dataHash = ticket.getDataHash();
        String dataToHash = ticket.toString();
        String ownerNameForValidator = ticket.getOwnerNameForValidator();
        String validationCode = ticket.getValidationCode();
        SecretKey ownerKey = keyStoreService.getSellerKey(String.valueOf(ticket.getOwnerId()));
        PrivateKey privateKey = keyStoreService.getValidatorPrivateKey();
        PublicKey publicKey = keyStoreService.getValidatorPublicKey();
        // Verify the signature
        if (!signatureUtil.verifySignature(dataHash, signature, publicKey)) {
            throw new Exception("Signature verification failed");
        }
        // Verify the hash
        String computedHash = hashUtil.computeSHA256(dataToHash);
        if (!computedHash.equals(dataHash)) {
            throw new Exception("Hash verification failed");
        }
        // Verify the integrity of the encrypted fields
        byte[] newSignature = signatureUtil.signData(computedHash, privateKey);
        if (!Arrays.equals(signature, newSignature)) {
            throw new Exception("Signature verification failed");
        }
        TicketDto ticketDto = new TicketDto();

        // Decrypt sensitive fields for validator
        String decryptedOwnerNameForValidator = keyStoreService.decryptData(ownerNameForValidator, privateKey);
        String decryptedValidationCode = keyStoreService.decryptData(validationCode, privateKey);
        ticketDto.setOwnerName(decryptedOwnerNameForValidator);
        ticketDto.setValidationCode(decryptedValidationCode);
        logger.info("Ticket validated successfully with ID {}", ticketId);
        return ticketDto;
    }

    public void markAsUsed(int ticketId) throws Exception {
        logger.info("Marking ticket as used with ID {}", ticketId);
        Ticket ticket = findTicketById(ticketId);
        if (ticket == null) {
            throw new Exception("Ticket not found");
        }
        if (ticket.isValidated()) {
            throw new Exception("Ticket already validated");
        }
        if (ticket.isUnusable()) {
            throw new Exception("Ticket is unusable");
        }
        ticket.setValidated(true);
        ticket.setUnusable(true);
        ticketRepository.save(ticket);
        logger.info("Ticket marked as used with ID {}", ticketId);
    }

    public TicketDto transformValidationCodeInClientVerificationCode(TicketDto ticketDto) throws Exception {
        logger.info("Transforming validation code for ticket ID {}", ticketDto.getId());
        String decryptedValidationCode = ticketDto.getValidationCode();
        String clientCode;
        if (decryptedValidationCode != null && decryptedValidationCode.length() >= 6) {
            clientCode = decryptedValidationCode.substring(0, 3) + decryptedValidationCode.substring(decryptedValidationCode.length() - 3);
        } else {
            throw new IllegalArgumentException("Invalid validation code: must be at least 6 characters long.");
        }
        ticketDto.setValidationCode(clientCode);
        logger.info("Validation code transformed for ticket ID {}", ticketDto.getId());
        return ticketDto;
    }

    public TicketDto getOwnerPhoneNumber(TicketDto ticketDto, int ticketId) {
        logger.info("Retrieving owner phone number for ticket ID {}", ticketId);
        Ticket ticket = ticketRepository.findTicketById(ticketId);
        String phone = userRepository.findById(ticket.getOwnerId()).getPhone();
        ticketDto.setPhoneNumber(phone);
        logger.info("Owner phone number retrieved for ticket ID {}", ticketId);
        return ticketDto;
    }
}