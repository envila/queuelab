package io.github.envila.queuelab.core.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {

    // EMP-001
    @Test
    void shouldStartAvailable() {

        Employee employee = new Employee(1);

        assertEquals(1, employee.getId());
        assertEquals(EmployeeStatus.AVAILABLE, employee.getStatus());
        assertTrue(employee.isAvailable());
        assertNull(employee.getCurrentCustomer());
        assertNull(employee.getBusySince());
        assertEquals(0, employee.getCustomersServed());
        assertEquals(0L, employee.getBusyTimeAt(0));
    }

    // EMP-002
    @Test
    void shouldBecomeBusyWhenAssignedCustomer() {

        Employee employee = new Employee(1);
        Customer customer = new Customer(1, 1000);

        employee.assignCustomer(customer, 2000);

        assertEquals(EmployeeStatus.BUSY, employee.getStatus());
        assertFalse(employee.isAvailable());
        assertSame(customer, employee.getCurrentCustomer());
        assertEquals(2000L, employee.getBusySince());
        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
        assertEquals(2000L, customer.getServiceStartTime());
    }

    // EMP-003
    @Test
    void shouldRejectAssignmentWhenBusy() {

        Employee employee = new Employee(1);
        Customer first = new Customer(1, 0);
        Customer second = new Customer(2, 1000);

        employee.assignCustomer(first, 0);

        assertThrows(
            IllegalStateException.class,
            () -> employee.assignCustomer(second, 1000)
        );

        assertSame(first, employee.getCurrentCustomer());
        assertEquals(EmployeeStatus.BUSY, employee.getStatus());
        assertEquals(CustomerStatus.ARRIVING, second.getStatus());
    }

    // EMP-004
    @Test
    void shouldRejectFinishingWithoutCustomer() {

        Employee employee = new Employee(1);

        assertThrows(
            IllegalStateException.class,
            () -> employee.finishService(1000)
        );

        assertTrue(employee.isAvailable());
        assertEquals(0, employee.getCustomersServed());
    }

    // EMP-005
    @Test
    void shouldAccumulateBusyTime() {

        Employee employee = new Employee(1);

        Customer first = new Customer(1, 0);
        employee.assignCustomer(first, 0);
        employee.finishService(3000);

        Customer second = new Customer(2, 5000);
        employee.assignCustomer(second, 5000);
        employee.finishService(9000);

        assertEquals(7000L, employee.getBusyTimeAt(10000));
    }

    // EMP-006
    @Test
    void shouldBecomeAvailableAfterFinishingService() {

        Employee employee = new Employee(1);
        Customer customer = new Customer(1, 0);

        employee.assignCustomer(customer, 1000);

        Customer completed = employee.finishService(4000);

        assertSame(customer, completed);
        assertEquals(EmployeeStatus.AVAILABLE, employee.getStatus());
        assertTrue(employee.isAvailable());
        assertNull(employee.getCurrentCustomer());
        assertNull(employee.getBusySince());
        assertEquals(CustomerStatus.COMPLETED, customer.getStatus());
        assertEquals(4000L, customer.getServiceEndTime());
    }

    // EMP-007
    @Test
    void shouldCountCompletedCustomers() {

        Employee employee = new Employee(1);

        Customer first = new Customer(1, 0);
        employee.assignCustomer(first, 0);

        assertEquals(0, employee.getCustomersServed());

        employee.finishService(3000);

        assertEquals(1, employee.getCustomersServed());

        Customer second = new Customer(2, 4000);
        employee.assignCustomer(second, 4000);
        employee.finishService(7000);

        assertEquals(2, employee.getCustomersServed());
    }

    // EMP-008
    @Test
    void shouldIncludeOngoingServiceInBusyTime() {

        Employee employee = new Employee(1);

        Customer first = new Customer(1, 0);
        employee.assignCustomer(first, 0);
        employee.finishService(3000);

        Customer second = new Customer(2, 5000);
        employee.assignCustomer(second, 5000);

        assertEquals(6000L, employee.getBusyTimeAt(8000));
        assertEquals(1, employee.getCustomersServed());
        assertEquals(EmployeeStatus.BUSY, employee.getStatus());
        assertEquals(CustomerStatus.IN_SERVICE, second.getStatus());
    }

    // EMP-009
    @Test
    void shouldRejectInvalidEmployeeId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Employee(0)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> new Employee(-1)
        );
    }

    // EMP-010
    @Test
    void shouldRejectNullCustomer() {

        Employee employee = new Employee(1);

        assertThrows(
            IllegalArgumentException.class,
            () -> employee.assignCustomer(null, 0)
        );

        assertTrue(employee.isAvailable());
        assertNull(employee.getCurrentCustomer());
    }

    // EMP-011
    @Test
    void shouldRejectServiceBeforeCustomerArrival() {

        Employee employee = new Employee(1);
        Customer customer = new Customer(1, 2000);

        assertThrows(
            IllegalArgumentException.class,
            () -> employee.assignCustomer(customer, 1000)
        );

        assertTrue(employee.isAvailable());
        assertNull(employee.getCurrentCustomer());
        assertNull(employee.getBusySince());
        assertEquals(CustomerStatus.ARRIVING, customer.getStatus());
    }

    // EMP-012
    @Test
    void shouldRejectServiceCompletionBeforeStart() {

        Employee employee = new Employee(1);
        Customer customer = new Customer(1, 0);

        employee.assignCustomer(customer, 2000);

        assertThrows(
            IllegalArgumentException.class,
            () -> employee.finishService(1000)
        );

        assertEquals(EmployeeStatus.BUSY, employee.getStatus());
        assertSame(customer, employee.getCurrentCustomer());
        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
        assertEquals(0, employee.getCustomersServed());
    }

    // EMP-013
    @Test
    void shouldRejectCustomerAlreadyBeingServed() {

        Employee first = new Employee(1);
        Employee second = new Employee(2);
        Customer customer = new Customer(1, 0);

        first.assignCustomer(customer, 1000);

        assertThrows(
            IllegalStateException.class,
            () -> second.assignCustomer(customer, 2000)
        );

        assertTrue(second.isAvailable());
        assertNull(second.getCurrentCustomer());
        assertSame(customer, first.getCurrentCustomer());
        assertEquals(CustomerStatus.IN_SERVICE, customer.getStatus());
    }

    // EMP-014
    @Test
    void shouldRejectInvalidBusyTimeQueries() {

        Employee employee = new Employee(1);

        assertThrows(
            IllegalArgumentException.class,
            () -> employee.getBusyTimeAt(-1)
        );

        Customer customer = new Customer(1, 0);
        employee.assignCustomer(customer, 2000);

        assertThrows(
            IllegalArgumentException.class,
            () -> employee.getBusyTimeAt(1000)
        );

        assertEquals(0L, employee.getBusyTimeAt(2000));
    }
}
