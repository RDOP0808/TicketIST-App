package ticketIst.dto;

import java.time.LocalDateTime;

public class TicketForValidatorDto {
    private int id;
    private int eventId;
    private String sellerId;
    private int ownerId;
    private String ownerName;
    private LocalDateTime purchaseDate;
    private String price;
    private String seat;
    private String validationCode;

    // Constructor
    public TicketForValidatorDto(int id, int eventId, String sellerId, int ownerId, String ownerName, 
                     LocalDateTime purchaseDate, String price, String seat, String validationCode) {
        this.id = id;
        this.eventId = eventId;
        this.sellerId = sellerId;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.purchaseDate = purchaseDate;
        this.price = price;
        this.seat = seat;
        this.validationCode = validationCode;
    }

    // Default constructor
    public TicketForValidatorDto() {
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getEventId() {
        return eventId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public String getPrice() {
        return price;
    }

    public String getSeat() {
        return seat;
    }

    public String getValidationCode() {
        return validationCode;
    }
}
