package dev.kairo.kairoauctions.model;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class TransactionStateMachine {
    private static final Map<TransactionState, Set<TransactionState>> ALLOWED = new EnumMap<>(TransactionState.class);

    static {
        ALLOWED.put(TransactionState.CREATED, EnumSet.of(TransactionState.FUNDS_RESERVED, TransactionState.ITEM_RESERVED, TransactionState.FAILED));
        ALLOWED.put(TransactionState.FUNDS_RESERVED, EnumSet.of(TransactionState.ITEM_RESERVED, TransactionState.REFUND_PENDING, TransactionState.FAILED));
        ALLOWED.put(TransactionState.ITEM_RESERVED, EnumSet.of(TransactionState.COMMITTED, TransactionState.REFUND_PENDING, TransactionState.FAILED));
        ALLOWED.put(TransactionState.COMMITTED, EnumSet.of(TransactionState.DELIVERY_PENDING, TransactionState.COMPLETED, TransactionState.RECOVERY_REQUIRED));
        ALLOWED.put(TransactionState.DELIVERY_PENDING, EnumSet.of(TransactionState.COMPLETED, TransactionState.RECOVERY_REQUIRED));
        ALLOWED.put(TransactionState.REFUND_PENDING, EnumSet.of(TransactionState.REFUNDED, TransactionState.RECOVERY_REQUIRED));
        ALLOWED.put(TransactionState.RECOVERY_REQUIRED, EnumSet.of(TransactionState.DELIVERY_PENDING, TransactionState.COMPLETED, TransactionState.REFUND_PENDING, TransactionState.REFUNDED, TransactionState.FAILED));
        ALLOWED.put(TransactionState.COMPLETED, EnumSet.noneOf(TransactionState.class));
        ALLOWED.put(TransactionState.REFUNDED, EnumSet.noneOf(TransactionState.class));
        ALLOWED.put(TransactionState.FAILED, EnumSet.noneOf(TransactionState.class));
    }

    public boolean canMove(TransactionState from, TransactionState to) {
        return from == to || ALLOWED.getOrDefault(from, Set.of()).contains(to);
    }
}
