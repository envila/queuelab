
package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    // CUS-001
    @Test
    void shouldStartInArrivingState() {
        Customer customer = new Customer(1L, 1000L);

        assertEquals(1L, customer.getId());
        assertEquals(1000L, customer.getArrivalTime());
        assertEquals(CustomerStatus.ARRIVING, customer.getStatus());
        assertNull(customer.getServiceStartTime());
        assertNull(customer.getServiceEndTime());
    }

    // CUS-002
    @Test
    void shouldAllowCustomerToJoinQueue() {
        Customer customer = new Customer(1L, 0L);

        customer.joinQueue();

        assertEquals(CustomerStatus.WAITING, customer.getStatus());
    }

    // CUS-003
    @Test
    void shouldAllowDirectService() {
        Customer customer = new Customer(1L, 1000L);

        customer.startService(1000L);

        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
        assertEquals(1000L, customer.getServiceStartTime());
        assertEquals(0L, customer.getWaitingTime());
    }

    // CUS-004
    @Test
    void shouldAllowWaitingCustomerToStartService() {
        Customer customer = new Customer(1L, 1000L);
        customer.joinQueue();

        customer.startService(3000L);

        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
        assertEquals(3000L, customer.getServiceStartTime());
    }

    // CUS-005
    @Test
    void shouldAllowCustomerToCompleteService() {
        Customer customer = new Customer(1L, 0L);
        customer.startService(1000L);

        customer.completeService(5000L);

        assertEquals(CustomerStatus.COMPLETED, customer.getStatus());
        assertEquals(5000L, customer.getServiceEndTime());
    }

    // CUS-006
    @Test
    void shouldRejectInvalidStateTransitions() {
        Customer customer = new Customer(1L, 0L);

        assertThrows(IllegalStateException.class,
                () -> customer.completeService(1000L));

        assertEquals(CustomerStatus.ARRIVING, customer.getStatus());

        customer.joinQueue();

        assertThrows(IllegalStateException.class,
                customer::joinQueue);

        assertThrows(IllegalStateException.class,
                () -> customer.completeService(1000L));

        assertEquals(CustomerStatus.WAITING, customer.getStatus());

        customer.startService(1000L);

        assertThrows(IllegalStateException.class,
                customer::joinQueue);

        assertThrows(IllegalStateException.class,
                () -> customer.startService(2000L));

        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
        assertEquals(1000L, customer.getServiceStartTime());

        customer.completeService(3000L);

        assertThrows(IllegalStateException.class,
                customer::joinQueue);

        assertThrows(IllegalStateException.class,
                () -> customer.startService(4000L));

        assertThrows(IllegalStateException.class,
                () -> customer.completeService(4000L));

        assertEquals(CustomerStatus.COMPLETED, customer.getStatus());
        assertEquals(3000L, customer.getServiceEndTime());
    }

    // CUS-007
    @Test
    void shouldCalculateWaitingTimeCorrectly() {
        Customer customer = new Customer(1L, 1000L);
        customer.joinQueue();

        customer.startService(4000L);

        assertEquals(3000L, customer.getWaitingTime());
    }

    // CUS-008
    @Test
    void shouldCalculateServiceTimeCorrectly() {
        Customer customer = new Customer(1L, 1000L);
        customer.startService(4000L);

        customer.completeService(9000L);

        assertEquals(5000L, customer.getServiceTime());
    }

    // CUS-009
    @Test
    void shouldCalculateTotalTimeCorrectly() {
        Customer customer = new Customer(1L, 1000L);
        customer.joinQueue();
        customer.startService(4000L);

        customer.completeService(9000L);

        assertEquals(8000L, customer.getTotalTime());
    }

    // CUS-010
    @Test
    void shouldRejectInvalidTimestamps() {
        Customer customer = new Customer(1L, 1000L);

        assertThrows(IllegalArgumentException.class,
                () -> customer.startService(500L));

        assertEquals(CustomerStatus.ARRIVING, customer.getStatus());
        assertNull(customer.getServiceStartTime());

        customer.startService(2000L);

        assertThrows(IllegalArgumentException.class,
                () -> customer.completeService(1500L));

        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
        assertNull(customer.getServiceEndTime());
    }

    // Additional constructor validation
    @Test
    void shouldRejectInvalidCustomerId() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(0L, 0L));

        assertThrows(IllegalArgumentException.class,
                () -> new Customer(-1L, 0L));
    }

    @Test
    void shouldRejectNegativeArrivalTime() {
        assertThrows(IllegalArgumentException.class,
                () -> new Customer(1L, -1000L));
    }

    // Additional metric availability validation
    @Test
    void shouldReturnNullForUnknownTimes() {
        Customer customer = new Customer(1L, 1000L);

        assertNull(customer.getWaitingTime());
        assertNull(customer.getServiceTime());
        assertNull(customer.getTotalTime());

        customer.joinQueue();

        assertNull(customer.getWaitingTime());
        assertNull(customer.getServiceTime());
        assertNull(customer.getTotalTime());

        customer.startService(3000L);

        assertEquals(2000L, customer.getWaitingTime());
        assertNull(customer.getServiceTime());
        assertNull(customer.getTotalTime());

        customer.completeService(6000L);

        assertEquals(2000L, customer.getWaitingTime());
        assertEquals(3000L, customer.getServiceTime());
        assertEquals(5000L, customer.getTotalTime());
    }
}
