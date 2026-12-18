import java.util.Locale;

public class AnnualSubscription extends Subscription {
    public static final double MIN_DISCOUNT = 0.0;
    public static final double MAX_DISCOUNT = 90.0;

    private double discountPercent;

    public AnnualSubscription(String name, double price, double discountPercent) {
        super(name, price);
        if (Double.isNaN(discountPercent) || Double.isInfinite(discountPercent)
                || discountPercent < MIN_DISCOUNT || discountPercent > MAX_DISCOUNT) {
            throw new IllegalArgumentException("Discount must be between "
                    + (int) MIN_DISCOUNT + " and " + (int) MAX_DISCOUNT + " percent.");
        }
        this.discountPercent = discountPercent;
    }

    public double getDiscountPercent() { return discountPercent; }

    @Override
    public String getType() {
        if (discountPercent == Math.rint(discountPercent)) {          // whole number: 20 -> "-20%"
            return "Annual (-" + (int) discountPercent + "%)";
        }
        return String.format(Locale.US, "Annual (-%.1f%%)", discountPercent); // 12.5 -> "-12.5%"
    }

    @Override
    public double getMonthlyCost() {
        return getPrice() * (1.0 - discountPercent / 100.0); // do NOT call super.getMonthlyCost()
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %s | Full: %.2f | Your share: %.2f | Saves: %.2f",
                getName(), getType(), getPrice(), getMonthlyCost(), getMonthlySavings());
    }
}
