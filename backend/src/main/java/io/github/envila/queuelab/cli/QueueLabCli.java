package io.github.envila.queuelab.cli;

import io.github.envila.queuelab.core.engine.SimulationEngine;
import io.github.envila.queuelab.core.model.SimulationConfig;
import io.github.envila.queuelab.core.model.SimulationResult;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;

public final class QueueLabCli {

    private static final long MILLIS_PER_MINUTE = 60_000L;

    private final Scanner input;
    private final PrintStream output;

    public QueueLabCli(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public static void main(String[] args) {
        QueueLabCli cli = new QueueLabCli(
                new Scanner(System.in),
                System.out
        );

        cli.run();
    }

    public void run() {
        printHeader();

        while (true) {
            output.println();
            output.println("SIMULATION CONFIGURATION");
            output.println("------------------------");

            Integer employees = readInteger(
                    "Number of employees (1-20): ", 1, 20
            );

            if (employees == null) {
                break;
            }

            Integer arrivalRate = readInteger(
                    "Customer arrivals per hour (1-300): ", 1, 300
            );

            if (arrivalRate == null) {
                break;
            }

            Double serviceMinutes = readDecimal(
                    "Service duration in minutes (0.5-30): ", 0.5, 30
            );

            if (serviceMinutes == null) {
                break;
            }

            Integer durationMinutes = readInteger(
                    "Simulation duration in minutes (15-480): ", 15, 480
            );

            if (durationMinutes == null) {
                break;
            }

            SimulationConfig configuration = new SimulationConfig(
                    employees,
                    arrivalRate,
                    Math.round(serviceMinutes * MILLIS_PER_MINUTE),
                    durationMinutes * MILLIS_PER_MINUTE
            );

            SimulationResult result =
                    new SimulationEngine().run(configuration);

            printResults(result);

            if (!readConfirmation()) {
                break;
            }
        }

        output.println();
        output.println("Thank you for using QueueLab.");
    }

    private void printHeader() {
        output.println("========================================");
        output.println("              QUEUELAB");
        output.println("         Retail Queue Simulator");
        output.println("========================================");
        output.println("Deterministic Discrete-Event Simulation");
    }

    private Integer readInteger(String prompt, int min, int max) {
        while (true) {
            output.print(prompt);
            output.flush();

            if (!input.hasNextLine()) {
                return null;
            }

            String value = input.nextLine().trim();

            try {
                int number = Integer.parseInt(value);

                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException exception) {
                // Invalid input is handled by the message below.
            }

            output.printf(
                    "Invalid input. Enter an integer between %d and %d.%n",
                    min, max
            );
        }
    }

    private Double readDecimal(String prompt, double min, double max) {
        while (true) {
            output.print(prompt);
            output.flush();

            if (!input.hasNextLine()) {
                return null;
            }

            String value = input.nextLine().trim();

            try {
                double number = Double.parseDouble(value);

                if (Double.isFinite(number)
                        && number >= min
                        && number <= max) {
                    return number;
                }
            } catch (NumberFormatException exception) {
                // Invalid input is handled by the message below.
            }

            output.printf(
                    Locale.ROOT,
                    "Invalid input. Enter a number between %.1f and %.1f.%n",
                    min, max
            );
        }
    }

    private boolean readConfirmation() {
        while (true) {
            output.println();
            output.print("Run another simulation? (y/n): ");
            output.flush();

            if (!input.hasNextLine()) {
                return false;
            }

            String answer = input.nextLine().trim();

            if (answer.equalsIgnoreCase("y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("n")) {
                return false;
            }

            output.println("Invalid input. Enter y or n.");
        }
    }

    private void printResults(SimulationResult result) {
        output.println();
        output.println("========================================");
        output.println("          SIMULATION RESULTS");
        output.println("========================================");

        output.printf(
                "Total customers:       %d%n",
                result.totalCustomers()
        );

        output.printf(
                "Customers served:      %d%n",
                result.customersServed()
        );

        output.printf(
                "Average waiting time:  %s%n",
                formatMinutes(result.averageWaitingTimeMs())
        );

        output.printf(
                "Maximum waiting time:  %s%n",
                formatMinutes(result.maximumWaitingTimeMs())
        );

        output.printf(
                Locale.ROOT,
                "Employee utilization:  %.2f%%%n",
                result.employeeUtilization()
        );

        output.printf(
                "Maximum queue length:  %d%n",
                result.maximumQueueLength()
        );

        output.printf(
                "Pending customers:     %d%n",
                result.pendingCustomers()
        );

        output.printf(
                Locale.ROOT,
                "Throughput:            %.2f customers/h%n",
                result.throughput()
        );

        output.println("========================================");
        output.println("Simulation completed successfully.");
    }

    private String formatMinutes(Number milliseconds) {
        if (milliseconds == null) {
            return "N/A";
        }

        return String.format(
                Locale.ROOT,
                "%.2f min",
                milliseconds.doubleValue() / MILLIS_PER_MINUTE
        );
    }
}
