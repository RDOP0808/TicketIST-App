package ticketIst.dto;

public class UserDTO {
    private int id;
    private String username;
    private String name;
    private String phone;
    private String password;

    public UserDTO() {
    }

    public UserDTO(int id, String username, String name, String phone, String password) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.phone = phone;
        this.password = password;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}