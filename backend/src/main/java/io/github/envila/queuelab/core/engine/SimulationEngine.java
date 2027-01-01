package io.github.envila.queuelab.core.engine;

import io.github.envila.queuelab.core.event.EventType;
import io.github.envila.queuelab.core.event.SimulationEvent;
import io.github.envila.queuelab.core.metrics.SimulationMetrics;
import io.github.envila.queuelab.core.model.Customer;
import io.github.envila.queuelab.core.model.Employee;
import io.github.envila.queuelab.core.model.SimulationConfig;
import io.github.envila.queuelab.core.model.SimulationResult;
import io.github.envila.queuelab.core.model.SimulationMode;
import io.github.envila.queuelab.core.random.ArrivalTimeGenerator;
import io.github.envila.queuelab.core.random.ServiceTimeGenerator;
import io.github.envila.queuelab.core.queue.CustomerQueue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.SplittableRandom;

/**
 * Coordinates a discrete-event simulation
 * of customer arrivals, waiting queues and employee services.
 *
 * Each simulation starts with an independent state.
 * Engine instances must not be shared between concurrent runs.
 */
public class SimulationEngine {

    private SimulationConfig configuration;
    private long currentTime;

    private PriorityQueue<SimulationEvent> eventQueue;
    private CustomerQueue customerQueue;

    private List<Employee> employees;
    private Map<Long, Customer> customers;

    private SimulationMetrics metrics;

    private ArrivalTimeGenerator arrivalTimeGenerator;
    private ServiceTimeGenerator serviceTimeGenerator;
    private Map<Long, Long> plannedServiceTimes;

    private long nextCustomerId;
    private long nextEventSequence;

    /**
     * Initializes a fresh simulation state.
     *
     * @param configuration simulation input parameters
     */
    private void initialize(SimulationConfig configuration) {
        if (configuration == null) {
            throw new IllegalArgumentException(
                "Simulation configuration cannot be null."
            );
        }

        this.configuration = configuration;
        this.currentTime = 0L;

        this.eventQueue = new PriorityQueue<>(
            SimulationEvent.PROCESSING_ORDER
        );

        this.customerQueue = new CustomerQueue();

        this.employees = new ArrayList<>(
            configuration.employeeCount()
        );

        this.customers = new HashMap<>();

        this.metrics = new SimulationMetrics();

        this.arrivalTimeGenerator = null;
        this.serviceTimeGenerator = null;
        this.plannedServiceTimes = new HashMap<>();

        if (configuration.simulationMode()
                == SimulationMode.VARIABLE) {

            SplittableRandom seedGenerator =
                new SplittableRandom(configuration.seed());

            this.arrivalTimeGenerator =
                new ArrivalTimeGenerator(
                    configuration.arrivalRate(),
                    seedGenerator.nextLong()
                );

            this.serviceTimeGenerator =
                new ServiceTimeGenerator(
                    configuration.serviceTimeMs(),
                    configuration.serviceVariationPercent(),
                    seedGenerator.nextLong()
                );
        }

        this.nextCustomerId = 1L;
        this.nextEventSequence = 0L;

        for (int id = 1;
                id <= configuration.employeeCount();
                id++) {

            employees.add(new Employee(id));
        }
    }

    /**
     * Adds an event to the future event calendar.
     */
    private void scheduleEvent(SimulationEvent event) {
        if (event == null) {
            throw new IllegalArgumentException(
                "Simulation event cannot be null."
            );
        }

        if (event.timestamp() < currentTime) {
            throw new IllegalStateException(
                "Cannot schedule an event in the past."
            );
        }

        eventQueue.offer(event);
    }

    /**
     * Checks whether the next event is within
     * the simulation horizon.
     */
    private boolean hasEventsWithinHorizon() {
        return !eventQueue.isEmpty()
            && eventQueue.peek().timestamp()
                <= configuration.simulationDurationMs();
    }

    /**
     * Advances the virtual clock to the next event.
     */
    private void advanceClock() {
        SimulationEvent nextEvent = eventQueue.peek();

        if (nextEvent == null) {
            throw new IllegalStateException(
                "Cannot advance an empty event calendar."
            );
        }

        if (nextEvent.timestamp() < currentTime) {
            throw new IllegalStateException(
                "Simulation clock cannot move backwards."
            );
        }

        if (nextEvent.timestamp()
                > configuration.simulationDurationMs()) {
            throw new IllegalStateException(
                "Cannot advance beyond the simulation horizon."
            );
        }

        currentTime = nextEvent.timestamp();
    }

    /**
     * Checks whether the next event matches the current
     * timestamp and the requested event type.
     */
    private boolean hasEventAtCurrentTime(EventType type) {
        SimulationEvent nextEvent = eventQueue.peek();

        return nextEvent != null
            && nextEvent.timestamp() == currentTime
            && nextEvent.type() == type;
    }

    /**
     * Schedules the next customer arrival.
     * Deterministic timestamps are calculated from the origin
     * to avoid cumulative rounding errors.
     * Variable arrivals use generated interarrival intervals.
     */
    private void scheduleNextArrival() {
        long arrivalTime;

        if (nextCustomerId == 1L) {
            arrivalTime = 0L;

        } else if (configuration.simulationMode()
                == SimulationMode.VARIABLE) {

            arrivalTime =
                currentTime + arrivalTimeGenerator.nextIntervalMs();

        } else {
            long arrivalIndex = nextCustomerId - 1L;

            arrivalTime = Math.round(
                arrivalIndex * 3_600_000.0
                    / configuration.arrivalRate()
            );
        }

        if (arrivalTime >= configuration.simulationDurationMs()) {
            return;
        }

        SimulationEvent event = new SimulationEvent(
            arrivalTime,
            EventType.CUSTOMER_ARRIVAL,
            nextCustomerId,
            null,
            nextEventSequence
        );

        scheduleEvent(event);

        nextCustomerId++;
        nextEventSequence++;
    }

    /**
     * Registers an arriving customer and schedules
     * the following arrival.
     */
    private void handleArrival(SimulationEvent event) {
        if (event.type() != EventType.CUSTOMER_ARRIVAL
                || event.timestamp() != currentTime
                || currentTime >= configuration.simulationDurationMs()) {

            throw new IllegalStateException(
                "Invalid customer arrival event."
            );
        }

        Customer customer = new Customer(
            event.customerId(),
            currentTime
        );

        if (customers.putIfAbsent(
                customer.getId(), customer) != null) {

            throw new IllegalStateException(
                "Customer ID is already registered."
            );
        }

        if (configuration.simulationMode()
                == SimulationMode.VARIABLE) {

            plannedServiceTimes.put(
                customer.getId(),
                serviceTimeGenerator.nextServiceTimeMs()
            );
        }

        metrics.recordArrival();

        assignOrQueue(customer);

        scheduleNextArrival();
    }

    /**
     * Finds the available employee with the lowest ID.
     */
    private Employee findAvailableEmployee() {
        for (Employee employee : employees) {
            if (employee.isAvailable()) {
                return employee;
            }
        }

        return null;
    }

    /**
     * Assigns an arriving customer to an available employee
     * or adds the customer to the FIFO waiting queue.
     */
    private void assignOrQueue(Customer customer) {
        Employee employee = findAvailableEmployee();

        if (employee != null && customerQueue.isEmpty()) {
            startService(customer, employee);
        } else {
            customer.joinQueue();
            customerQueue.enqueue(customer);

            metrics.recordQueueLength(customerQueue.size());
        }
    }

    /**
     * Starts a customer service and schedules its completion.
     */
    private void startService(
            Customer customer,
            Employee employee) {

        if (currentTime >= configuration.simulationDurationMs()) {
            throw new IllegalStateException(
                "Cannot start service at or beyond the simulation horizon."
            );
        }

        employee.assignCustomer(customer, currentTime);

        metrics.recordServiceStart(customer.getWaitingTime());

        long serviceTime = configuration.serviceTimeMs();

        if (configuration.simulationMode()
                == SimulationMode.VARIABLE) {

            Long plannedTime =
                plannedServiceTimes.remove(customer.getId());

            if (plannedTime == null) {
                throw new IllegalStateException(
                    "Customer has no planned service duration."
                );
            }

            serviceTime = plannedTime;
        }

        long completionTime = currentTime + serviceTime;

        SimulationEvent completionEvent = new SimulationEvent(
            completionTime,
            EventType.SERVICE_COMPLETION,
            customer.getId(),
            employee.getId(),
            nextEventSequence
        );

        scheduleEvent(completionEvent);

        nextEventSequence++;
    }

    /**
     * Assigns waiting customers to available employees
     * in FIFO order.
     */
    private void dispatchWaitingCustomers() {
        if (currentTime >= configuration.simulationDurationMs()) {
            return;
        }

        while (!customerQueue.isEmpty()) {
            Employee employee = findAvailableEmployee();

            if (employee == null) {
                return;
            }

            Customer customer = customerQueue.dequeue();

            startService(customer, employee);
        }
    }

    /**
     * Completes an employee service and updates
     * the simulation metrics.
     */
    private void handleServiceCompletion(
            SimulationEvent event) {

        if (event.type() != EventType.SERVICE_COMPLETION
                || event.timestamp() != currentTime
                || currentTime > configuration.simulationDurationMs()) {

            throw new IllegalStateException(
                "Invalid service completion event."
            );
        }

        Integer employeeId = event.employeeId();

        if (employeeId == null
                || employeeId < 1
                || employeeId > employees.size()) {

            throw new IllegalStateException(
                "Completion event references an invalid employee."
            );
        }

        Employee employee = employees.get(employeeId - 1);

        Customer customer = customers.get(event.customerId());

        if (customer == null
                || employee.isAvailable()
                || employee.getCurrentCustomer() != customer) {

            throw new IllegalStateException(
                "Completion event does not match an active service."
            );
        }

        employee.finishService(currentTime);

        metrics.recordServiceCompletion();
    }

    /**
     * Delegates event processing to the corresponding handler.
     */
    private void processEvent(SimulationEvent event) {
        if (event == null || event.timestamp() != currentTime) {
            throw new IllegalStateException(
                "Event does not match the current simulation time."
            );
        }

        switch (event.type()) {
            case CUSTOMER_ARRIVAL -> handleArrival(event);
            case SERVICE_COMPLETION -> handleServiceCompletion(event);
        }
    }

    /**
     * Processes all events at the current virtual timestamp.
     *
     * Service completions are processed before waiting customers
     * are dispatched and new arrivals are handled.
     */
    private void processCurrentTimestamp() {

        while (hasEventAtCurrentTime(
                EventType.SERVICE_COMPLETION)) {

            processEvent(eventQueue.poll());
        }

        if (currentTime >= configuration.simulationDurationMs()) {
            return;
        }

        dispatchWaitingCustomers();

        while (hasEventAtCurrentTime(
                EventType.CUSTOMER_ARRIVAL)) {

            processEvent(eventQueue.poll());
        }
    }

    /**
     * Executes a complete simulation.
     *
     * @param configuration simulation input parameters
     * @return immutable simulation result
     */
    public SimulationResult run(SimulationConfig configuration) {
        initialize(configuration);

        scheduleNextArrival();

        while (hasEventsWithinHorizon()) {
            advanceClock();

            processCurrentTimestamp();

            if (currentTime == configuration.simulationDurationMs()) {
                break;
            }
        }

        currentTime = configuration.simulationDurationMs();

        return buildResult();
    }

    /**
     * Calculates the final performance indicators and
     * creates an immutable simulation result.
     */
    private SimulationResult buildResult() {
        long totalBusyTime = 0L;

        for (Employee employee : employees) {
            totalBusyTime += employee.getBusyTimeAt(currentTime);
        }

        long totalAvailableTime =
            configuration.employeeCount()
                * configuration.simulationDurationMs();

        double utilization = metrics.calculateUtilization(
            totalBusyTime,
            totalAvailableTime
        );

        double throughput = metrics.calculateThroughput(
            configuration.simulationDurationMs()
        );

        return new SimulationResult(
            configuration,
            metrics.getTotalCustomers(),
            metrics.getCustomersServed(),
            metrics.getAverageWaitingTime(),
            metrics.getMaximumWaitingTime(),
            utilization,
            metrics.getMaximumQueueLength(),
            metrics.getPendingCustomers(),
            throughput
        );
    }
}
