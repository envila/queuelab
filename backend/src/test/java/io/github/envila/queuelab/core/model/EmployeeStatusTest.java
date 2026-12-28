package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class EmployeeStatusTest {

    @Test
    void shouldDefineAllEmployeeStatuses() {

        EmployeeStatus[] expected = {
            EmployeeStatus.AVAILABLE,
            EmployeeStatus.BUSY
        };

        assertArrayEquals(expected, EmployeeStatus.values());
    }
}
