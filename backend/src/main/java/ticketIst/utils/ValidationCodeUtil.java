package ticketIst.utils;

import java.security.SecureRandom;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValidationCodeUtil {
    private static final int CODE_LENGTH = 16; // Length in bytes (128 bits)
    private static final Logger logger = LoggerFactory.getLogger(ValidationCodeUtil.class);

    public static String generateValidationCode() {
        logger.info("Generating validation code.");
        SecureRandom secureRandom = new SecureRandom();
        byte[] randomBytes = new byte[CODE_LENGTH];
        secureRandom.nextBytes(randomBytes);
        logger.info("Random bytes generated.");
        String codeBase64 = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        logger.info("Base64 encoding completed.");
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(codeBase64.getBytes("UTF-8"));
            logger.info("SHA-256 hashing completed.");
            String validationCode = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            logger.info("Validation code generated successfully.");
            return validationCode;
        } catch (Exception e) {
            logger.error("Error hashing validation code: {}", e.getMessage());
            throw new RuntimeException("Error hashing validation code", e);
        }
    }
}