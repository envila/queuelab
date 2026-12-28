package io.github.envila.queuelab.core.event;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class EventTypeTest {

    @Test
    void shouldDefineAllEventTypes() {

        EventType[] expected = {
            EventType.CUSTOMER_ARRIVAL,
            EventType.SERVICE_COMPLETION
        };

        assertArrayEquals(expected, EventType.values());
    }
}
