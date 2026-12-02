package main.shop.observer;

import main.shop.model.Order2;
import main.shop.payment.Payable;
import main.shop.payment.PaymentResult;

//The data the subject sends to every observer
public class OrderEvent {
    public enum Type { PAID, FAILED, REFUNDED }

    private final Type type;
    private final Order2 order;
    private final Payable payment;
    private final PaymentResult result;

    public OrderEvent(Type type, Order2 order, Payable payment, PaymentResult result) {
        this.type = type;
        this.order = order;
        this.payment = payment;
        this.result = result;
    }

    public Type getType() { return type; }
    public Order2 getOrder() { return order; }
    public Payable getPayment() { return payment; }
    public PaymentResult getResult() { return result; }
}
