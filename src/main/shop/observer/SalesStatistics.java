package main.shop.observer;

import java.util.Locale;

//ConcreteObserver: counts orders and revenue of the shop
public class SalesStatistics implements OrderListener {
    private int paid;
    private int failed;
    private int refunded;
    private double revenue;

    @Override
    public void onOrderEvent(OrderEvent event) {
        double amount = event.getOrder().getTotal();
        switch (event.getType()) {
            case PAID:     paid++;     revenue += amount; break;
            case FAILED:   failed++;                      break;
            case REFUNDED: refunded++; revenue -= amount; break;
        }
    }

    public int getPaid() { return paid; }
    public int getFailed() { return failed; }
    public int getRefunded() { return refunded; }
    public double getRevenue() { return Math.round(revenue * 100) / 100.0; }

    @Override
    public String toString() {
        return String.format(Locale.US, "Paid: %d | Failed: %d | Refunded: %d | Revenue: %.2f EUR",
                paid, failed, refunded, getRevenue());
    }
}
