package main.shop.observer;

//Observer interface
//anything that wants to know what happens to orders
@FunctionalInterface
public interface OrderListener {
    void onOrderEvent(OrderEvent event);
}
