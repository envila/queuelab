package io.github.envila.queuelab.core.model;

public class Employee {

    private final int id;
    private EmployeeStatus status;
    private Customer currentCustomer;
    private Long busySince;
    private long totalBusyTime;
    private int customersServed;

    public Employee(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "Employee ID must be positive."
            );
        }

        this.id = id;
        this.status = EmployeeStatus.AVAILABLE;
        this.currentCustomer = null;
        this.busySince = null;
        this.totalBusyTime = 0;
        this.customersServed = 0;
    }

    public int getId() {
        return id;
    }

    public EmployeeStatus getStatus() {
        return status;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public Long getBusySince() {
        return busySince;
    }

    public int getCustomersServed() {
        return customersServed;
    }

    public boolean isAvailable() {
        return status == EmployeeStatus.AVAILABLE;
    }

    public void assignCustomer(Customer customer, long time) {

        if (!isAvailable()) {
            throw new IllegalStateException(
                "Employee is already serving a customer."
            );
        }

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null."
            );
        }

        customer.startService(time);

        currentCustomer = customer;
        busySince = time;
        status = EmployeeStatus.BUSY;
    }

    public Customer finishService(long time) {

        if (isAvailable()) {
            throw new IllegalStateException(
                "Employee is not serving a customer."
            );
        }

        if (time < busySince) {
            throw new IllegalArgumentException(
                "Service cannot end before it starts."
            );
        }

        Customer completedCustomer = currentCustomer;

        completedCustomer.completeService(time);

        totalBusyTime += time - busySince;
        customersServed++;

        currentCustomer = null;
        busySince = null;
        status = EmployeeStatus.AVAILABLE;

        return completedCustomer;
    }

    public long getBusyTimeAt(long time) {

        if (time < 0) {
            throw new IllegalArgumentException(
                "Time cannot be negative."
            );
        }

        if (isAvailable()) {
            return totalBusyTime;
        }

        if (time < busySince) {
            throw new IllegalArgumentException(
                "Time cannot precede the current service."
            );
        }

        return totalBusyTime + (time - busySince);
    }
}
