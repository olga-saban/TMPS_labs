package main.shop.observer;

import java.util.Locale;

//ConcreteObserver writes every order event to the console
public class ConsoleLogListener implements OrderListener {
    @Override
    public void onOrderEvent(OrderEvent event) {
        System.out.printf(Locale.US, "[EVENT] %-8s order %s, %.2f EUR, %s%n",
                event.getType(), event.getOrder().getId(), event.getOrder().getTotal(),
                event.getPayment().getName());
    }
}
