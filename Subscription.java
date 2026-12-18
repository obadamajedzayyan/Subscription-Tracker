import java.util.Locale;

public abstract class Subscription {
    private String name;
    private double price; // full monthly price (before sharing or discount)

    public Subscription(String name, double price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        if (price < 0 || Double.isNaN(price) || Double.isInfinite(price)) {
            throw new IllegalArgumentException("Price must be a valid number (0 or more).");
        }
        this.name = name.trim();
        this.price = price;
    }

    // Every child MUST define these two methods
    public abstract String getType();
    public abstract double getMonthlyCost();

    public String getName() { return name; }
    public double getPrice() { return price; }

    // Calls the abstract method -> polymorphism decides which version runs
    public double getMonthlySavings() { return price - getMonthlyCost(); }

    public double getAnnualCost() { return getMonthlyCost() * 12.0; }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %s | Your share: %.2f / month",
                name, getType(), getMonthlyCost());
    }
}
