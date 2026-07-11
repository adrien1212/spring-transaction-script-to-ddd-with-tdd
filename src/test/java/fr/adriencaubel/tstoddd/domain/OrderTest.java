package fr.adriencaubel.tstoddd.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class OrderTest {
    @Test
    public void should_reject_a_line_with_a_zero_quantity() {
        Order order = new Order(1L);

        Assertions.assertThrows(
                InvalidOrderQuantityException.class,
                () -> order.addLine(1L, 0)
        );
    }

    @Test
    public void should_reject_a_line_with_a_negative_quantity() {
        Order order = new Order(1L);

        Assertions.assertThrows(
                InvalidOrderQuantityException.class,
                () -> order.addLine(1L, -10)
        );
    }
}
