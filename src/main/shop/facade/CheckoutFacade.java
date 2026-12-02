package main.shop.facade;

import main.shop.checkout.CheckoutService;
import main.shop.decorator.LoggingPayment;
import main.shop.decorator.RetryPayment;
import main.shop.model.Order2;
import main.shop.observer.OrderEvent;
import main.shop.observer.OrderEvents;
import main.shop.payment.Payable;
import main.shop.payment.PaymentResult;
import main.shop.payment.Refundable;
import main.shop.proxy.LimitedPaymentProxy;

//one simple call for the window. It builds the payment chain
//Proxy -> Decorator -> Decorator -> real payment and runs the checkout
public class CheckoutFacade {
    private final double limit;
    private final OrderEvents events;

    public CheckoutFacade(double limit) { this(limit, new OrderEvents()); }

    public CheckoutFacade(double limit, OrderEvents events) {
        this.limit = limit;
        this.events = events;
    }

    public PaymentResult checkout(Order2 order, Payable payment) {
        Payable chain = new LimitedPaymentProxy(
                new LoggingPayment(new RetryPayment(payment, 2)), limit);
        PaymentResult result = new CheckoutService(chain).checkout(order);   // client code uses only the Payable interface

        OrderEvent.Type type = result.isSuccess() ? OrderEvent.Type.PAID : OrderEvent.Type.FAILED;
        events.publish(new OrderEvent(type, order, payment, result));
        return result;
    }

    public boolean refund(Order2 order, Payable payment, PaymentResult result) {
        if (!result.isSuccess() || !(payment instanceof Refundable)) return false;
        ((Refundable) payment).refund(order.getTotal());
        events.publish(new OrderEvent(OrderEvent.Type.REFUNDED, order, payment, result));
        return true;
    }

    public OrderEvents getEvents() { return events; }
}
