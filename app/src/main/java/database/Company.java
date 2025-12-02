package database;
public class Company {
    private int companyId;
    private String companyName;
    private int sharesQty;
    private double sharePrice;

    // Constructors
    public Company() {}

    public Company(String companyName, int sharesQty, double sharePrice) {
        this.companyName = companyName;
        this.sharesQty = sharesQty;
        this.sharePrice = sharePrice;
    }

    // Getters and Setters
    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public int getSharesQty() { return sharesQty; }
    public void setSharesQty(int sharesQty) { this.sharesQty = sharesQty; }

    public double getSharePrice() { return sharePrice; }
    public void setSharePrice(double sharePrice) { this.sharePrice = sharePrice; }
}