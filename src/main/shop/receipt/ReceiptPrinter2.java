package main.shop.receipt;

import main.shop.model.Item;
import main.shop.model.Order2;
import main.shop.payment.Payable;
import main.shop.payment.PaymentResult;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

//only builds and prints receipts (Single Responsibility)
//Singleton: a shared receipt formatter/print service for the entire app

public class ReceiptPrinter2 extends ReceiptTemplate {
    private static final class Holder {
        private static final ReceiptPrinter2 INSTANCE = new ReceiptPrinter2();
    }

    private static final String LINE = "------------------------------------";

    private ReceiptPrinter2() {
    }

    public static ReceiptPrinter2 getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    protected void header(StringBuilder sb, Order2 order, Payable payment, PaymentResult result) {
        sb.append("--- RECEIPT ---\n");
        sb.append("Order:    ").append(order.getId()).append('\n');
        sb.append("Method:   ").append(payment.getName()).append('\n');
        sb.append("Tx ID:    ").append(result.getTransactionId()).append('\n');
        sb.append(LINE).append('\n');
    }

    @Override
    protected void itemLine(StringBuilder sb, Item item, int quantity) {
        sb.append(String.format(Locale.US, "%-22s %2d x %8.2f", item.getName(), quantity, item.getPrice()))
                .append('\n');
    }

    @Override
    protected void totals(StringBuilder sb, Order2 order, String status) {
        sb.append(LINE).append('\n');
        if (order.getDiscount() > 0) {
            sb.append("Subtotal: ").append(money(order.getSubtotal())).append('\n');
            sb.append("Discount: -").append(money(order.getDiscount()))
                    .append(" (").append(order.getDiscountStrategy().getName()).append(")\n");
        }
        sb.append("Amount:   ").append(money(order.getTotal())).append('\n');
        sb.append("Status:   ").append(status).append('\n');
    }

    @Override
    protected void footer(StringBuilder sb, Order2 order) {
        sb.append(LINE).append('\n');
    }

    public void print(Order2 order, Payable payment, PaymentResult result) {
        System.out.print(format(order, payment, result));
    }
}
