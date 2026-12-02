package main.shop.discount;

import main.shop.model.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//ConcreteStrategy: "3 for 2" - for every 3 items the cheapest one is free
public class BuyThreePayTwoDiscount implements DiscountStrategy {
    @Override
    public String getName() { return "3 for 2"; }

    @Override
    public double calculate(List<Item> items) {
        List<Double> prices = new ArrayList<>();
        for (Item item : items) prices.add(item.getPrice());
        Collections.sort(prices);                       // cheapest first

        int free = items.size() / 3;
        double discount = 0;
        for (int i = 0; i < free; i++) discount += prices.get(i);
        return discount;
    }
}
