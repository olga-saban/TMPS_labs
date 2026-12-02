package main.shop.app;

import main.shop.discount.BuyThreePayTwoDiscount;
import main.shop.discount.DiscountStrategy;
import main.shop.discount.NoDiscount;
import main.shop.discount.PercentageDiscount;
import main.shop.facade.CheckoutFacade;
import main.shop.model.Cart2;
import main.shop.model.Item;
import main.shop.model.Order2;
import main.shop.observer.ConsoleLogListener;
import main.shop.observer.EmailReceiptListener;
import main.shop.observer.OrderEvents;
import main.shop.observer.SalesStatistics;
import main.shop.payment.Payable;
import main.shop.payment.PaymentFactoryProvider;
import main.shop.payment.PaymentResult;
import main.shop.receipt.ReceiptPrinter2;

//client -> facade -> proxy -> decorators -> real payment
//the order uses a discount Strategy, receipts are built by a Template Method
//and the facade notifies Observers (log, e-mail, statistics)
public class ConsoleDemo {
    private static final OrderEvents events = new OrderEvents();
    private static final SalesStatistics stats = new SalesStatistics();
    private static final CheckoutFacade facade = new CheckoutFacade(5000, events);

    public static void main(String[] args) {
        events.subscribe(new ConsoleLogListener());
        events.subscribe(new EmailReceiptListener("customer@example.com"));
        events.subscribe(stats);

        run("card", new Item("Keyboard", 59.99), 2, new NoDiscount(), false);
        run("paypal", new Item("Mouse", 29.99), 3, new BuyThreePayTwoDiscount(), true);   // paid, then refunded
        run("crypto", new Item("Monitor", 249.99), 2, new PercentageDiscount(10), false);
        run("paypal", new Item("Desktop PC", 1199.99), 5, new NoDiscount(), false);       // 5999.95 > limit 5000: blocked by the proxy

        System.out.println("\n=== Statistics (Observer) ===");
        System.out.println(stats);
    }

    private static void run(String method, Item item, int qty, DiscountStrategy discount, boolean refund) {
        System.out.println("\n=== " + qty + " x " + item.getName() + " by " + method
                + ", discount: " + discount.getName() + " ===");
        Cart2 cart = new Cart2();
        for (int i = 0; i < qty; i++) cart.add(item);
        Order2 order = new Order2(cart.toItems(), discount);
        Payable payment = PaymentFactoryProvider.getFactory(method).createPayment();
        PaymentResult result = facade.checkout(order, payment);
        System.out.print(ReceiptPrinter2.getInstance().format(order, payment, result));

        if (refund && facade.refund(order, payment, result)) {
            System.out.print(ReceiptPrinter2.getInstance().format(order, payment, result, true));
        }
    }
}
