package main.shop.model;

import main.shop.discount.DiscountStrategy;
import main.shop.discount.NoDiscount;

import java.util.List;

//Strategy pattern Context - the order delegates the discount calculation to a DiscountStrategy
public class Order2 {
    private static int counter = 0;

    private final String id;
    private final List<Item> items;
    private DiscountStrategy discount;

    public Order2(List<Item> items) {
        this(items, new NoDiscount());
    }

    public Order2(List<Item> items, DiscountStrategy discount) {
        this.id = String.format("A-%04d", ++counter);   // A-0001, A-0002...
        this.items = List.copyOf(items);
        setDiscountStrategy(discount);
    }

    public String getId() { return id; }
    public List<Item> getItems() { return items; }

    public DiscountStrategy getDiscountStrategy() { return discount; }

    // the strategy can be swapped at runtime
    public void setDiscountStrategy(DiscountStrategy discount) {
        this.discount = discount == null ? new NoDiscount() : discount;
    }

    public double getSubtotal() {
        double sum = 0;
        for (Item item : items) {
            sum += item.getPrice();
        }
        return sum;
    }

    // rounded to cents and never more than the subtotal
    public double getDiscount() {
        double d = Math.round(discount.calculate(items) * 100) / 100.0;
        return Math.max(0, Math.min(d, getSubtotal()));
    }

    public double getTotal() {
        return Math.round((getSubtotal() - getDiscount()) * 100) / 100.0;
    }
}
