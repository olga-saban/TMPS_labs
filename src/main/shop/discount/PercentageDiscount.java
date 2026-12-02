package main.shop.discount;

import main.shop.model.Item;

import java.util.List;

//ConcreteStrategy: a fixed percentage off the whole order
public class PercentageDiscount implements DiscountStrategy {
    private final double percent;

    public PercentageDiscount(double percent) {
        if (percent < 0 || percent > 100) throw new IllegalArgumentException("Percent must be 0..100");
        this.percent = percent;
    }

    @Override
    public String getName() { return String.format("%.0f%% off", percent); }

    @Override
    public double calculate(List<Item> items) {
        double subtotal = 0;
        for (Item item : items) subtotal += item.getPrice();
        return subtotal * percent / 100;
    }
}
