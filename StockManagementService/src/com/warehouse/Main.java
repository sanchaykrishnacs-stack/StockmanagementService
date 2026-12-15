package com.warehouse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class Main {

    private static final String HEADER = "movement_id,sku,direction,quantity,warehouse";

    public static void main(String[] args) throws IOException {
        Path input = Path.of(args.length > 0 ? args[0] : "data/practice-data.csv");
        List<String> lines = Files.readAllLines(input);
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER)) {
            System.out.println("Input is empty or has the wrong header: " + input);
            return;
        }

        MovementService service = new MovementService();
        List<String> results = new ArrayList<>();
        results.add("line,movement_id,status,detail");
        int applied = 0;
        int rejected = 0;

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            String id = line.split(",", -1)[0];
            try {
                int balance = service.apply(Movement.parse(line));
                results.add((i + 1) + "," + id + ",APPLIED,balance=" + balance);
                applied++;
            } catch (IllegalArgumentException | IllegalStateException | ArithmeticException e) {
                results.add((i + 1) + "," + id + ",REJECTED,\"" + e.getMessage().replace("\"", "\"\"") + "\"");
                rejected++;
            }
        }

        List<String> balances = new ArrayList<>();
        balances.add("sku,warehouse,balance");
        new TreeMap<>(service.getBalances()).forEach((k, v) -> balances.add(k + "," + v));

        Files.createDirectories(Path.of("output"));
        Files.write(Path.of("output/movement-results.csv"), results);
        Files.write(Path.of("output/balances.csv"), balances);

        results.forEach(System.out::println);
        System.out.println();
        balances.forEach(System.out::println);
        System.out.println("\nApplied: " + applied + ", Rejected: " + rejected);
    }
}
