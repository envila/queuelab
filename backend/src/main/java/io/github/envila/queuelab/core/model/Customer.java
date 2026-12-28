
package io.github.envila.queuelab.core.model;

public class Customer {

    private final long id;
    private final long arrivalTime;

    private Long serviceStartTime;
    private Long serviceEndTime;
    private CustomerStatus status;

    public Customer(long id, long arrivalTime) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "Customer ID must be positive."
            );
        }

        if (arrivalTime < 0) {
            throw new IllegalArgumentException(
                "Arrival time cannot be negative."
            );
        }

        this.id = id;
        this.arrivalTime = arrivalTime;
        this.serviceStartTime = null;
        this.serviceEndTime = null;
        this.status = CustomerStatus.ARRIVING;
    }

    public long getId() {
        return id;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public Long getServiceStartTime() {
        return serviceStartTime;
    }

    public Long getServiceEndTime() {
        return serviceEndTime;
    }

    public CustomerStatus getStatus() {
        return status;
    }

    public void joinQueue() {

        if (status != CustomerStatus.ARRIVING) {
            throw new IllegalStateException(
                "Only arriving customers can join the queue."
            );
        }

        status = CustomerStatus.WAITING;
    }

    public void startService(long time) {

        if (status != CustomerStatus.ARRIVING
                && status != CustomerStatus.WAITING) {
            throw new IllegalStateException(
                "Customer cannot start service in the current state."
            );
        }

        if (time < arrivalTime) {
            throw new IllegalArgumentException(
                "Service cannot start before arrival."
            );
        }

        serviceStartTime = time;
        status = CustomerStatus.IN_SERVICE;
    }

    public void completeService(long time) {

        if (status != CustomerStatus.IN_SERVICE) {
            throw new IllegalStateException(
                "Only customers in service can complete service."
            );
        }

        if (time < serviceStartTime) {
            throw new IllegalArgumentException(
                "Service cannot end before it starts."
            );
        }

        serviceEndTime = time;
        status = CustomerStatus.COMPLETED;
    }

    public Long getWaitingTime() {

        if (serviceStartTime == null) {
            return null;
        }

        return serviceStartTime - arrivalTime;
    }

    public Long getServiceTime() {

        if (serviceStartTime == null || serviceEndTime == null) {
            return null;
        }

        return serviceEndTime - serviceStartTime;
    }

    public Long getTotalTime() {

        if (serviceEndTime == null) {
            return null;
        }

        return serviceEndTime - arrivalTime;
    }
}
