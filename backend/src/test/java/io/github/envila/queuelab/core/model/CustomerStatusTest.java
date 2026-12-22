package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class CustomerStatusTest {

    @Test
    void shouldDefineAllCustomerStatuses() {
        CustomerStatus[] expected = {
            CustomerStatus.ARRIVING,
            CustomerStatus.WAITING,
            CustomerStatus.IN_SERVICE,
            CustomerStatus.COMPLETED
        };

        assertArrayEquals(expected, CustomerStatus.values());
    }
}