public class IndividualSubscription extends Subscription {

    public IndividualSubscription(String name, double price) {
        super(name, price);
    }

    @Override
    public String getType() {
        return "Individual";
    }

    @Override
    public double getMonthlyCost() {
        return getPrice(); // user pays the full price
    }
}
