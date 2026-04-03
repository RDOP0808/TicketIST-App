package ticketIst.utils;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class SignatureUtil {

    private static final Logger logger = LoggerFactory.getLogger(SignatureUtil.class);

    public byte[] signData(String data, PrivateKey privateKey) throws Exception {
        logger.info("Signing data: {}", data);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] signedData = signature.sign();
        logger.info("Data signed successfully. Signed data: {}", new String(signedData, StandardCharsets.UTF_8));
        return signedData;
    }

    public boolean verifySignature(String data, byte[] signatureBytes, PublicKey publicKey) throws Exception {
        logger.info("Verifying signature for data: {}", data);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        boolean isValid = signature.verify(signatureBytes);
        if (isValid) {
            logger.info("Signature verified successfully for data: {}", data);
        } else {
            logger.warn("Signature verification failed for data: {}", data);
        }
        return isValid;
    }
}
