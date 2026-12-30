package com.vanthex.trading.app;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class MainTest {
    private String run(String commands) {
        var originalInput = System.in;
        var originalOutput = System.out;
        var captured = new ByteArrayOutputStream();
        try (var output = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)));
            System.setOut(output);
            Main.main(new String[0]);
            return captured.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    @Test
    void addsSearchesReportsAndDeletes() {
        String output = run("1\n1\neur/usd\nbuy\n0.1\n25.50\n3\n1\n5\n6\n7\n4\n1\n2\n0\n");
        assertTrue(output.contains("Trade added successfully."));
        assertTrue(output.contains("Symbol: EUR/USD"));
        assertTrue(output.contains("Net Profit: 25.50"));
        assertTrue(output.contains("Profit Factor: N/A"));
        assertTrue(output.contains("Best Pair: EUR/USD"));
        assertTrue(output.contains("Trade deleted successfully."));
        assertTrue(output.contains("No trades available."));
        assertTrue(output.contains("Thank you"));
    }

    @Test
    void rejectsInvalidInputAndContinues() {
        String output = run("bad\n1\n0\nEUR/USD\nBUY\n1\n5\n1\n1\nEUR/USD\nBUY\nNaN\n5\n5\n0\n");
        assertTrue(output.contains("Invalid input"));
        assertTrue(output.contains("ID must be positive."));
        assertTrue(output.contains("Invalid lot size."));
        assertTrue(output.contains("Total Trades: 0"));
        assertTrue(output.contains("Thank you"));
    }

    @Test
    void exitsCleanlyWhenInputEndsMidTrade() {
        String output = run("1\n1\n");
        assertTrue(output.contains("Input ended."));
    }

    @Test
    void exitsCleanlyOnEmptyInput() {
        assertTrue(run("").contains("VANTHEX TRADING JOURNAL"));
    }
}
