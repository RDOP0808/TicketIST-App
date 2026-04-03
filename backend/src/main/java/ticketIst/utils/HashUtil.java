package ticketIst.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class HashUtil {
    private static final Logger logger = LoggerFactory.getLogger(HashUtil.class);

    public String computeSHA256(String data) {
        logger.info("Computing SHA-256 hash for data.");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            logger.debug("MessageDigest instance created.");
            byte[] hash = digest.digest(data.getBytes(StandardCharsets.UTF_8));
            logger.debug("Data converted to bytes and digested.");
            logger.info("SHA-256 hash computed successfully.");
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            logger.error("Error computing SHA-256 hash: {}", e.getMessage());
            throw new RuntimeException("Error computing SHA-256 hash", e);
        }
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        logger.debug("Bytes converted to hex string.");
        return hexString.toString();
    }
}