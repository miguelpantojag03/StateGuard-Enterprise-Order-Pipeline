package com.workshop.statepattern.context;

import com.workshop.statepattern.model.OrderItem;
import com.workshop.statepattern.state.OrderState;
import com.workshop.statepattern.state.PendingState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * OrderContext — The Context class in the State Pattern.
 *
 * Responsibilities (SRP):
 *   1. Hold the reference to the current active state.
 *   2. Delegate every user action to that state object.
 *   3. Maintain order metadata (id, items, timestamps).
 *
 * The Context never decides what to do based on the state — delegation
 * eliminates all if/switch constructs.
 */
public class OrderContext {

    // -------------------------------------------------------------------------
    // Order metadata
    // -------------------------------------------------------------------------

    private final String        orderId;
    private final String        customerName;
    private final List<OrderItem> items;
    private final LocalDateTime   createdAt;
    private       LocalDateTime   lastUpdatedAt;

    // -------------------------------------------------------------------------
    // Current active state (the heart of the pattern)
    // -------------------------------------------------------------------------

    /** The current state in the order lifecycle. */
    private OrderState currentState;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    /**
     * Creates a new order and sets the initial state to PENDING.
     *
     * @param customerName the customer who placed the order
     * @param items        the list of purchased items
     */
    public OrderContext(String customerName, List<OrderItem> items) {
        this.orderId       = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.customerName  = customerName;
        this.items         = new ArrayList<>(items);  // defensive copy
        this.createdAt     = LocalDateTime.now();
        this.lastUpdatedAt = this.createdAt;
        this.currentState  = PendingState.getInstance();  // all orders start as PENDING
    }

    // -------------------------------------------------------------------------
    // State delegation — the pattern in action
    // -------------------------------------------------------------------------

    /** Delegates the confirm action to the current state. */
    public void confirm() {
        currentState.confirm(this);
        touch();
    }

    /** Delegates the ship action to the current state. */
    public void ship() {
        currentState.ship(this);
        touch();
    }

    /** Delegates the deliver action to the current state. */
    public void deliver() {
        currentState.deliver(this);
        touch();
    }

    /** Delegates the cancel action to the current state. */
    public void cancel() {
        currentState.cancel(this);
        touch();
    }

    // -------------------------------------------------------------------------
    // State management (called by ConcreteState classes)
    // -------------------------------------------------------------------------

    /**
     * Updates the active state. Intended to be called only by ConcreteState
     * objects during a valid transition.
     *
     * @param newState the next state in the lifecycle
     */
    public void setState(OrderState newState) {
        this.currentState = newState;
    }

    // -------------------------------------------------------------------------
    // Utility and display
    // -------------------------------------------------------------------------

    /** Prints a formatted summary of the order. */
    public void printSummary() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        System.out.println();
        System.out.println("+------------------------------------------------------+");
        System.out.printf ("|  Order ID   : %-38s|%n", orderId);
        System.out.printf ("|  Customer   : %-38s|%n", customerName);
        System.out.printf ("|  Status     : %-38s|%n", currentState.getStateName());
        System.out.printf ("|  Created    : %-38s|%n", createdAt.format(fmt));
        System.out.printf ("|  Updated    : %-38s|%n", lastUpdatedAt.format(fmt));
        System.out.println("+------------------------------------------------------+");
        System.out.println("|  Items:                                              |");
        items.forEach(item -> System.out.printf("|  %-52s|%n", item.toString()));
        System.out.println("+------------------------------------------------------+");
        System.out.printf ("|  TOTAL      : $%-37.2f|%n", calculateTotal());
        System.out.println("+------------------------------------------------------+");
        System.out.println();
    }

    /** Calculates the total cost of all items in the order. */
    public double calculateTotal() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    /** Updates the lastUpdatedAt timestamp. */
    private void touch() {
        this.lastUpdatedAt = LocalDateTime.now();
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public String     getOrderId()      { return orderId;      }
    public String     getCustomerName() { return customerName; }
    public OrderState getCurrentState() { return currentState; }

    /** Returns an unmodifiable view of the items list (encapsulation). */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}
