package main.shop.receipt;

import main.shop.model.Item;
import main.shop.model.Order2;
import main.shop.payment.Payable;
import main.shop.payment.PaymentResult;

//Template Method
// ConcreteClass - a short receipt sent by e-mail
// Same algorithm as ReceiptPrinter2 (inherited format()), different steps
public class EmailReceipt extends ReceiptTemplate {
    private final String customerEmail;

    public EmailReceipt(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    @Override
    protected void header(StringBuilder sb, Order2 order, Payable payment, PaymentResult result) {
        sb.append("To: ").append(customerEmail).append('\n');
        sb.append("Subject: Your order ").append(order.getId()).append('\n');
        sb.append('\n');
        sb.append("Hello! Here is a summary of your order paid by ").append(payment.getName()).append(":\n");
    }

    @Override
    protected void itemLine(StringBuilder sb, Item item, int quantity) {
        sb.append("  - ").append(item.getName()).append(" x").append(quantity).append('\n');
    }

    @Override
    protected void totals(StringBuilder sb, Order2 order, String status) {
        if (order.getDiscount() > 0) {
            sb.append("You saved ").append(money(order.getDiscount()))
              .append(" (").append(order.getDiscountStrategy().getName()).append(").\n");
        }
        sb.append("Total: ").append(money(order.getTotal())).append(" - ").append(status).append('\n');
    }

    @Override
    protected void footer(StringBuilder sb, Order2 order) {
        sb.append("Thank you for shopping with us!\n");
    }
}
