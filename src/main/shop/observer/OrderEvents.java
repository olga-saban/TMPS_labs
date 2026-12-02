package main.shop.observer;

import java.util.ArrayList;
import java.util.List;

//Subject keeps the list of listeners and notifies all of them
// The publisher (CheckoutFacade) does not know which listeners exist
public class OrderEvents {
    private final List<OrderListener> listeners = new ArrayList<>();

    public void subscribe(OrderListener listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    public void unsubscribe(OrderListener listener) {
        listeners.remove(listener);
    }

    public void publish(OrderEvent event) {
        for (OrderListener listener : List.copyOf(listeners)) {   // copy: a listener may unsubscribe itself
            listener.onOrderEvent(event);
        }
    }

    public int count() { return listeners.size(); }
}
