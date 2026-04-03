package ticketIst.dto;

import java.time.LocalDateTime;

public class TicketDto {
    private int id;
    private int eventId;
    private String seat;
    private String price;
    private LocalDateTime purchaseDate;
    private String ownerName;
    private String eventName;
    private boolean isOnSale;
    private LocalDateTime eventDate;
    private boolean unusable;
    private String sellerId;
    private String validationCode;
    private String phoneNumber;

    // Constructor
    public TicketDto(){

    }
    
    public TicketDto(int id, int eventId, String seat, String price, LocalDateTime purchaseDate, String ownerName, 
            String eventName, LocalDateTime eventDate,  boolean isOnSale, boolean unusable, String sellerId) {
        this.id = id;
        this.eventId = eventId;
        this.seat = seat;
        this.price = price;
        this.purchaseDate = purchaseDate;
        this.ownerName = ownerName;
        this.eventDate = eventDate;
        this.eventName = eventName;
        this.isOnSale = isOnSale;
        this.unusable = unusable;
        this.sellerId = sellerId;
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

    public String getSeat() {
        return seat;
    }

    public void setSeat(String seat) {
        this.seat = seat;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
        this.price = price;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDateTime getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDateTime eventDate) {
        this.eventDate = eventDate;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public boolean isOnSale() {
        return isOnSale;
    }

    public void setOnSale(boolean isOnSale) {
        this.isOnSale = isOnSale;
    }

    public boolean getUnusable() {
        return unusable;
    }

    public void setUnusable(boolean unusable) {
        this.unusable = unusable;
    }

    public String getValidationCode() {
        return validationCode;
    }

    public void setValidationCode(String validationCode) {
        this.validationCode = validationCode;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
