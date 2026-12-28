package io.github.envila.queuelab.core.queue;

import io.github.envila.queuelab.core.model.Customer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerQueueTest {

    // QUE-001
    @Test
    void shouldStartEmpty() {

        CustomerQueue queue = new CustomerQueue();

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertNull(queue.peek());
    }

    // QUE-002
    @Test
    void shouldEnqueueCustomer() {

        CustomerQueue queue = new CustomerQueue();
        Customer customer = new Customer(1L, 0L);

        customer.joinQueue();
        queue.enqueue(customer);

        assertFalse(queue.isEmpty());
        assertEquals(1, queue.size());
        assertSame(customer, queue.peek());
    }

    // QUE-003
    @Test
    void shouldRespectFifoOrder() {

        CustomerQueue queue = new CustomerQueue();

        Customer first = new Customer(1L, 0L);
        Customer second = new Customer(2L, 1000L);
        Customer third = new Customer(3L, 2000L);

        first.joinQueue();
        second.joinQueue();
        third.joinQueue();

        queue.enqueue(first);
        queue.enqueue(second);
        queue.enqueue(third);

        assertSame(first, queue.dequeue());
        assertSame(second, queue.dequeue());
        assertSame(third, queue.dequeue());

        assertTrue(queue.isEmpty());
    }

    // QUE-004
    @Test
    void shouldPeekWithoutRemovingCustomer() {

        CustomerQueue queue = new CustomerQueue();
        Customer customer = new Customer(1L, 0L);

        customer.joinQueue();
        queue.enqueue(customer);

        assertSame(customer, queue.peek());
        assertSame(customer, queue.peek());
        assertEquals(1, queue.size());

        assertSame(customer, queue.dequeue());
        assertTrue(queue.isEmpty());
    }

    // QUE-005
    @Test
    void shouldUpdateQueueSizeCorrectly() {

        CustomerQueue queue = new CustomerQueue();

        Customer first = new Customer(1L, 0L);
        Customer second = new Customer(2L, 1000L);

        first.joinQueue();
        second.joinQueue();

        assertEquals(0, queue.size());

        queue.enqueue(first);
        assertEquals(1, queue.size());

        queue.enqueue(second);
        assertEquals(2, queue.size());

        queue.dequeue();
        assertEquals(1, queue.size());

        queue.dequeue();
        assertEquals(0, queue.size());

        assertTrue(queue.isEmpty());
    }

    // QUE-006
    @Test
    void shouldReturnNullWhenDequeuingEmptyQueue() {

        CustomerQueue queue = new CustomerQueue();

        assertNull(queue.dequeue());
        assertNull(queue.peek());
        assertEquals(0, queue.size());
        assertTrue(queue.isEmpty());
    }

    // QUE-007
    @Test
    void shouldRejectDuplicateCustomer() {

        CustomerQueue queue = new CustomerQueue();
        Customer customer = new Customer(1L, 0L);

        customer.joinQueue();
        queue.enqueue(customer);

        assertThrows(
            IllegalArgumentException.class,
            () -> queue.enqueue(customer)
        );

        assertEquals(1, queue.size());
        assertSame(customer, queue.peek());
    }

    // QUE-008
    @Test
    void shouldRejectNullCustomer() {

        CustomerQueue queue = new CustomerQueue();

        assertThrows(
            IllegalArgumentException.class,
            () -> queue.enqueue(null)
        );

        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }

    // QUE-009
    @Test
    void shouldRejectDifferentCustomersWithSameId() {

        CustomerQueue queue = new CustomerQueue();

        Customer original = new Customer(1L, 0L);
        Customer duplicate = new Customer(1L, 1000L);

        original.joinQueue();
        duplicate.joinQueue();

        queue.enqueue(original);

        assertNotSame(original, duplicate);

        assertThrows(
            IllegalArgumentException.class,
            () -> queue.enqueue(duplicate)
        );

        assertEquals(1, queue.size());
        assertSame(original, queue.peek());
    }

    // QUE-010
    @Test
    void shouldAllowQueueReuseAfterBecomingEmpty() {

        CustomerQueue queue = new CustomerQueue();

        Customer first = new Customer(1L, 0L);
        Customer second = new Customer(2L, 1000L);

        first.joinQueue();
        second.joinQueue();

        queue.enqueue(first);

        assertSame(first, queue.dequeue());
        assertTrue(queue.isEmpty());

        queue.enqueue(second);

        assertFalse(queue.isEmpty());
        assertEquals(1, queue.size());
        assertSame(second, queue.dequeue());

        assertTrue(queue.isEmpty());
    }
}
