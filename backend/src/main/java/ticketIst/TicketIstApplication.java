package ticketIst;

import ticketIst.service.KeyStoreService;
import io.github.cdimascio.dotenv.Dotenv;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication(exclude = {SecurityAutoConfiguration.class})
public class TicketIstApplication {

    private static final Logger logger = LoggerFactory.getLogger(TicketIstApplication.class);

    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure().directory("../").load();
        System.setProperty("KEYSTORE_PASSWORD", dotenv.get("KEYSTORE_PASSWORD"));

        try {
            KeyStoreService keyStoreService = new KeyStoreService();
        } catch (Exception e) {
            logger.error("Failed to initialize KeyStoreService: {}", e.getMessage());
            return;
        }

        SpringApplication.run(TicketIstApplication.class, args);
    }
}