package com.workshop.statepattern.state;

import com.workshop.statepattern.context.OrderContext;

/**
 * DeliveredState — ConcreteState #4 (terminal / success)
 *
 * Represents an order successfully received by the customer.
 * This is a terminal state — no further transitions are expected.
 * All actions are logged as informational no-ops.
 */
public class DeliveredState implements OrderState {

    private static final DeliveredState INSTANCE = new DeliveredState();

    private DeliveredState() {}

    public static DeliveredState getInstance() {
        return INSTANCE;
    }

    // -------------------------------------------------------------------------
    // All transitions are terminal — order lifecycle is complete
    // -------------------------------------------------------------------------

    @Override
    public void confirm(OrderContext context) {
        System.out.println("[DeliveredState] ⚠ Order is already completed. No action needed.");
    }

    @Override
    public void ship(OrderContext context) {
        System.out.println("[DeliveredState] ⚠ Order is already delivered. No action needed.");
    }

    @Override
    public void deliver(OrderContext context) {
        System.out.println("[DeliveredState] ⚠ Order is already delivered. No action needed.");
    }

    @Override
    public void cancel(OrderContext context) {
        System.out.println("[DeliveredState] ⚠ Cannot cancel a delivered order. Please initiate a return request.");
    }

    @Override
    public String getStateName() {
        return "DELIVERED";
    }
}
