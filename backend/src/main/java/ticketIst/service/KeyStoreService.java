package ticketIst.service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.security.auth.x500.X500Principal;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.security.*;
import java.security.cert.Certificate;
import java.util.Base64;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class KeyStoreService {

    private static final String KEYSTORE_TYPE = "PKCS12";
    private static final String KEYSTORE_FILE = "keystore.p12";

    private static final String VALIDATOR_ALIAS = "validator-key";
    private static final String SELLER_KEY_PREFIX = "seller-key-";
    private static final String TICKET_KEY_PREFIX = "ticket-key-";

    private KeyStore keyStore;
    private String keystorePassword;

    private static final Logger logger = LoggerFactory.getLogger(KeyStoreService.class);

    public KeyStoreService() throws Exception {
        this.keyStore = KeyStore.getInstance(KEYSTORE_TYPE);
        Dotenv dotenv = Dotenv.configure().directory("../").load();
        this.keystorePassword = dotenv.get("KEYSTORE_PASSWORD");
        try (var keyStoreStream = getClass().getClassLoader().getResourceAsStream(KEYSTORE_FILE)) {
            if (keystorePassword == null || keystorePassword.isEmpty()) {
                throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
            }
            if (keyStoreStream != null) {
                keyStore.load(keyStoreStream, keystorePassword.toCharArray());
            } else {
                // Create a new keystore if none exists
                keyStore.load(null, keystorePassword.toCharArray());
                createAndStoreValidatorKey();
                saveKeyStore();
            }
        }
        logger.info("KeyStoreService initialized.");
    }

    private void createAndStoreValidatorKey() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        Certificate cert = generateSelfSignedCertificate(keyPair);

        if (keystorePassword == null || keystorePassword.isEmpty()) {
            throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
        }

        keyStore.setKeyEntry(
            VALIDATOR_ALIAS,
            keyPair.getPrivate(),
            keystorePassword.toCharArray(),
            new Certificate[]{cert}
        );
        logger.info("Validator key created and stored.");
    }

    private Certificate generateSelfSignedCertificate(KeyPair keyPair) throws Exception {
        long now = System.currentTimeMillis();
        Date startDate = new Date(now);
        Date endDate = new Date(now + 365L * 24 * 60 * 60 * 1000); // 1-year validity

        X500Principal dnName = new X500Principal("CN=Validator");
        BigInteger certSerialNumber = new BigInteger(Long.toString(now));

        ContentSigner contentSigner = new JcaContentSignerBuilder("SHA256WithRSA").build(keyPair.getPrivate());

        X509v3CertificateBuilder certBuilder = new JcaX509v3CertificateBuilder(
            dnName,
            certSerialNumber,
            startDate,
            endDate,
            dnName,
            keyPair.getPublic()
        );

        logger.info("Self-signed certificate generated.");
        return new JcaX509CertificateConverter().getCertificate(certBuilder.build(contentSigner));
    }

    private void saveKeyStore() throws Exception {
        try (OutputStream outputStream = new FileOutputStream(KEYSTORE_FILE)) {
            if (keystorePassword == null || keystorePassword.isEmpty()) {
                throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
            }
            keyStore.store(outputStream, keystorePassword.toCharArray());
        }
        logger.info("KeyStore saved.");
    }

    public PrivateKey getValidatorPrivateKey() throws Exception {
        if (keystorePassword == null || keystorePassword.isEmpty()) {
            throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
        }
        logger.info("Validator private key retrieved.");
        return (PrivateKey) keyStore.getKey(VALIDATOR_ALIAS, keystorePassword.toCharArray());
    }

    public PublicKey getValidatorPublicKey() throws Exception {
        Certificate certificate = keyStore.getCertificate(VALIDATOR_ALIAS);
        logger.info("Validator public key retrieved.");
        return certificate.getPublicKey();
    }

    public void createAndStoreSellerKey(String sellerId) throws Exception {
        SecretKey sellerKey = generateSymmetricKey();
        if (keystorePassword == null || keystorePassword.isEmpty()) {
            throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
        }
        keyStore.setKeyEntry(
            SELLER_KEY_PREFIX + sellerId,
            sellerKey,
            keystorePassword.toCharArray(),
            null
        );
        saveKeyStore();
        logger.info("Seller key created and stored for seller ID {}", sellerId);
    }

    /** Retrieve a seller's symmetric key */
    public SecretKey getSellerKey(String sellerId) throws Exception {
        if (keystorePassword == null || keystorePassword.isEmpty()) {
            throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
        }
        logger.info("Seller key retrieved for seller ID {}", sellerId);
        return (SecretKey) keyStore.getKey(SELLER_KEY_PREFIX + sellerId, keystorePassword.toCharArray());
    }

    /** Generate and store a symmetric key for a ticket */
    public void createAndStoreTicketKey(String ticketId) throws Exception {
        SecretKey ticketKey = generateSymmetricKey();
        if (keystorePassword == null || keystorePassword.isEmpty()) {
            throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
        }
        keyStore.setKeyEntry(
            TICKET_KEY_PREFIX + ticketId,
            ticketKey,
            keystorePassword.toCharArray(),
            null
        );
        saveKeyStore();
        logger.info("Ticket key created and stored for ticket ID {}", ticketId);
    }

    /** Retrieve a ticket's symmetric key */
    public SecretKey getTicketKey(String ticketId) throws Exception {
        if (keystorePassword == null || keystorePassword.isEmpty()) {
            throw new IllegalArgumentException("KEYSTORE_PASSWORD environment variable is not set");
        }
        logger.info("Ticket key retrieved for ticket ID {}", ticketId);
        return (SecretKey) keyStore.getKey(TICKET_KEY_PREFIX + ticketId, keystorePassword.toCharArray());
    }

    public String encryptData(String data, Key key) throws Exception {
        Cipher cipher = Cipher.getInstance(key instanceof PublicKey || key instanceof PrivateKey ? "RSA" : "AES");
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedData = cipher.doFinal(data.getBytes());
        logger.info("Data encrypted.");
        return Base64.getEncoder().encodeToString(encryptedData);
    }

    public String decryptData(String encryptedData, Key key) throws Exception {
        Cipher cipher = Cipher.getInstance(key instanceof PublicKey || key instanceof PrivateKey ? "RSA" : "AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decryptedData = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        logger.info("Data decrypted.");
        return new String(decryptedData);
    }

    private SecretKey generateSymmetricKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(256); // AES-256
        logger.info("Symmetric key generated.");
        return keyGenerator.generateKey();
    }
}