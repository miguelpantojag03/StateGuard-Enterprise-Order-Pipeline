package com.workshop.statepattern.model;

/**
 * OrderItem — a value object representing a single product line in an order.
 *
 * Encapsulates product name and quantity. Immutable by design (Clean Code: use
 * value objects for data that should not change after construction).
 */
public final class OrderItem {

    private final String productName;
    private final int    quantity;
    private final double unitPrice;

    public OrderItem(String productName, int quantity, double unitPrice) {
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price must not be negative.");
        }
        this.productName = productName;
        this.quantity    = quantity;
        this.unitPrice   = unitPrice;
    }

    public String getProductName() { return productName; }
    public int    getQuantity()    { return quantity;    }
    public double getUnitPrice()   { return unitPrice;   }

    /** Convenience method to compute the subtotal for this line. */
    public double getSubtotal() {
        return quantity * unitPrice;
    }

    @Override
    public String toString() {
        return String.format("  - %-25s x%d  @ $%.2f  = $%.2f",
                productName, quantity, unitPrice, getSubtotal());
    }
}
