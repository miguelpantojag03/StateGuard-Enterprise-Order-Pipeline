package com.workshop.statepattern.state;

import com.workshop.statepattern.context.OrderContext;

/**
 * CancelledState — ConcreteState #5 (terminal / failure)
 *
 * Represents an order that has been cancelled at any allowable stage.
 * This is a terminal state — once cancelled, the order cannot be reactivated.
 * All actions are treated as invalid and produce clear feedback.
 */
public class CancelledState implements OrderState {

    private static final CancelledState INSTANCE = new CancelledState();

    private CancelledState() {}

    public static CancelledState getInstance() {
        return INSTANCE;
    }

    // -------------------------------------------------------------------------
    // All transitions are invalid — order is permanently cancelled
    // -------------------------------------------------------------------------

    @Override
    public void confirm(OrderContext context) {
        System.out.println("[CancelledState] ⚠ Order is cancelled and cannot be confirmed. Place a new order.");
    }

    @Override
    public void ship(OrderContext context) {
        System.out.println("[CancelledState] ⚠ Order is cancelled. Shipping is not possible.");
    }

    @Override
    public void deliver(OrderContext context) {
        System.out.println("[CancelledState] ⚠ Order is cancelled. Delivery is not possible.");
    }

    @Override
    public void cancel(OrderContext context) {
        System.out.println("[CancelledState] ⚠ Order is already cancelled.");
    }

    @Override
    public String getStateName() {
        return "CANCELLED";
    }
}
