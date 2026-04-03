package ticketIst.dto;

import java.time.LocalDateTime;

public class EventDto {
    private int id;
    private LocalDateTime date;
    private String name;

    // Constructor
    public EventDto() {
    }

    public EventDto(int id, LocalDateTime date, String name) {
        this.id = id;
        this.date = date;
        this.name = name;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
