package ticketIst.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "event_id", nullable = false)
    private int eventId;

    @Column(name = "seller_id", nullable = false)
    private String sellerId;

    @Column(name = "owner_id", nullable = false)
    private int ownerId;

    @Column(name = "owner_name", nullable = false)
    private String ownerName;

    @Column(name = "owner_name_for_validator", nullable = false)
    private String ownerNameForValidator;

    @Column(name = "purchase_date")
    private LocalDateTime purchaseDate;

    @Column(nullable = false)
    private String price;

    @Column(nullable = false)
    private String seat;

    @Column(name = "validation_code", nullable = false, unique = true)
    private String validationCode;

    @Column(name = "is_on_sale", nullable = false)
    private boolean isOnSale;

    @Column(name = "data_hash", nullable = false)
    private String dataHash;

    @Column(nullable = false)
    private byte[] signature;

    @Column(name = "is_validated", nullable = false)
    private boolean isValidated = false;

    @Column(name = "unusable", nullable = false)
    private boolean unusable;

    // Default constructor
    public Ticket() {
    }

    public Ticket(int id, int eventId, String sellerId, int ownerId, String ownerName,
                  LocalDateTime purchaseDate, String price, String seat, String validationCode,
                  String isOnSale, String ownerSymetricKey, String validatorPublicKey, String ownerNameForValidator) {
        this.id = id;
        this.eventId = eventId;
        this.sellerId = sellerId; 
        this.ownerId = ownerId;
        this.ownerName = ownerName; 
        this.purchaseDate = purchaseDate;
        this.price = price; 
        this.seat = seat;
        this.validationCode = validationCode;
        if(isOnSale.equals("Y") || isOnSale.equals("f")){
            this.isOnSale = true;
        }else{
            this.isOnSale = false;
        }
        this.unusable=false;
        this.ownerNameForValidator = ownerNameForValidator;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEventId() {
        return eventId;
    }
    

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public String getSeat() {
        return seat;
    }

    public void setSeat(String seat) {
        this.seat = seat;
    }

    public String getValidationCode() {
        return validationCode;
    }

    public void setValidationCode(String validationCode) {
        this.validationCode = validationCode;
    }

    public boolean isOnSale() {
        return isOnSale;
    }

    public void setOnSale(boolean isOnSale) {
        this.isOnSale = isOnSale;
    }

    public String getDataHash() {
        return dataHash;
    }

    public void setDataHash(String dataHash) {
        this.dataHash = dataHash;
    }

    public byte[] getSignature() {
        return signature;
    }

    public void setSignature(byte[] signature) {
        this.signature = signature;
    }

    public boolean isValidated() {
        return isValidated;
    }

    public void setValidated(boolean isValidated) {
        this.isValidated = isValidated;
    }

    public String getOwnerNameForValidator() {
        return ownerNameForValidator;
    }

    public void setOwnerNameForValidator(String ownerNameForValidator) {
        this.ownerNameForValidator = ownerNameForValidator;

    }
    
    public boolean isUnusable() {
        return unusable;
    }

    public void setUnusable(boolean unusable) {
        this.unusable = unusable;
    }


    @Override
    public String toString() {
        return "Ticket{" +
                ", eventId=" + eventId +
                ", sellerId=" + sellerId +
                ", ownerId=" + ownerId +
                ", ownerName= " + ownerName +
                ", ownerNameForValidator='" + ownerNameForValidator + '\'' +
                ", price=" + price +
                ", seat='" + seat + '\'' +
                ", validationCode='" + validationCode + '\'' +
                '}';
    }

}
