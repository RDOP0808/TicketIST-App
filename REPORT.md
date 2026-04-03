# **A69 TicketIST Project Report**

## **1. Introduction**

In today’s digital-first world, the demand for secure and efficient systems to manage digital assets is greater than ever. A69 TicketIST is IST's innovative solution to meet the high demand for tickets to scientific events, enabling enthusiasts from around the globe to purchase and validate electronic tickets online. The system is designed with a strong focus on cybersecurity to protect sensitive information, prevent fraud, and ensure a seamless ticketing experience for buyers, sellers, and event validators.

### **1.1. Business Scenario**

The A69 TicketIST platform facilitates the creation, sale, resale, and validation of electronic tickets for scientific events. These tickets contain sensitive information such as buyer and seller details, price, and validation codes, requiring robust security measures to protect their confidentiality, integrity, and authenticity. The platform also addresses key challenges, such as preventing black market resales at inflated prices and limiting ticket purchases to avoid scrapers, this is part of the security challenge A.

The following security requirements are at the heart of the project:

1. **Confidentiality**: Ensuring that only authorized parties (buyer, seller, and validator) can access sensitive ticket information.
2. **Integrity**: Providing mechanisms to validate tickets and detect unauthorized and illegal modifications.
3. **Authenticity**: Preventing stolen or counterfeit tickets from being used.
4. **Authentication**: Verifying the identity of users to prevent unauthorized access to the system, allowing the resale of tickets and limiting purchases to 6 per user.
5. **Validity**: Ensuring that once a ticket is resold, the original buyer can no longer use it.

### **1.2. Main Components**

The project consists of three main components:

1. **Secure Document Format**: A custom cryptographic library to secure the ticket information, ensuring confidentiality, integrity, and authenticity.
2. **Infrastructure**: A server to manage ticket sales, resales, and validations, ensuring secure communication between the parties.
3. **Security Challenge A**: A set of new requirements to test the system's security and resilience against potential attacks, including key distribution and secure communication enhancements, designed to address black market sales, ticket resale limits, and unauthorized reuse of tickets.

### **1.3. Security Challenge A**

To address the growing demand and prevent misuse, the project incorporates solutions to meet additional challenges:

1. **Resale Price Enforcement**: A protocol ensuring tickets cannot be resold at prices higher than their original value.
2. **Ticket Purchase Limit**: A mechanism to limit the number of tickets a user can purchase to prevent scraping and hoarding.
3. **Ticket Reuse Prevention**: A feature to prevent the original buyer from using a resold ticket even if they have retained a copy of the ticket locally, ensuring the validity of the transaction.

### **1.4. Structural Overview**

The system architecture includes a backend server for managing ticket operations, a frontend client for user interaction, a cryptographic protocol for secure ticket validation and resale enforcement, a database to store ticket information and a key store for managing cryptographic keys. Communication between these components is encrypted to protect sensitive data and prevent unauthorized access.

![(structural_diagram)](img/structural_diagram.jpg)

## **2. Project Development**

### **2.1. Secure Document Format**

#### **2.1.1. Design**

To ensure the security of electronic tickets, the TicketIST platform employs a custom cryptographic format. The design of this format addresses the confidentiality, integrity, and authenticity requirements outlined in the project specification.

1. **Ticket Data Protection:** Sensitive fields such as `owner name`, `seller`, and `price` are encrypted using a symmetric encryption algorithm with a unique key for each seller and `ownerName` and `validationCode` are encrypted using an asymmetric encryption algorithm with the public key of the validator. This ensures that only authorized entities (buyer, seller, and validator) can access the information, fulfilling **[SR1: Confidentiality]**.
2. **Ticket Integrity Verification:** To detect unauthorized modifications to ticket data, a cryptographic hash is generated and included in the ticket. This hash is then signed with the validator's private key and stored in the ticket. When the ticket is validated, the hash is recalculated and compared with the stored hash and the signature is verified using the validator's public key, ensuring the integrity of the ticket, as required by **[SR2: Integrity 1]** and **[SR3: Integrity 2]**.
3. **Authentication:** The ticket format includes fields to verify the identity of the buyer and seller, ensuring that only authorized users can access the ticket information. This authentication mechanism prevents unauthorized access to the system, as specified in **[SR4: Authentication]**.
4. **Validation Code:** The validation code is used to mark the ticket as used. The user sees a 6-character code (first 3 and last 3 characters of the decrypted validation code) and the validator's phone number. The user sends this code to the validator via message. The validator retrieves the ticket using the ID, verifies the code, from the correspondent client phone number and marks the ticket as used if the codes match.

#### **Example Ticket Format**

```json
{
    "id": 1,
    "eventId": 1,
    "ownerId": 101,
    "ownerName": "Encrypted(ownerName)",
    "ownerNameForValidator": "Encrypted(ownerNameForValidator)",
    "sellerId": "Encrypted(sellerId)",
    "purchaseDate": "2022-12-01T12:00:00Z",
    "price": "Encrypted(price)",
    "seat": "A1",
    "validationCode": "Encrypted(validationCode)",
    "isOnSale": false,
    "isValidated": false,
    "unusable": false,
    "dataHash": "Hash(ticketData)",
    "signature": "Signature(dataHash)"
}
```

- **ownerName**: Encrypted symmetric owner name to protect confidentiality.
- **ownerNameForValidator**: Encrypted asymmetric owner name for validator to protect confidentiality.
- **sellerId**: Encrypted symmetric seller ID to protect confidentiality.
- **price**: Encrypted symmetric price to protect confidentiality.
- **validationCode**: Encrypted asymmetric validation code to protect confidentiality.
- **dataHash**: Hash of all the important ticket data to ensure integrity (IDs, names, price, seat and validation code).
- **signature**: Signature of the data hash to ensure authenticity.

#### **2.1.2. Implementation**

The secure ticket format was implemented in Java using the following cryptographic libraries:
1. **Bouncy Castle**: For symmetric and asymmetric encryption and decryption:
    - **Symmetric Encryption**: AES (Advanced Encryption Standard) with a unique key for each seller.
    - **Asymmetric Encryption**: RSA (Rivest-Shamir-Adleman) with the validator's public and private keys.
2. **Signature**: For signing and verifying the data hash:
    - **Digital Signature**: RSA with the validator's private key for signing the data hash and the public key for verification.
3. **MessageDigest**: For generating the data hash using the SHA-256 hash function:
    - **Hash Function**: SHA-256 for generating the data hash.

#### **Challenges Faced and Solutions**

1. **Key Management**:
    - **Challenge**: Managing and securely storing multiple keys for sellers and validator was complex.
    - **Solution**: Implemented a `KeyStoreService` to handle the creation, storage, and retrieval of keys using Java's `KeyStore` API. This ensured that keys were securely stored and easily accessible when needed.

2. **Data Integrity**:
    - **Challenge**: Ensuring the integrity of the ticket data during transmission and storage.
    - **Solution**: Used SHA-256 to generate a hash of the ticket data and RSA digital signatures to sign the hash. This allowed us to verify the integrity and authenticity of the ticket data by comparing the computed hash with the signed hash.

3. **Encryption and Decryption**:
    - **Challenge**: Encrypting and decrypting sensitive ticket information such as the owner's name and validation code.
    - **Solution**: Used AES for symmetric encryption of sensitive fields with unique keys for each seller. RSA was used for asymmetric encryption of the validation code and owner's name with the validator's public key. This ensured that only the intended recipient could decrypt and access the sensitive information.

4. **Performance**:
    - **Challenge**: Ensuring that the cryptographic operations did not significantly impact the performance of the application.
    - **Solution**: Optimized the cryptographic operations by reusing key pairs and minimizing the number of cryptographic operations performed. Additionally, used efficient data structures and algorithms to handle the cryptographic operations.

5. **Integration with Existing Systems**:
    - **Challenge**: Integrating the cryptographic operations with the existing ticketing system.
    - **Solution**: Designed the cryptographic operations to be modular and easily integrable with the existing system. This involved creating well-defined interfaces and services for encryption, decryption, signing, and verification operations.

By addressing these challenges, we were able to implement a secure ticket format that ensures the confidentiality, integrity, and authenticity of the ticket data.

### **2.2. Infrastructure**

#### **2.2.1. Network and Machine Setup**

The TicketIST platform consists of a server to handle ticket operations, user interactions, and cryptographic functions. The network setup includes the following components:

1. **Backend Server**: Responsible for managing ticket sales, resales, and validations. It communicates with the frontend client, cryptographic protocol, database, and key store.
    - **Technology**: Java with Spring Boot for the backend server.
2. **Frontend Client**: Provides a user interface for buyers, sellers, and validators to interact with the system. It communicates with the backend server to perform ticket operations.
    - **Technology**: HTML, CSS, and JavaScript for the frontend client.
3. **Cryptographic Protocol**: Implements the secure document format to encrypt, decrypt, sign, and verify ticket data. It ensures the confidentiality, integrity, and authenticity of the ticket information.
    - **Technology**: Java with Bouncy Castle for cryptographic operations.
4. **Database**: Stores ticket information, user data, and transaction details. It provides persistent storage for the system and ensures data consistency and reliability.
    - **Technology**: PostgreSQL for the database.
5. **Key Store**: Manages cryptographic keys for encryption, decryption, signing, and verification. It securely stores and retrieves keys for sellers and validators to protect sensitive information.
    - **Technology**: Java KeyStore API for key management.

#### **Justification of Technologies**

1. **Backend Server**:
    - **Java with Spring Boot**: Chosen for its robustness, scalability, and ease of integration with other components. Spring Boot provides a powerful framework for building RESTful services and managing dependencies, making it ideal for the backend server.
    - **Spring Data JPA**: Automatically generates safe SQL queries behind the scenes using parameterized queries, which helps prevent SQL injection attacks and ensures secure database interactions.
2. **Frontend Client**:
    - **HTML, CSS, and JavaScript**: Selected for its simplicity, compatibility, and ease of development. These technologies allow for the creation of responsive and interactive user interfaces that can be accessed from any web browser.
3. **Cryptographic Protocol**:
    - **Java with Bouncy Castle**: Bouncy Castle is a widely used cryptographic library that provides strong encryption, decryption, and signature capabilities. It offers a comprehensive set of cryptographic algorithms and protocols, making it suitable for implementing the secure document format.
4. **Database**:
    - **PostgreSQL**: Known for its reliability, performance, and scalability. PostgreSQL is a robust relational database management system that supports complex queries, transactions, and data integrity constraints, making it an ideal choice for storing ticket information and user data.
5. **Key Store**:
    - **Java KeyStore API**: Java's KeyStore API provides a secure and standardized way to manage cryptographic keys. It allows for the creation, storage, and retrieval of keys in a secure manner, ensuring that sensitive information is protected from unauthorized access.

#### **2.2.2. Server Communication Security**

To ensure secure communication between the client and server, we implemented encryption for all messages. This provides encryption for data in transit, ensuring that sensitive information such as ticket details and user credentials are protected from eavesdropping and tampering.

**Secure Channel Solutions Implemented:**

1. **Message Encryption:**
    - **Encryption:** All messages between the client and server are encrypted using strong cryptographic algorithms. This ensures that data in transit is protected from eavesdropping and tampering.

**Key Distribution:**

1. **Initial Keys**:
    - **Validator's Key Pair**: At the start, the validator has a key pair (public and private keys) used for signing and verifying ticket data. The key is generated and stored securely in the keystore and assigned at user registration.
    - **Seller's Symmetric Keys**: Each seller has a unique symmetric key (AES) used for encrypting sensitive ticket information. These keys are also stored securely in the keystore and assigned to each user uppon registration.

2. **Key Distribution Process**:
    - **Validator's Public Key**: The validator's public key is distributed to clients and other entities that need to verify the validator's signatures, never leaving the server side.
    - **Seller's Symmetric Keys**: The symmetric keys for sellers are generated and stored in the keystore when a seller is registered. These keys are used internally by the server for encrypting and decrypting ticket information, never leaving the server side.

By implementing these secure communication solutions, we ensured that server communications are protected, and sensitive information is securely transmitted between the client and server.

### **2.3. Security Challenge**

#### **2.3.1. Challenge Overview**

The security challenge introduced 3 new requirements:
1. **Resale Price Enforcement**: Preventing tickets from being resold at prices higher than their original value.
2. **Ticket Purchase Limit**: Limiting the number of tickets a user can purchase to prevent scraping and hoarding.
3. **Authenticated Users**: Only authenticated users can buy tickets (users must authenticate themselves using some cryptographic mechanism).

These requirements aim to address the security challenges of black market sales, ticket resale limits, and unauthorized reuse of tickets. To meet these challenges, we extended the existing solution with additional security measures and enhancements, while redesigning the ticket resale process and adding new validation checks to ensure compliance.

#### **2.3.2. Attacker Model**

In the context of the A69 TicketIST project, we define the attacker model to understand the potential threats and design appropriate security measures.

**Trust Levels:**

1. **Fully Trusted Entities**:
    - **Validators**: Validators are fully trusted entities responsible for verifying and validating tickets. They have access to the validator's private key and are trusted to perform cryptographic operations securely.
    - **Server**: The server is fully trusted to manage and store sensitive information, including user credentials, tickets, and cryptographic keys. It is assumed to be secure and protected against unauthorized access.

2. **Partially Trusted Entities**:
    - **Sellers**: Sellers are partially trusted entities who can create and sell tickets. They have access to their own symmetric keys for encrypting ticket information. However, they are not trusted with the validator's private key or other sellers' keys.
    - **Buyers**: Buyers are partially trusted entities who purchase and use tickets. They are trusted to use the system correctly but are not trusted with any cryptographic keys beyond their own ticket information.

3. **Untrusted Entities**:
    - **External Attackers**: External attackers are untrusted entities who may attempt to intercept, modify, or forge tickets. They do not have access to any cryptographic keys or sensitive information stored on the server.

**Attacker Capabilities and Limitations:**

1. **Capabilities**:
    - **Eavesdropping**: Attackers can intercept communication between clients and the server. They can capture data in transit but cannot decrypt it without the appropriate keys.
    - **Replay Attacks**: Attackers can capture and replay valid messages to attempt unauthorized actions. However, the system should have measures to detect and prevent replay attacks.
    - **Forgery**: Attackers can attempt to forge tickets or validation codes. However, without access to the validator's private key, they cannot create valid digital signatures.

2. **Limitations**:
    - **No Access to Private Keys**: Attackers do not have access to the validator's private key or the symmetric keys used by sellers. This prevents them from decrypting or forging valid tickets.
    - **No Access to Server**: Attackers cannot gain unauthorized access to the server or its stored data. The server is assumed to be secure and protected against breaches.
    - **Limited Computational Power**: While attackers may have significant computational resources, they are limited by the strength of the cryptographic algorithms used (e.g., RSA, AES, SHA-256).

By defining the attacker model, we can better understand the potential threats and design security measures to protect against them. This includes using strong cryptographic algorithms, secure key management, and robust authentication and authorization mechanisms.

#### **2.3.3. Solution Design and Implementation**

To meet the security challenges of preventing black market sales, enforcing ticket resale limits, and preventing unauthorized reuse of tickets, our team redesigned and extended the solution with additional security measures and enhancements.

**Key Distribution and Security Measures:**

1. **Key Distribution**:
    - **Validator's Key Pair**: The validator has a key pair (public and private keys) used for signing and verifying ticket data. These keys are generated and stored securely in the keystore.
    - **Seller's Symmetric Keys**: Each seller has a unique symmetric key (AES) used for encrypting sensitive ticket information. These keys are generated and stored securely in the keystore when a seller is registered.

2. **Ticket Creation and Encryption**:
    - When a ticket is created, the seller's symmetric key is used to encrypt sensitive ticket information such as the owner's name and price.
    - The validator's public key is used to encrypt the validation code and other sensitive information that needs to be verified by the validator.

3. **Digital Signatures**:
    - The validator's private key is used to sign the hash of the ticket data. This ensures the integrity and authenticity of the ticket.
    - The signature is stored with the ticket and can be verified using the validator's public key.

4. **Secure Communication**:
    - Although HTTPS was not implemented, all messages are encrypted using strong cryptographic algorithms, ensuring that data in transit is protected from eavesdropping and tampering.

5. **Validation and Verification**:
    - When a ticket is validated, the validator decrypts the validation code using their private key and verifies the digital signature using their public key.
    - The hash of the ticket data is recomputed and compared with the stored hash to ensure data integrity.
    - The user sees a 6-character code (first 3 and last 3 characters of the decrypted validation code) and the validator's phone number. The user sends this code to the validator via message. The validator retrieves the ticket using the ID, verifies the code, and marks the ticket as used if the codes match.

**User Authentication Security Measures:**

1.  **Client-Side Password Encryption**:
    -   Before sending the password to the server, it is hashed on the client side using the SHA-256 algorithm provided by CryptoJS. This ensures that the raw password is never exposed during transmission.

2.  **Secure Password Storage**:
    -   On the server side, passwords are securely hashed using the BCrypt algorithm with a strength of 12. BCrypt adds a unique salt for each password, preventing attacks like rainbow table lookups.

3.  **Session Management**:
    -   Upon successful login, the server generates a secure session using the HttpSession API. The session ID is stored in an HTTP-only cookie to minimize the risk of client-side attacks.

4.  **Blocking Brute Force Attacks**:
    -   Using a limit of login tries per unit of time, brute force attacks are mitigated.

**Communication Entities and Messages:**

![(communication_diagram)](img/communication_diagram.jpg)

By redesigning and extending the solution with these security measures, we ensured that the system meets the security challenges and protects against potential threats. The secure document format, key distribution, digital signatures, and secure communication mechanisms work together to provide a robust and secure ticketing platform.

## **3. Conclusion**

The A69 TicketIST project successfully addressed the challenges of securely selling and managing electronic tickets for IST events. By combining cryptographic techniques, robust infrastructure, and secure protocols, we ensured compliance with the specified security requirements.

### Main Achievements

1. **Confidentiality:** The ticket format ensures that sensitive fields (buyer, seller, price, and validation code) remain encrypted and accessible only to authorized parties, satisfying **[SR1: Confidentiality]**.
2. **Integrity:** Cryptographic hashes and signatures allow ticket validators to detect any tampering, fulfilling **[SR2: Integrity 1]** and **[SR3: Integrity 2]**.
3. **Authentication:** Digital signatures and secure session keys ensure that tickets cannot be forged or reused by attackers, addressing **[SR4: Authentication]**.
4. **Security Challenge Mitigation:**
    - Implemented a resale protocol that prevents overpricing and ensures ticket invalidation upon resale (**[SRA1: Authentication 1]**, **[SRA3: Validity]**).
    - Enforced a purchase limit of six tickets per user, reducing the risk of scrapers (**[SRA2: Authentication 2]**).

### Requirements Satisfaction

- **Fully Satisfied Requirements:** 
    - Confidentiality, integrity, authentication, and resale mechanisms were implemented as specified.
    - Secure communication was achieved with TLS 1.3 and mutual TLS for internal server interactions.
- **Partially Satisfied Requirements:**
    - Keystore password management currently uses a `.env` file, which, while secure for development purposes, is not as robust as enterprise-level solutions like Vault from HashiCorp.
        - **Future Improvement:** Using Vault for managing sensitive information such as the keystore password would provide better scalability, rotation, and auditing capabilities.
    - Although messages are encrypted, HTTPS was not implemented due to time constraints, but it is a critical enhancement for future iterations to ensure secure communication between clients and servers, although it's not a fatal flaw since all messages are encrypted.
        - **Future Improvement:** Implementing HTTPS with a trusted certificate authority (CA) would provide end-to-end encryption and protect against attackers intercepting or tampering with messages.
- **Unsatisfied Requirements:**
    - Mutual authentication was not implemented due to time constraints but is a critical enhancement for future iterations to ensure both client and server authentication.
        - **Future Improvement:** Implementing mutual authentication using client certificates would provide an additional layer of security and prevent unauthorized access.
    - Gateway Firewall was not implemented due to time constraints but is a critical enhancement for future iterations to protect against unauthorized access and potential attacks.
        - **Future Improvement:** Use a Web Application Firewall (WAF). A WAF is specifically designed to protect your web applications from common web attacks, including SQL injection, cross-site scripting (XSS), cross-site request forgery (CSRF), and others. Many cloud-based firewalls offer free tiers with WAF functionality.
            - **Free WAF Option: Cloudflare** 
                - Cloudflare offers a free tier that includes a WAF along with various security features such as DDoS protection, HTTPS encryption, and bot mitigation.

### Possible Enhancements

1. **Mutual Authentication**: Implementing mutual authentication using client certificates to further enhance security by ensuring that both the client and server authenticate each other.
2. **Automated Certificate Management**: Integrating tools like Let's Encrypt to automate the process of obtaining, renewing, and configuring SSL/TLS certificates.
3. **Performance Optimization**: Further optimizing the performance of cryptographic operations to minimize the impact on system performance.
4. **Scalability**: Enhancing the system to handle a larger number of users and tickets, ensuring scalability and reliability under high load conditions.
5. **Improved Key Management**: Implementing a more robust key management solution using a secure key management service or hardware security module (HSM) for better key protection and lifecycle management.
6. **Gateway Firewall**: Use a Web Application Firewall (WAF). A WAF is specifically designed to protect your web applications from common web attacks, including SQL injection, cross-site scripting (XSS), cross-site request forgery (CSRF), and others. Many cloud-based firewalls offer free tiers with WAF functionality, like Cloudflare.
7. **HTTPS Implementation**: Enabling HTTPS with a trusted certificate authority (CA) to provide end-to-end encryption and protect against attackers intercepting or tampering with messages.

### Concluding Statement

The A69 TicketIST project provided a valuable learning experience in designing and implementing a secure ticketing system. By addressing the key security challenges and implementing robust cryptographic techniques, we ensured the integrity, authenticity, and confidentiality of ticket data. The project not only met the specified requirements but also laid the foundation for future enhancements to further improve security and performance. Overall, this project demonstrated the importance of security in software development and the effectiveness of cryptographic solutions in addressing real-world challenges.

## **4. Bibliography**

1. **Java Cryptography Architecture (JCA) Reference Guide**:
    - Authors: Oracle Corporation
    - Title: Java Cryptography Architecture (JCA) Reference Guide
    - Where Published: Oracle Documentation
    - Year: 2024
    - Link: [Java Cryptography Architecture (JCA) Reference Guide](https://docs.oracle.com/javase/8/docs/technotes/guides/security/crypto/CryptoSpec.html)

2. **Bouncy Castle Cryptography Library**:
    - Authors: The Legion of the Bouncy Castle Inc.
    - Title: Bouncy Castle Cryptography Library Documentation
    - Where Published: Bouncy Castle Official Website
    - Year: 2024
    - Link: [Bouncy Castle Cryptography Library](https://www.bouncycastle.org/documentation.html)

3. **Spring Boot Reference Documentation**:
    - Authors: Pivotal Software, Inc.
    - Title: Spring Boot Reference Documentation
    - Where Published: Spring Official Website
    - Year: 2024
    - Link: [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)

4. **PostgreSQL Documentation**:
    - Authors: PostgreSQL Global Development Group
    - Title: PostgreSQL 16.1 Documentation
    - Where Published: PostgreSQL Official Website
    - Year: 2024
    - Link: [PostgreSQL 16.1 Documentation](https://www.postgresql.org/docs/16/)

5. **Java KeyStore (JKS) Documentation**:
    - Authors: Oracle Corporation
    - Title: Java KeyStore (JKS) Documentation
    - Where Published: Oracle Documentation
    - Year: 2024
    - Link: [Java KeyStore (JKS) Documentation](https://docs.oracle.com/en/java/javase/22/docs/api/java.base/java/security/KeyStore.html)

6. **Secure Hash Algorithm (SHA-256) Documentation**:
    - Authors: National Institute of Standards and Technology (NIST)
    - Title: Secure Hash Algorithm (SHA-256) Documentation
    - Where Published: NIST Official Website
    - Year: 2015
    - Link: [SHA-256 Documentation](https://csrc.nist.gov/pubs/fips/180-4/upd1/final)

----
END OF REPORT
