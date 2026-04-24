package com.workshop.statepattern.state;

import com.workshop.statepattern.context.OrderContext;

/**
 * OrderState — The State interface.
 *
 * Defines the contract that every concrete state must fulfill.
 * Each method represents an action that can be triggered on an order.
 *
 * Why State Pattern?
 * ------------------
 * An order naturally moves through a well-defined lifecycle:
 *   PENDING → CONFIRMED → SHIPPED → DELIVERED  (or CANCELLED at any step)
 *
 * Without this pattern we would need complex if/switch blocks scattered across
 * the codebase to decide which actions are valid at each stage. Instead, we
 * delegate behaviour to the active state object — zero conditionals, fully
 * polymorphic, and trivially extensible (OCP).
 *
 * OCP compliance: adding a new state (e.g. RETURNED) means creating one new
 * class that implements this interface. No existing class is touched.
 */
public interface OrderState {

    /**
     * Confirms an order that is currently pending payment / review.
     *
     * @param context the order context whose state may be changed
     */
    void confirm(OrderContext context);

    /**
     * Marks the order as shipped (fulfilment has dispatched it).
     *
     * @param context the order context whose state may be changed
     */
    void ship(OrderContext context);

    /**
     * Marks the order as delivered to the customer.
     *
     * @param context the order context whose state may be changed
     */
    void deliver(OrderContext context);

    /**
     * Cancels the order if the current state allows it.
     *
     * @param context the order context whose state may be changed
     */
    void cancel(OrderContext context);

    /**
     * Returns a human-readable label for this state.
     *
     * @return state name
     */
    String getStateName();
}
