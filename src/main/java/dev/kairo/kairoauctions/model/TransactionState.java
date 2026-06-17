package dev.kairo.kairoauctions.model;

public enum TransactionState {
    CREATED,
    FUNDS_RESERVED,
    ITEM_RESERVED,
    COMMITTED,
    DELIVERY_PENDING,
    COMPLETED,
    REFUND_PENDING,
    REFUNDED,
    FAILED,
    RECOVERY_REQUIRED
}
