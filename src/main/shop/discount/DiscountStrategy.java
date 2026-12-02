package main.shop.discount;

import main.shop.model.Item;

import java.util.List;

//Strategy interface: one way of calculating the discount of an order
//The order (Context) only knows this interface, so the discount rule can be swapped at runtime
public interface DiscountStrategy {
    String getName();

    double calculate(List<Item> items);
}
