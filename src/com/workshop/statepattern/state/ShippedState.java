package com.workshop.statepattern.state;

import com.workshop.statepattern.context.OrderContext;

/**
 * ShippedState — ConcreteState #3
 *
 * Represents an order that is in transit with a carrier.
 * Valid transitions: deliver() → DeliveredState
 * Invalid actions:  confirm(), ship() (already done), cancel() (in transit).
 */
public class ShippedState implements OrderState {

    private static final ShippedState INSTANCE = new ShippedState();

    private ShippedState() {}

    public static ShippedState getInstance() {
        return INSTANCE;
    }

    // -------------------------------------------------------------------------
    // Valid transitions
    // -------------------------------------------------------------------------

    /**
     * Moves the order to DeliveredState once the customer signs for the package.
     */
    @Override
    public void deliver(OrderContext context) {
        System.out.println("[ShippedState]   ✔ Package received by customer — order delivered.");
        context.setState(DeliveredState.getInstance());
    }

    // -------------------------------------------------------------------------
    // Invalid transitions
    // -------------------------------------------------------------------------

    @Override
    public void confirm(OrderContext context) {
        System.out.println("[ShippedState]   ⚠ Order is already confirmed and shipped.");
    }

    @Override
    public void ship(OrderContext context) {
        System.out.println("[ShippedState]   ⚠ Order is already in transit.");
    }

    /**
     * Cancellation is not allowed once the package is with the carrier.
     * A separate RETURN process would be needed (extensible via a new state).
     */
    @Override
    public void cancel(OrderContext context) {
        System.out.println("[ShippedState]   ⚠ Cannot cancel: package is already in transit. Please request a return after delivery.");
    }

    @Override
    public String getStateName() {
        return "SHIPPED";
    }
}
