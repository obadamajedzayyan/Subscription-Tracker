import java.util.Locale;

public class SharedSubscription extends Subscription {
    public static final int MIN_PEOPLE = 2;

    private int peopleCount;

    public SharedSubscription(String name, double price, int peopleCount) {
        super(name, price);
        if (peopleCount < MIN_PEOPLE) {
            throw new IllegalArgumentException("People count must be at least " + MIN_PEOPLE + ".");
        }
        this.peopleCount = peopleCount;
    }

    public int getPeopleCount() { return peopleCount; }

    @Override
    public String getType() {
        return "Shared (" + peopleCount + " people)";
    }

    @Override
    public double getMonthlyCost() {
        return getPrice() / peopleCount; // do NOT call super.getMonthlyCost() (it is abstract)
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s | %s | Full: %.2f | Your share: %.2f | Saves: %.2f",
                getName(), getType(), getPrice(), getMonthlyCost(), getMonthlySavings());
    }
}
