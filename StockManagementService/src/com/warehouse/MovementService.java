package com.warehouse;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Applies movements to balances held per SKU and warehouse. */
public class MovementService {

    private final Map<String, Integer> balances = new TreeMap<>();
    private final Set<String> appliedIds = new HashSet<>();

    /** Applies a movement, or throws and leaves all balances unchanged. */
    public int apply(Movement m) {
        if (appliedIds.contains(m.id())) {
            throw new IllegalStateException("Duplicate movement_id: " + m.id());
        }
        int current = getBalance(m.sku(), m.warehouse());
        int updated;
        if (m.direction().equals("in")) {
            updated = Math.addExact(current, m.quantity());
        } else {
            if (m.quantity() > current) {
                throw new IllegalStateException(
                        "Insufficient stock: available " + current + ", requested " + m.quantity());
            }
            updated = current - m.quantity();
        }
        balances.put(key(m.sku(), m.warehouse()), updated);
        appliedIds.add(m.id());
        return updated;
    }

    public int getBalance(String sku, String warehouse) {
        return balances.getOrDefault(key(sku, warehouse), 0);
    }

    /** Keys have the form sku,warehouse. */
    public Map<String, Integer> getBalances() {
        return Map.copyOf(balances);
    }

    private static String key(String sku, String warehouse) {
        return sku + "," + warehouse;
    }
}
