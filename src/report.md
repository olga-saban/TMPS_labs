# Topic: *Behavioral Design Patterns*
Author: Saban Olga
------
## Objectives:
__1. Get familiar with the behavioral design patterns and how they distribute responsibilities and communication between objects.__

__2. Extend the project of Lab 2 (Online Shop) instead of writing isolated demos.__

__3. Implement at least 3 behavioral design patterns that work together, depend on abstractions and can be extended with new classes only.__

## Domain: Online Shop
The domain is the online shop from Labs 1 and 2. The customer picks products from a catalog, adds them to a cart, chooses a **discount** and a payment method (Card, PayPal or Crypto), pays, receives a receipt and can ask for a refund when the payment method supports it. After every payment or refund the shop reacts automatically: it writes a log line, sends an e-mail receipt and updates the sales statistics.

In this lab three behavioral patterns were added to this flow:
* the **discount** of an order is calculated by an interchangeable algorithm (**Strategy**);
* the text receipt and the e-mail receipt are built by one fixed algorithm with different steps (**Template Method**);
* the checkout announces what happened to the order to any number of listeners (**Observer**).

The Lab 2 payment chain (Facade → Proxy → Decorators → real payment) and the Lab 1 patterns (Singleton, Factory Method, Prototype) are reused. The application can be used from the console demo or from the Swing window (the GUI is optional).

Main classes (package `main.shop.*`):

| Class | Responsibility |
|---|---|
| `app.ConsoleDemo`, `app.Main`, `app.ShopWindow2` | client code: console demo, Swing window |
| `model.Item`, `model.Cart2`, `model.Order2` | domain: product, cart, order; `Order2` is the **Strategy Context** |
| `discount.DiscountStrategy`, `NoDiscount`, `PercentageDiscount`, `BuyThreePayTwoDiscount` | **Strategy**: ways to calculate the discount |
| `receipt.ReceiptTemplate`, `ReceiptPrinter2`, `EmailReceipt` | **Template Method**: receipt algorithm and two receipts |
| `observer.OrderEvents`, `OrderListener`, `OrderEvent` | **Observer**: subject, observer interface, event data |
| `observer.ConsoleLogListener`, `EmailReceiptListener`, `SalesStatistics` | **Observer**: concrete observers |
| `facade.CheckoutFacade` | Facade (Lab 2); now also **publishes** the order events |
| `proxy.LimitedPaymentProxy`, `decorator.*` | Proxy and Decorators (Lab 2) |
| `payment.*` | payment methods and their factories (Lab 1) |

## Used Behavioral Patterns:
* **Strategy**: `Order2` delegates the discount to a `DiscountStrategy` (`NoDiscount`, `PercentageDiscount`, `BuyThreePayTwoDiscount`). The strategy is chosen by the user and can be swapped while the program runs.
* **Template Method**: `ReceiptTemplate.format()` is a `final` method that fixes the steps *header → item lines → totals → footer*. `ReceiptPrinter2` (text receipt) and `EmailReceipt` (e-mail) implement the steps differently.
* **Observer**: `CheckoutFacade` publishes `PAID`, `FAILED` and `REFUNDED` events to `OrderEvents`. `ConsoleLogListener`, `EmailReceiptListener` and `SalesStatistics` receive them; listeners can subscribe and unsubscribe at runtime.

## Some Theory:
Behavioral design patterns deal with **how objects communicate and share responsibilities**: who decides, who reacts and how an algorithm or a request moves between objects, so that behavior can change without rewriting the classes that use it. There are eleven patterns in the list of this work:

| Pattern | Idea | Possible use in this shop |
|---|---|---|
| **Chain of Responsibility** | passes a request along a chain of handlers until one handles it | order validation: `StockCheck → AddressCheck → FraudCheck` |
| **Command** | turns a request into an object that can be queued, logged or undone | `AddToCartCommand` / `RemoveFromCartCommand` with an undo history |
| **Interpreter** *(good to know)* | defines a grammar and evaluates sentences of a simple language | promo-code rules like `total > 100 AND items >= 3` |
| **Iterator** | traverses a collection without exposing its structure | iterating the catalog page by page or by category |
| **Mediator** | objects communicate through a central mediator instead of each other | a `CheckoutMediator` between the cart, payment box and total label in the window |
| **Memento** | captures and restores an object's state without breaking encapsulation | saving the cart before checkout and restoring it if the payment fails |
| **Observer** | notifies dependent objects automatically when something changes | `OrderEvents` notifies the log, the e-mail and the statistics |
| **State** | changes an object's behavior when its internal state changes | order lifecycle `New → Paid → Shipped → Refunded` |
| **Strategy** | defines interchangeable algorithms and chooses one at runtime | `DiscountStrategy` for the order |
| **Template Method** | fixes an algorithm's skeleton in a base class, subclasses override steps | `ReceiptTemplate` with text and e-mail receipts |
| **Visitor** | adds new operations to an object structure without changing its classes | export the catalog to CSV / JSON, tax calculation per product type |

The three patterns used in the project (Strategy, Template Method and Observer) are explained in the next sections. The other patterns are not implemented in the code and are described only as theory.

**Strategy vs Template Method.** Both let one part of an algorithm vary. **Strategy** uses *composition*: the whole algorithm is a separate object behind an interface and it can be replaced at runtime (`order.setDiscountStrategy(...)`). **Template Method** uses *inheritance*: the base class keeps the algorithm and the subclass fills in only some steps; the choice is made when the object is created. Here the discount rule changes often and is chosen by the user, so it is a Strategy; the receipts always have the same structure, so they are a Template Method.

## Project Structure:
```text
src/
├── main/shop/
│   ├── app/        ConsoleDemo.java, Main.java, ShopWindow2.java      (client code)
│   ├── model/      Item.java, Cart2.java, Order2.java                 <- Strategy: Context
│   ├── discount/   DiscountStrategy.java                              <- Strategy: interface
│   │               NoDiscount.java, PercentageDiscount.java,
│   │               BuyThreePayTwoDiscount.java                        <- Strategy: concrete
│   ├── receipt/    ReceiptTemplate.java                               <- Template Method: abstract class
│   │               ReceiptPrinter2.java, EmailReceipt.java            <- Template Method: concrete
│   ├── observer/   OrderEvents.java                                   <- Observer: subject
│   │               OrderListener.java, OrderEvent.java                <- Observer: interface, event
│   │               ConsoleLogListener.java, EmailReceiptListener.java,
│   │               SalesStatistics.java                               <- Observer: concrete
│   ├── facade/     CheckoutFacade.java                                (Lab 2, publishes events)
│   ├── proxy/      LimitedPaymentProxy.java                           (Lab 2)
│   ├── decorator/  PaymentDecorator.java, LoggingPayment.java, RetryPayment.java   (Lab 2)
│   ├── checkout/   CheckoutService.java
│   ├── payment/    Payable.java, Refundable.java, *Payment.java, *PaymentFactory.java   (Lab 1)
│   ├── catalog/    ItemList2.java                                     (Lab 1, Singleton)
│   └── ui/         Theme2.java
├── test/           StrategyTest.java, TemplateMethodTest.java, ObserverTest.java,
│                   DecoratorTest.java, ProxyTest.java, FacadeTest.java, Stubs.java
└── items2.csv
lib/  junit-4.13.1.jar, hamcrest-core-1.3.jar
docs/ demo-output.txt, test-output.txt
test.sh, run.sh, README.md, REPORT.md
```

## Implementation:

### 1. Strategy
**Problem.** The shop needs several discount rules (no discount, a percentage promo, "3 for 2") and new ones will be added (black Friday, loyalty card...). If `Order2.getTotal()` contained `if (type == PERCENT) ... else if (type == THREE_FOR_TWO) ...`, every new rule would mean editing the order class, and the rule could not be changed by the user while the shop is running.

**Solution.** Every rule is a class that implements `DiscountStrategy`. `Order2` (the Context) holds a `DiscountStrategy` and only calls `calculate(items)`; it never checks which concrete strategy it has. The client (window or demo) chooses the strategy and passes it to the order.

```mermaid
classDiagram
    class Order2 {
        <<Context>>
        -items : List~Item~
        -discount : DiscountStrategy
        +setDiscountStrategy(DiscountStrategy)
        +getSubtotal() double
        +getDiscount() double
        +getTotal() double
    }
    class DiscountStrategy {
        <<interface>>
        +getName() String
        +calculate(List~Item~) double
    }
    class NoDiscount {
        +calculate(List~Item~) double
    }
    class PercentageDiscount {
        -percent : double
        +calculate(List~Item~) double
    }
    class BuyThreePayTwoDiscount {
        +calculate(List~Item~) double
    }
    class ShopWindow2 {
        <<Client>>
        -discounts : List~DiscountStrategy~
        -selectedDiscount() DiscountStrategy
    }
    Order2 o-- DiscountStrategy : has-a (delegates)
    DiscountStrategy <|.. NoDiscount : implements
    DiscountStrategy <|.. PercentageDiscount : implements
    DiscountStrategy <|.. BuyThreePayTwoDiscount : implements
    ShopWindow2 ..> DiscountStrategy : chooses at runtime
    ShopWindow2 ..> Order2 : creates
```

Context ([Order2.java](src/main/shop/model/Order2.java)) and one concrete strategy ([BuyThreePayTwoDiscount.java](src/main/shop/discount/BuyThreePayTwoDiscount.java)):
```java
public class Order2 {
    private DiscountStrategy discount;

    public void setDiscountStrategy(DiscountStrategy discount) {      // swapped at runtime
        this.discount = discount == null ? new NoDiscount() : discount;
    }

    public double getDiscount() {                                      // delegation to the strategy
        double d = Math.round(discount.calculate(items) * 100) / 100.0;
        return Math.max(0, Math.min(d, getSubtotal()));
    }

    public double getTotal() {
        return Math.round((getSubtotal() - getDiscount()) * 100) / 100.0;
    }
}

public class BuyThreePayTwoDiscount implements DiscountStrategy {
    @Override
    public double calculate(List<Item> items) {
        List<Double> prices = new ArrayList<>();
        for (Item item : items) prices.add(item.getPrice());
        Collections.sort(prices);                       // cheapest first
        int free = items.size() / 3;
        double discount = 0;
        for (int i = 0; i < free; i++) discount += prices.get(i);
        return discount;
    }
}
```
`Order2` knows only the `DiscountStrategy` interface and has no `if/else` on the type of discount, so a new rule is one new class. The order also protects itself: the discount is rounded to cents and can never be bigger than the subtotal.

**Behavior changes at runtime.** In the window the customer chooses the strategy in the **Discount** box; the total is recalculated immediately and the chosen strategy is passed to the new order ([ShopWindow2.java](src/main/shop/app/ShopWindow2.java)):
```java
private List<DiscountStrategy> discounts = List.of(
        new NoDiscount(), new PercentageDiscount(10), new BuyThreePayTwoDiscount());
...
Order2 order = new Order2(cart2.toItems(), selectedDiscount());   // Strategy chosen by the customer
```
For 3 × Mouse (29.99): *No discount* → 89.97 EUR, *10% off* → 80.97 EUR, *3 for 2* → 59.98 EUR.

**Unit tests** ([StrategyTest.java](src/test/StrategyTest.java)):

| Test | What it checks |
|---|---|
| `eachStrategyGivesItsExpectedDiscount` | for items 10+20+30+40: `NoDiscount` gives 0, `PercentageDiscount(10)` gives 10, `BuyThreePayTwoDiscount` gives 10 (the cheapest item) and 0 for fewer than 3 items |
| `strategyCanBeSwappedAtRuntime` | the same `Order2` object has total 100 with the default strategy, 75 after `setDiscountStrategy(new PercentageDiscount(25))` and 90 after switching to "3 for 2" |

```text
JUnit version 4.13.1
..
Time: 0.018

OK (2 tests)
```

**Limitations.** A new strategy is a new class, but to appear in the window it must be added to the `discounts` list in `ShopWindow2` (one line in the client, not in the order). Only one strategy can be applied to an order; combining discounts would need a composite strategy.

### 2. Template Method
**Problem.** The shop builds two different receipts: the text receipt in the window/console and a short e-mail for the customer. Both must have the same structure (header, the grouped items, totals with the status, footer) and the same rules (items are grouped by quantity; the status is `FAILED`, `REFUNDED` or `PAID`). Writing two independent `format` methods would duplicate the grouping and the status logic, and the two receipts could drift apart.

**Solution.** `ReceiptTemplate` contains the **template method** `format()`. It is `final`, so the order of the steps cannot be changed by a subclass. The steps that differ (`header`, `itemLine`, `totals`) are `abstract`; `footer` and `showItems` are **hooks** with a default. The shared code (grouping the items, computing the status, formatting money) is written once in the base class.

```mermaid
classDiagram
    class ReceiptTemplate {
        <<abstract>>
        +format(Order2, Payable, PaymentResult, boolean) String
        +format(Order2, Payable, PaymentResult) String
        #header(StringBuilder, Order2, Payable, PaymentResult)*
        #itemLine(StringBuilder, Item, int)*
        #totals(StringBuilder, Order2, String)*
        #showItems() boolean
        #footer(StringBuilder, Order2)
        -groupItems(Order2) Map
        -status(PaymentResult, boolean) String
        #money(double) String
    }
    class ReceiptPrinter2 {
        <<ConcreteClass>>
        +getInstance() ReceiptPrinter2
        #header(...)
        #itemLine(...)
        #totals(...)
        #footer(...)
    }
    class EmailReceipt {
        <<ConcreteClass>>
        -customerEmail : String
        #header(...)
        #itemLine(...)
        #totals(...)
        #footer(...)
    }
    ReceiptTemplate <|-- ReceiptPrinter2 : extends
    ReceiptTemplate <|-- EmailReceipt : extends
    note for ReceiptTemplate "format() is final: the template method<br>showItems() and footer() are hooks"
    ShopWindow2 ..> ReceiptTemplate : format()
    EmailReceiptListener --> EmailReceipt : uses
```

Code ([ReceiptTemplate.java](src/main/shop/receipt/ReceiptTemplate.java)):
```java
public abstract class ReceiptTemplate {

    public final String format(Order2 order, Payable payment, PaymentResult result, boolean refunded) {
        StringBuilder sb = new StringBuilder();
        header(sb, order, payment, result);                              // step 1
        if (showItems()) {                                               // hook
            for (Map.Entry<Item, Integer> e : groupItems(order).entrySet()) {
                itemLine(sb, e.getKey(), e.getValue());                  // step 2
            }
        }
        totals(sb, order, status(result, refunded));                     // step 3
        footer(sb, order);                                               // step 4 (hook)
        return sb.toString();
    }

    protected abstract void header(StringBuilder sb, Order2 order, Payable payment, PaymentResult result);
    protected abstract void itemLine(StringBuilder sb, Item item, int quantity);
    protected abstract void totals(StringBuilder sb, Order2 order, String status);

    protected boolean showItems() { return true; }
    protected void footer(StringBuilder sb, Order2 order) { }
}
```
In the diagram, methods marked `*` are abstract steps, `showItems()` and `footer()` are hooks, and `ReceiptPrinter2` is also the Lab 1 Singleton. The base class calls the subclass ("Hollywood principle": *don't call us, we'll call you*); because `format()` is `final`, `ReceiptPrinter2` and `EmailReceipt` can change *how* a step looks but never *which* steps run or in what order.

The same order produces two different receipts ([docs/demo-output.txt](docs/demo-output.txt)):
```text
--- RECEIPT ---                          To: customer@example.com
Order:    A-0002                         Subject: Your order A-0002
Method:   PayPal
Tx ID:    PAYPAL-002                     Hello! Here is a summary of your order paid by PayPal:
------------------------------------       - Mouse x3
Mouse                   3 x    29.99     You saved 29.99 EUR (3 for 2).
------------------------------------     Total: 59.98 EUR - PAID
Subtotal: 89.97 EUR                      Thank you for shopping with us!
Discount: -29.99 EUR (3 for 2)
Amount:   59.98 EUR
Status:   PAID
------------------------------------
```

**Unit tests** ([TemplateMethodTest.java](src/test/TemplateMethodTest.java)):

| Test | What it checks |
|---|---|
| `sameStepsInSameOrderDifferentImplementations` | for the same order, both receipts follow header → items → totals → footer (the item line comes before the total), but with their own text: `--- RECEIPT ---` / `To: ...`, `Discount: -10.00 EUR (10% off)` / `Thank you for shopping with us!` |
| `sharedStatusStepAndTemplateMethodIsFinal` | the status written once in the base class works for both subclasses (`REFUNDED` in the e-mail, `FAILED` in the text receipt), and `ReceiptTemplate.format(...)` is `final` (checked with reflection), so subclasses cannot change the algorithm |

```text
JUnit version 4.13.1
..
Time: 0.02

OK (2 tests)
```

**Limitations.** The receipt type is chosen when the object is created (inheritance), not at runtime. `ReceiptPrinter2` is also a Singleton from Lab 1, so it cannot take parameters (for example a currency); `EmailReceipt` shows how a receipt with its own data (the address) is created normally.

### 3. Observer
**Problem.** After a payment several unrelated things must happen: write a log, send an e-mail receipt, update the sales statistics and refresh the label in the window. If `CheckoutFacade` called each of them directly, it would depend on all these classes, and every new reaction (an SMS, a loyalty-points counter) would require editing the facade.

**Solution.** `OrderEvents` is the **Subject**: it keeps a list of `OrderListener` objects and notifies all of them in `publish()`. `CheckoutFacade` only publishes an `OrderEvent` (`PAID`, `FAILED` or `REFUNDED` with the order, the payment and the result); it does not know who listens. The client decides which listeners exist and can subscribe or unsubscribe them while the program runs.

```mermaid
classDiagram
    class OrderEvents {
        <<Subject>>
        -listeners : List~OrderListener~
        +subscribe(OrderListener)
        +unsubscribe(OrderListener)
        +publish(OrderEvent)
    }
    class OrderListener {
        <<interface>>
        +onOrderEvent(OrderEvent)
    }
    class OrderEvent {
        -type : Type
        -order : Order2
        -payment : Payable
        -result : PaymentResult
    }
    class ConsoleLogListener {
        +onOrderEvent(OrderEvent)
    }
    class EmailReceiptListener {
        -receipt : EmailReceipt
        +onOrderEvent(OrderEvent)
    }
    class SalesStatistics {
        -paid : int
        -failed : int
        -refunded : int
        -revenue : double
        +onOrderEvent(OrderEvent)
    }
    class CheckoutFacade {
        <<Publisher>>
        -events : OrderEvents
        +checkout(Order2, Payable) PaymentResult
        +refund(Order2, Payable, PaymentResult) boolean
    }
    OrderEvents o-- OrderListener : notifies 0..*
    OrderListener <|.. ConsoleLogListener : implements
    OrderListener <|.. EmailReceiptListener : implements
    OrderListener <|.. SalesStatistics : implements
    CheckoutFacade --> OrderEvents : publish()
    OrderEvents ..> OrderEvent : sends
```

Subject ([OrderEvents.java](src/main/shop/observer/OrderEvents.java)) and the publisher ([CheckoutFacade.java](src/main/shop/facade/CheckoutFacade.java)):
```java
public class OrderEvents {
    private final List<OrderListener> listeners = new ArrayList<>();

    public void subscribe(OrderListener listener) {
        if (listener != null && !listeners.contains(listener)) listeners.add(listener);
    }

    public void unsubscribe(OrderListener listener) { listeners.remove(listener); }

    public void publish(OrderEvent event) {
        for (OrderListener listener : List.copyOf(listeners)) {   // copy: a listener may unsubscribe itself
            listener.onOrderEvent(event);
        }
    }
}

// CheckoutFacade.checkout(...)
PaymentResult result = new CheckoutService(chain).checkout(order);
OrderEvent.Type type = result.isSuccess() ? OrderEvent.Type.PAID : OrderEvent.Type.FAILED;
events.publish(new OrderEvent(type, order, payment, result));
```
The subject depends only on the `OrderListener` interface, so any class (or even a lambda, as in the window) can be a listener. The loop goes over a copy of the list, so a listener can unsubscribe during the notification; listeners only read the event and never publish new ones, so there are no update loops.

**Behavior changes at runtime.** The window subscribes four listeners, the last one is a lambda that refreshes the statistics label ([ShopWindow2.java](src/main/shop/app/ShopWindow2.java)):
```java
events.subscribe(new ConsoleLogListener());
events.subscribe(new EmailReceiptListener("customer@example.com"));
events.subscribe(stats);
events.subscribe(event -> statsLabel.setText(stats.toString()));
```

**Unit tests** ([ObserverTest.java](src/test/ObserverTest.java)):

| Test | What it checks |
|---|---|
| `allSubscribersNotifiedUnsubscribedNot` | two subscribed listeners both receive `PAID`; after `unsubscribe(b)` the next checkout reaches only `a` (2 events) and `b` stays at 1 |
| `facadePublishesPaidFailedRefundedToStatistics` | through the facade: a paid order, an order over the limit and a refunded card order give `paid = 2`, `failed = 1`, `refunded = 1`, revenue 50; a refund attempt with Crypto (not refundable) publishes nothing |

```text
JUnit version 4.13.1
..
Time: 0.025

OK (2 tests)
```

**Limitations.** The listeners are called synchronously in the same thread; a slow listener (a real e-mail server) would block the checkout, so a real system would use a queue. Listeners are notified in the order they subscribed.

### How the patterns work together
All three patterns are used on **one execution path** — the Pay button (or `ConsoleDemo.run`) — together with the Lab 1 and Lab 2 patterns:

```text
ShopWindow2.pay()
   |-- new Order2(cart2.toItems(), selectedDiscount())     <- Strategy chosen by the user (+ Prototype copies, Lab 1)
   '-- CheckoutFacade.checkout(order, payment)              <- Facade (Lab 2)
          |-- CheckoutService.checkout(order)
          |      '-- pay(order.getTotal())                   <- total calculated by the Strategy
          |             '-- Proxy -> Logging -> Retry -> CardPayment   (Lab 2, payment made by Factory Method, Lab 1)
          '-- events.publish(new OrderEvent(PAID, ...))       <- Observer
                 |-- ConsoleLogListener      [EVENT] PAID order A-0002, 59.98 EUR
                 |-- EmailReceiptListener -> EmailReceipt.format()   <- Template Method
                 |-- SalesStatistics         revenue += 59.98
                 '-- lambda                  refreshes the label
   '-- ReceiptPrinter2.format(order, ...)                    <- Template Method (+ Singleton, Lab 1)
```
So the **Strategy** decides the amount that is paid, the **Observer** announces the result, and one of the observers builds its text with the **Template Method**; the receipts also show the name of the strategy that was used. Every link goes through an interface or an abstract class (`DiscountStrategy`, `Payable`, `OrderListener`, `ReceiptTemplate`).

**Open for extension.** A new variant is added with new classes only:
* a new discount → `class LoyaltyDiscount implements DiscountStrategy`;
* a new reaction to orders → `class SmsListener implements OrderListener` + one `subscribe(...)` call in the client;
* a new receipt → `class PdfReceipt extends ReceiptTemplate`.
  `Order2`, `OrderEvents`, `CheckoutFacade` and `ReceiptTemplate` do not change.

## Running the Project:
Java 17 or newer. Run from the project root:

```bash
./test.sh        # compiles and runs all 13 unit tests with one command (offline, JUnit jars in lib/)
./run.sh demo    # console demo: 4 orders with different discounts, one refund, one blocked payment
./run.sh gui     # Swing window (optional)
```
In IntelliJ IDEA: right-click `src/test` → **Run 'All Tests'**, or run `ConsoleDemo` / `Main`.

### Example: order with the "3 for 2" strategy, paid and refunded (console demo)
```text
=== 3 x Mouse by paypal, discount: 3 for 2 ===
[LOG] paying 59.98 with PayPal
[PayPal] Paid 59.98 EUR
[LOG] result: OK PAYPAL-002
[EVENT] PAID     order A-0002, 59.98 EUR, PayPal
[EMAIL]
To: customer@example.com
...
[PayPal] Refunded 59.98 EUR
[EVENT] REFUNDED order A-0002, 59.98 EUR, PayPal
...
=== Statistics (Observer) ===
Paid: 3 | Failed: 1 | Refunded: 1 | Revenue: 569.96 EUR
```
Full output: [docs/demo-output.txt](docs/demo-output.txt).

### Test results
`./test.sh` runs the tests of Lab 3 (Strategy, Template Method, Observer) and Lab 2 (Decorator, Proxy, Facade). Full log: [docs/test-output.txt](docs/test-output.txt):
```text
JUnit version 4.13.1
.............
Time: 0.065

OK (13 tests)
```

## Conclusions / Screenshots / Results
In this laboratory work I studied the behavioral design patterns and applied three of them to the online shop from the previous labs:

* **Strategy** was applied in `DiscountStrategy` with `NoDiscount`, `PercentageDiscount` and `BuyThreePayTwoDiscount`; `Order2` is the context. The discount is chosen by the user and can be changed while the program runs; the tests confirmed that each strategy gives its own result and that the same order changes its total when the strategy is swapped.
* **Template Method** was applied in `ReceiptTemplate` with `ReceiptPrinter2` and `EmailReceipt`. The order of the steps is fixed by a `final` method, the grouping of items and the status are written once, and each receipt only fills in its own steps.
* **Observer** was applied in `OrderEvents`, `OrderListener` and the three concrete listeners. The facade only publishes events and does not know who reacts; listeners can be added and removed at runtime, and the tests confirmed that unsubscribed listeners receive nothing.

The patterns cooperate on one execution path: the strategy calculates the amount that goes through the Lab 2 payment chain, the facade announces the result to the observers, and the e-mail observer builds its text with the template method.

What was harder than expected: choosing between Strategy and Template Method, because both let a part of the algorithm vary — the deciding question was whether the choice must change at runtime (discount: yes; receipt structure: no). Also, `ReceiptPrinter2` was already a Singleton from Lab 1, so it had to become a subclass of the template without changing its output. In IntelliJ, the test folder is nested inside the main source folder, which caused "package org.junit does not exist" until JUnit was added to the whole module.

What I would design differently: register the available strategies in one place (a small registry or factory) so the window does not list them; allow combining discounts with a composite strategy; send the events asynchronously so a slow listener cannot block the payment; move the tests to a separate `test/` folder next to `src/` with Maven or Gradle; and replace the Singleton `ReceiptPrinter2` with a normal object passed to the window, which would make it easier to test. Other behavioral patterns would also fit naturally: **State** for the order lifecycle (New → Paid → Refunded instead of the `refunded` flag), and **Command** with undo for the cart actions.