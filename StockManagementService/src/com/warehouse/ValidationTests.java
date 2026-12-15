package com.warehouse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Runs the three required cases and writes what was actually observed. */
public class ValidationTests {

    private static final List<String> rows = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        rows.add("test_id,test_case,expected,observed,pass_fail,evidence");

        MovementService s = new MovementService();
        s.apply(Movement.parse("T-1,SKU-001,in,10,WH-A"));
        s.apply(Movement.parse("T-2,SKU-001,out,4,WH-A"));
        record("T01", "Normal input", "balance=6", "balance=" + s.getBalance("SKU-001", "WH-A"));

        record("T02", "Missing or empty input", "Missing value: quantity",
                attempt(s, "T-3,SKU-001,in,,WH-A"));

        String error = attempt(s, "T-4,SKU-001,out,7,WH-A");
        record("T03", "Constraint violation",
                "Insufficient stock: available 6; requested 7; balance=6",
                error.replace(",", ";") + "; balance=" + s.getBalance("SKU-001", "WH-A"));

        Files.createDirectories(Path.of("output"));
        Files.write(Path.of("output/validation-results.csv"), rows);
        rows.forEach(System.out::println);
    }

    private static String attempt(MovementService s, String line) {
        try {
            s.apply(Movement.parse(line));
            return "accepted";
        } catch (IllegalArgumentException | IllegalStateException e) {
            return e.getMessage();
        }
    }

    private static void record(String id, String name, String expected, String observed) {
        String result = expected.equals(observed) ? "PASS" : "FAIL";
        rows.add(String.join(",", id, name, expected, observed, result, "output/test-log.txt"));
    }
}
