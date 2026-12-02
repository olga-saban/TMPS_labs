package main.shop.observer;

import main.shop.receipt.EmailReceipt;

//ConcreteObserver "sends" an e-mail receipt when an order is paid or refunded.
//uses the EmailReceipt template (Template Method) to build the text
public class EmailReceiptListener implements OrderListener {
    private final EmailReceipt receipt;
    private String lastEmail = "";

    public EmailReceiptListener(String customerEmail) {
        this.receipt = new EmailReceipt(customerEmail);
    }

    @Override
    public void onOrderEvent(OrderEvent event) {
        if (event.getType() == OrderEvent.Type.FAILED) return;   // no e-mail for a failed payment
        boolean refunded = event.getType() == OrderEvent.Type.REFUNDED;
        lastEmail = receipt.format(event.getOrder(), event.getPayment(), event.getResult(), refunded);
        System.out.print("[EMAIL]\n" + lastEmail);
    }

    public String getLastEmail() { return lastEmail; }
}
