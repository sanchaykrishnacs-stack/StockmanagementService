package com.warehouse;

/** One valid stock movement. Quantity is in whole units. */
public record Movement(String id, String sku, String direction, int quantity, String warehouse) {

    /** Parses one CSV line. Missing or invalid values are rejected, never replaced. */
    public static Movement parse(String line) {
        String[] p = line.split(",", -1);
        if (p.length != 5) {
            throw new IllegalArgumentException("Expected 5 fields but found " + p.length);
        }
        String[] names = {"movement_id", "sku", "direction", "quantity", "warehouse"};
        for (int i = 0; i < p.length; i++) {
            p[i] = p[i].trim();
            if (p[i].isEmpty()) {
                throw new IllegalArgumentException("Missing value: " + names[i]);
            }
        }
        if (!p[2].equals("in") && !p[2].equals("out")) {
            throw new IllegalArgumentException("Direction must be in or out: " + p[2]);
        }
        int quantity;
        try {
            quantity = Integer.parseInt(p[3]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity is not a whole number: " + p[3]);
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0: " + quantity);
        }
        return new Movement(p[0], p[1], p[2], quantity, p[4]);
    }
}
