package io.github.envila.queuelab.cli;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class QueueLabCliTest {

    private String execute(String userInput) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (
                Scanner scanner = new Scanner(userInput);
                PrintStream output = new PrintStream(
                        buffer, true, StandardCharsets.UTF_8
                )
        ) {
            QueueLabCli cli = new QueueLabCli(scanner, output);
            cli.run();
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }

    private int countOccurrences(String text, String value) {
        int count = 0;
        int index = 0;

        while ((index = text.indexOf(value, index)) != -1) {
            count++;
            index += value.length();
        }

        return count;
    }

    // CLI-001
    @Test
    void shouldDisplayApplicationHeader() {
        String output = execute("");

        assertTrue(output.contains("QUEUELAB"));
        assertTrue(output.contains("Retail Queue Simulator"));
        assertTrue(output.contains(
                "Deterministic Discrete-Event Simulation"
        ));
    }

    // CLI-002
    @Test
    void shouldDisplayAllReferenceScenarioMetrics() {
        String output = execute("2\n30\n2\n60\nn\n");

        assertAll(
                () -> assertTrue(output.contains(
                        "Total customers:       30"
                )),
                () -> assertTrue(output.contains(
                        "Customers served:      30"
                )),
                () -> assertTrue(output.contains(
                        "Average waiting time:  0.00 min"
                )),
                () -> assertTrue(output.contains(
                        "Maximum waiting time:  0.00 min"
                )),
                () -> assertTrue(output.contains(
                        "Employee utilization:  50.00%"
                )),
                () -> assertTrue(output.contains(
                        "Maximum queue length:  0"
                )),
                () -> assertTrue(output.contains(
                        "Pending customers:     0"
                )),
                () -> assertTrue(output.contains(
                        "Throughput:            30.00 customers/h"
                ))
        );
    }

    // CLI-003
    @Test
    void shouldRejectNonNumericIntegerInput() {
        String output = execute("abc\n2\n30\n2\n60\nn\n");

        assertTrue(output.contains(
                "Invalid input. Enter an integer between 1 and 20."
        ));
        assertTrue(output.contains(
                "Simulation completed successfully."
        ));
    }

    // CLI-004
    @Test
    void shouldRejectEmployeeCountOutsideAllowedRange() {
        String output = execute("0\n21\n2\n30\n2\n60\nn\n");

        assertEquals(2, countOccurrences(
                output,
                "Invalid input. Enter an integer between 1 and 20."
        ));
    }

    // CLI-005
    @Test
    void shouldRejectInvalidArrivalRate() {
        String output = execute("2\n0\n301\n30\n2\n60\nn\n");

        assertEquals(2, countOccurrences(
                output,
                "Invalid input. Enter an integer between 1 and 300."
        ));
    }

    // CLI-006
    @Test
    void shouldAcceptDecimalServiceDuration() {
        String output = execute("1\n60\n0.5\n60\nn\n");

        assertTrue(output.contains(
                "Customers served:      60"
        ));
        assertTrue(output.contains(
                "Employee utilization:  50.00%"
        ));
        assertFalse(output.contains("Invalid input."));
    }

    // CLI-007
    @Test
    void shouldRejectInvalidServiceDuration() {
        String output = execute(
                "2\n30\nabc\n0.4\n30.1\n2\n60\nn\n"
        );

        assertEquals(3, countOccurrences(
                output,
                "Invalid input. Enter a number between 0.5 and 30.0."
        ));
    }

    // CLI-008
    @Test
    void shouldRejectNonFiniteServiceDuration() {
        String output = execute(
                "2\n30\nNaN\nInfinity\n-Infinity\n2\n60\nn\n"
        );

        assertEquals(3, countOccurrences(
                output,
                "Invalid input. Enter a number between 0.5 and 30.0."
        ));
    }

    // CLI-009
    @Test
    void shouldRejectInvalidSimulationDuration() {
        String output = execute("2\n30\n2\n14\n481\n60\nn\n");

        assertEquals(2, countOccurrences(
                output,
                "Invalid input. Enter an integer between 15 and 480."
        ));
    }

    // CLI-010
    @Test
    void shouldRejectInvalidConfirmation() {
        String output = execute("2\n30\n2\n60\nmaybe\nn\n");

        assertTrue(output.contains(
                "Invalid input. Enter y or n."
        ));
        assertTrue(output.contains(
                "Thank you for using QueueLab."
        ));
    }

    // CLI-011
    @Test
    void shouldRunIndependentConsecutiveSimulations() {
        String output = execute(
                "2\n30\n2\n60\ny\n1\n4\n15\n15\nn\n"
        );

        assertEquals(2, countOccurrences(
                output,
                "Simulation completed successfully."
        ));

        assertTrue(output.contains(
                "Customers served:      30"
        ));
        assertTrue(output.contains(
                "Customers served:      1"
        ));
        assertTrue(output.contains(
                "Employee utilization:  100.00%"
        ));
    }

    // CLI-012
    @Test
    void shouldAcceptUppercaseConfirmation() {
        String output = execute(
                "2\n30\n2\n60\nY\n2\n30\n2\n60\nN\n"
        );

        assertEquals(2, countOccurrences(
                output,
                "Simulation completed successfully."
        ));
        assertFalse(output.contains("Invalid input."));
    }

    // CLI-013
    @Test
    void shouldExitGracefullyWhenInputIsEmpty() {
        String output = execute("");

        assertTrue(output.contains(
                "Thank you for using QueueLab."
        ));
        assertFalse(output.contains(
                "Simulation completed successfully."
        ));
    }

    // CLI-014
    @Test
    void shouldExitGracefullyWhenConfigurationIsIncomplete() {
        for (String partialInput : new String[]{
                "2\n",
                "2\n30\n",
                "2\n30\n2\n"
        }) {
            String output = execute(partialInput);

            assertTrue(output.contains(
                    "Thank you for using QueueLab."
            ));
            assertFalse(output.contains(
                    "Simulation completed successfully."
            ));
        }
    }

    // CLI-015
    @Test
    void shouldExitGracefullyAtConfirmationEndOfInput() {
        String output = execute("2\n30\n2\n60\n");

        assertTrue(output.contains(
                "Simulation completed successfully."
        ));
        assertTrue(output.contains(
                "Thank you for using QueueLab."
        ));
    }

    // CLI-016
    @Test
    void shouldDisplayCongestedScenarioMetrics() {
        String output = execute("1\n60\n3\n15\nn\n");

        assertAll(
                () -> assertTrue(output.contains(
                        "Total customers:       15"
                )),
                () -> assertTrue(output.contains(
                        "Customers served:      5"
                )),
                () -> assertTrue(output.contains(
                        "Average waiting time:  4.00 min"
                )),
                () -> assertTrue(output.contains(
                        "Maximum waiting time:  8.00 min"
                )),
                () -> assertTrue(output.contains(
                        "Employee utilization:  100.00%"
                )),
                () -> assertTrue(output.contains(
                        "Maximum queue length:  10"
                )),
                () -> assertTrue(output.contains(
                        "Pending customers:     10"
                )),
                () -> assertTrue(output.contains(
                        "Throughput:            20.00 customers/h"
                ))
        );
    }
}
