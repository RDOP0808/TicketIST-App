package ticketIst.service;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ticketIst.dto.UserDTO;
import ticketIst.model.User;
import ticketIst.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KeyStoreService keyStoreService;
    private final ConcurrentHashMap<String, Integer> failedAttempts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Long> lockoutTime = new ConcurrentHashMap<>();
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    public UserService(UserRepository userRepository, KeyStoreService keyStoreService) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder(12);
        this.keyStoreService = keyStoreService;
    }

    public UserDTO findUserByUsername(String username) {
        logger.info("Finding user by username {}", username);
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            logger.info("User found with username {}", username);

            UserDTO userDTO = new UserDTO();
            userDTO.setUsername(user.getUsername());
            userDTO.setName(user.getName());
            userDTO.setPhone(user.getPhone());
            userDTO.setId(user.getId());

            return userDTO;
        } else {
            logger.warn("User not found with username {}", username);
            throw new IllegalArgumentException("User not found with username: " + username);
        }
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

        boolean success = userRepository.findByUsername(username)
            .map(user -> passwordEncoder.matches(password, user.getPassword()))
            .orElse(false);

        if (success) {
            failedAttempts.remove(username);
            lockoutTime.remove(username);
            logger.info("User {} logged in successfully.", username);
        } else {
            failedAttempts.merge(username, 1, Integer::sum);
            if (failedAttempts.get(username) >= 3) {
                lockoutTime.put(username, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(15));
                logger.warn("User {} is locked out after 3 failed login attempts.", username);
            } else {
                logger.warn("Failed login attempt {} for user {}.", failedAttempts.get(username), username);
            }
        }

        return success;
    }

    public boolean register(UserDTO userDTO) {
        logger.info("Registering user {}", userDTO.getUsername());
        String hashedPassword = passwordEncoder.encode(userDTO.getPassword());

        User user = new User();
        user.setUsername(userDTO.getUsername());
        user.setName(userDTO.getName());
        user.setPhone(userDTO.getPhone());
        user.setPassword(hashedPassword);
        user.setIsValidator(false);

        try {
            userRepository.save(user);
            keyStoreService.createAndStoreSellerKey(String.valueOf(user.getId()));
            logger.info("User {} registered successfully.", userDTO.getUsername());
            return true;
        } catch (Exception e) {
            logger.error("An error occurred while registering the user {}: {}", userDTO.getUsername(), e.getMessage());
            return false;
        }
    }
}
