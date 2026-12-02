package test;

import main.shop.discount.BuyThreePayTwoDiscount;
import main.shop.discount.NoDiscount;
import main.shop.discount.PercentageDiscount;
import main.shop.facade.CheckoutFacade;
import main.shop.model.Item;
import main.shop.model.Order2;
import main.shop.observer.OrderEvent;
import main.shop.observer.OrderEvents;
import main.shop.observer.OrderListener;
import main.shop.observer.SalesStatistics;
import main.shop.payment.CardPayment;
import main.shop.payment.CryptoPayment;
import main.shop.payment.PaymentResult;
import main.shop.receipt.EmailReceipt;
import main.shop.receipt.ReceiptPrinter2;

import java.util.ArrayList;
import java.util.List;

/** Plain-Java tests for Strategy, Template Method and Observer (no libraries needed). */
public class BehavioralPatternsTest {
    private static int passed, failed;

    public static void main(String[] args) {
        // ---------- Strategy ----------
        List<Item> items = List.of(new Item("A", 10), new Item("B", 20), new Item("C", 30), new Item("D", 40));

        check("no discount gives 0", new NoDiscount().calculate(items) == 0);
        check("10% of 100 is 10", near(new PercentageDiscount(10).calculate(items), 10));
        check("3 for 2: cheapest of 4 items is free", near(new BuyThreePayTwoDiscount().calculate(items), 10));
        check("3 for 2: two items -> nothing free", new BuyThreePayTwoDiscount().calculate(items.subList(0, 2)) == 0);

        Order2 order = new Order2(items);
        check("order uses NoDiscount by default", near(order.getTotal(), 100));
        order.setDiscountStrategy(new PercentageDiscount(10));
        check("swapping the strategy changes the total", near(order.getTotal(), 90));
        order.setDiscountStrategy(new BuyThreePayTwoDiscount());
        check("another strategy, another total", near(order.getTotal(), 90) && near(order.getDiscount(), 10));

        // ---------- Template Method ----------
        Order2 discounted = new Order2(items, new PercentageDiscount(10));
        PaymentResult ok = new PaymentResult(true, "TX-1");
        String text = ReceiptPrinter2.getInstance().format(discounted, new CardPayment(), ok);
        String mail = new EmailReceipt("a@b.c").format(discounted, new CardPayment(), ok, true);

        check("text receipt has header, discount and status",
                text.startsWith("--- RECEIPT ---") && text.contains("Discount: -10.00 EUR")
                        && text.contains("Amount:   90.00 EUR") && text.contains("Status:   PAID"));
        check("e-mail receipt has its own steps",
                mail.startsWith("To: a@b.c") && mail.contains("  - A x1") && mail.contains("Thank you"));
        check("shared status logic in the template (REFUNDED)", mail.contains("REFUNDED"));
        check("failed payment shows FAILED",
                ReceiptPrinter2.getInstance().format(order, new CardPayment(), new PaymentResult(false, "X"))
                        .contains("Status:   FAILED"));

        // ---------- Observer ----------
        OrderEvents events = new OrderEvents();
        List<OrderEvent.Type> received = new ArrayList<>();
        OrderListener recorder = e -> received.add(e.getType());
        SalesStatistics stats = new SalesStatistics();
        events.subscribe(recorder);
        events.subscribe(stats);
        CheckoutFacade facade = new CheckoutFacade(100, events);

        Order2 small = new Order2(List.of(new Item("Pen", 50)));
        Stubs.CountingPayment stub = new Stubs.CountingPayment(0);
        PaymentResult r = facade.checkout(small, stub);
        check("facade publishes PAID", r.isSuccess() && received.equals(List.of(OrderEvent.Type.PAID)));

        facade.checkout(new Order2(List.of(new Item("TV", 500))), new Stubs.CountingPayment(0));
        check("over-limit payment publishes FAILED", received.get(1) == OrderEvent.Type.FAILED);

        Order2 card = new Order2(List.of(new Item("Cable", 20)));
        PaymentResult cr = facade.checkout(card, new CardPayment());
        check("refund publishes REFUNDED", facade.refund(card, new CardPayment(), cr)
                && received.get(received.size() - 1) == OrderEvent.Type.REFUNDED);
        check("crypto cannot be refunded, no event",
                !facade.refund(card, new CryptoPayment(), cr) && received.size() == 4);

        check("statistics observer counted everything",
                stats.getPaid() == 2 && stats.getFailed() == 1 && stats.getRefunded() == 1
                        && near(stats.getRevenue(), 50));

        events.unsubscribe(recorder);
        facade.checkout(small, stub);
        check("unsubscribed listener gets nothing", received.size() == 4 && stats.getPaid() == 3);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.001; }

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }
}
