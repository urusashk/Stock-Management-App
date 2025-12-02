package database;

public class User {
    private int userId;
    private String fullname;
    private String phone;
    private String email;
    private String username;
    private String password;
    private double availableBalance;
    private int totalBuy;

    // Constructors
    public User() { }

    public User(int userId, String fullname, String phone, String email, String username, String password, double availableBalance, int totalBuy) {
        this.userId = userId;
        this.fullname = fullname;
        this.phone = phone;
        this.email = email;
        this.username = username;
        this.password = password;
        this.availableBalance = availableBalance;
        this.totalBuy = totalBuy;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullname() { return fullname; }
    public void setFullname(String fullname) { this.fullname = fullname; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public double getAvailableBalance() { return availableBalance; }
    public void setAvailableBalance(double availableBalance) { this.availableBalance = availableBalance; }

    public int getTotalBuy() { return totalBuy; }
    public void setTotalBuy(int totalBuy) { this.totalBuy = totalBuy; }
}
