package com.workshop.statepattern.state;

import com.workshop.statepattern.context.OrderContext;

/**
 * ConfirmedState — ConcreteState #2
 *
 * Represents an order whose payment has been verified and is being prepared.
 * Valid transitions: ship() → ShippedState | cancel() → CancelledState
 * Invalid actions:  confirm() (already done), deliver() (not shipped yet).
 */
public class ConfirmedState implements OrderState {

    private static final ConfirmedState INSTANCE = new ConfirmedState();

    private ConfirmedState() {}

    public static ConfirmedState getInstance() {
        return INSTANCE;
    }

    // -------------------------------------------------------------------------
    // Valid transitions
    // -------------------------------------------------------------------------

    /**
     * Moves the order to ShippedState once the warehouse dispatches it.
     */
    @Override
    public void ship(OrderContext context) {
        System.out.println("[ConfirmedState] ✔ Package handed to courier — order shipped.");
        context.setState(ShippedState.getInstance());
    }

    /**
     * Cancels the order before shipping begins (e.g. customer changes mind).
     */
    @Override
    public void cancel(OrderContext context) {
        System.out.println("[ConfirmedState] ✖ Order cancelled before shipment. Refund initiated.");
        context.setState(CancelledState.getInstance());
    }

    // -------------------------------------------------------------------------
    // Invalid transitions
    // -------------------------------------------------------------------------

    @Override
    public void confirm(OrderContext context) {
        System.out.println("[ConfirmedState] ⚠ Order is already confirmed.");
    }

    @Override
    public void deliver(OrderContext context) {
        System.out.println("[ConfirmedState] ⚠ Cannot deliver: order has not been shipped yet.");
    }

    @Override
    public String getStateName() {
        return "CONFIRMED";
    }
}
