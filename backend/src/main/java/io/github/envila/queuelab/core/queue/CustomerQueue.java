package io.github.envila.queuelab.core.queue;

import io.github.envila.queuelab.core.model.Customer;

import java.util.ArrayDeque;
import java.util.Queue;

public class CustomerQueue {

    private final Queue<Customer> customers;

    public CustomerQueue() {
        this.customers = new ArrayDeque<>();
    }

    public void enqueue(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null."
            );
        }

        boolean alreadyQueued = customers.stream()
            .anyMatch(existing ->
                existing.getId() == customer.getId()
            );

        if (alreadyQueued) {
            throw new IllegalArgumentException(
                "Customer is already in the queue."
            );
        }

        customers.offer(customer);
    }

    public Customer dequeue() {
        return customers.poll();
    }

    public Customer peek() {
        return customers.peek();
    }

    public int size() {
        return customers.size();
    }

    public boolean isEmpty() {
        return customers.isEmpty();
    }
}
