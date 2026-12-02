package main.shop.receipt;

import main.shop.model.Item;
import main.shop.model.Order2;
import main.shop.payment.Payable;
import main.shop.payment.PaymentResult;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

//format() fixes the order of the steps (header -> item lines -> totals -> footer)
// Subclasses only fill in the steps (abstract methods) and may override the hooks
public abstract class ReceiptTemplate {

    public final String format(Order2 order, Payable payment, PaymentResult result, boolean refunded) {
        StringBuilder sb = new StringBuilder();
        header(sb, order, payment, result);
        if (showItems()) {
            for (Map.Entry<Item, Integer> e : groupItems(order).entrySet()) {
                itemLine(sb, e.getKey(), e.getValue());
            }
        }
        totals(sb, order, status(result, refunded));
        footer(sb, order);
        return sb.toString();
    }

    public final String format(Order2 order, Payable payment, PaymentResult result) {
        return format(order, payment, result, false);
    }

    //steps that every receipt must implement
    protected abstract void header(StringBuilder sb, Order2 order, Payable payment, PaymentResult result);

    protected abstract void itemLine(StringBuilder sb, Item item, int quantity);

    protected abstract void totals(StringBuilder sb, Order2 order, String status);

    //hooks: optional steps with a defaul
    protected boolean showItems() { return true; }

    protected void footer(StringBuilder sb, Order2 order) { }

    //shared code used by all receipts
    private static Map<Item, Integer> groupItems(Order2 order) {
        Map<Item, Integer> lines = new LinkedHashMap<>();
        for (Item item : order.getItems()) lines.merge(item, 1, Integer::sum);
        return lines;
    }

    private static String status(PaymentResult result, boolean refunded) {
        return !result.isSuccess() ? "FAILED" : refunded ? "REFUNDED" : "PAID";
    }

    protected static String money(double value) {
        return String.format(Locale.US, "%.2f EUR", value);
    }
}
