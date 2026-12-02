package main.shop.discount;

import main.shop.model.Item;

import java.util.List;

//ConcreteStrategy: the customer pays the full price
public class NoDiscount implements DiscountStrategy {
    @Override
    public String getName() { return "No discount"; }

    @Override
    public double calculate(List<Item> items) { return 0; }
}
