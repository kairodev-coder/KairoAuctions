package dev.kairo.kairoauctions.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TransactionStateMachineTest {
    private final TransactionStateMachine machine = new TransactionStateMachine();

    @Test
    void allowsForwardTransactionMovement() {
        assertThat(machine.canMove(TransactionState.CREATED, TransactionState.FUNDS_RESERVED)).isTrue();
        assertThat(machine.canMove(TransactionState.COMMITTED, TransactionState.COMPLETED)).isTrue();
    }

    @Test
    void terminalStatesDoNotMoveBackwards() {
        assertThat(machine.canMove(TransactionState.COMPLETED, TransactionState.REFUND_PENDING)).isFalse();
        assertThat(machine.canMove(TransactionState.FAILED, TransactionState.CREATED)).isFalse();
    }
}
