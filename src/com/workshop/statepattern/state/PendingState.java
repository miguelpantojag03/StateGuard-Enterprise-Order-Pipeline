package com.workshop.statepattern.state;

import com.workshop.statepattern.context.OrderContext;

/**
 * PendingState — ConcreteState #1
 *
 * Represents an order that has been placed but not yet confirmed.
 * Valid transitions: confirm() → ConfirmedState | cancel() → CancelledState
 * Invalid actions:  ship(), deliver() (logged as warnings).
 */
public class PendingState implements OrderState {

    // Singleton: there is no instance-specific data in this state.
    private static final PendingState INSTANCE = new PendingState();

    private PendingState() {}

    public static PendingState getInstance() {
        return INSTANCE;
    }

    // -------------------------------------------------------------------------
    // Valid transitions
    // -------------------------------------------------------------------------

    /**
     * Moves the order to ConfirmedState after payment / validation succeeds.
     */
    @Override
    public void confirm(OrderContext context) {
        System.out.println("[PendingState]   ✔ Payment verified — order confirmed.");
        context.setState(ConfirmedState.getInstance());
    }

    /**
     * Cancels the order before it is processed.
     */
    @Override
    public void cancel(OrderContext context) {
        System.out.println("[PendingState]   ✖ Order cancelled while pending.");
        context.setState(CancelledState.getInstance());
    }

    // -------------------------------------------------------------------------
    // Invalid transitions
    // -------------------------------------------------------------------------

    @Override
    public void ship(OrderContext context) {
        System.out.println("[PendingState]   ⚠ Cannot ship: order has not been confirmed yet.");
    }

    @Override
    public void deliver(OrderContext context) {
        System.out.println("[PendingState]   ⚠ Cannot deliver: order has not been shipped yet.");
    }

    @Override
    public String getStateName() {
        return "PENDING";
    }
}
