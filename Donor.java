public class Donor {
    private int id;
    private String name;
    private String email;
    private double amount;

    public Donor(int id, String name, String email, double amount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.amount = amount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public double getAmount() { return amount; }
}
