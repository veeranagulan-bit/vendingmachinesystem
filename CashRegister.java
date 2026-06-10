package vendingmachine;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Manages the currency inventory inside the vending machine.
 * Computes change combinations and registers inserted funds.
 */
public class CashRegister {
    
    public static final int[] ALL_DENOMINATIONS = { 500, 200, 100, 50, 20, 10, 5, 2, 1 };
    
    private final Map<Integer, Integer> cashInventory = new TreeMap<>((a, b) -> b.compareTo(a)); // Descending order

    public CashRegister() {
        // Initialize inventory map
        for (int denom : ALL_DENOMINATIONS) {
            cashInventory.put(denom, 0);
        }
        initializeFloatCash();
    }

    private void initializeFloatCash() {
        // Default coins and bills for change making
        cashInventory.put(500, 2);
        cashInventory.put(200, 5);
        cashInventory.put(100, 10);
        cashInventory.put(50, 15);
        cashInventory.put(20, 20);
        cashInventory.put(10, 30);
        cashInventory.put(5, 40);
        cashInventory.put(2, 50);
        cashInventory.put(1, 50);
    }

    public synchronized void addCash(int denomination, int quantity) {
        if (!cashInventory.containsKey(denomination)) {
            throw new IllegalArgumentException("Unsupported denomination: ₹" + denomination);
        }
        cashInventory.put(denomination, cashInventory.get(denomination) + quantity);
    }

    public synchronized void removeCash(int denomination, int quantity) {
        if (!cashInventory.containsKey(denomination)) {
            throw new IllegalArgumentException("Unsupported denomination: ₹" + denomination);
        }
        int current = cashInventory.get(denomination);
        if (current < quantity) {
            throw new IllegalArgumentException("Insufficient notes/coins of ₹" + denomination + " to remove.");
        }
        cashInventory.put(denomination, current - quantity);
    }

    public synchronized int getTotalValue() {
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : cashInventory.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }

    /**
     * Checks if change can be made, returning the change breakdown.
     * Throws InsufficientChangeException if change cannot be made.
     */
    public synchronized Map<Integer, Integer> calculateChange(int amount) throws InsufficientChangeException {
        if (amount == 0) {
            return new HashMap<>();
        }

        Map<Integer, Integer> changeToGive = new HashMap<>();
        int remaining = amount;

        // Clone current inventory to simulate dispensing
        Map<Integer, Integer> tempInventory = new HashMap<>(cashInventory);

        for (int denom : ALL_DENOMINATIONS) {
            if (remaining >= denom) {
                int available = tempInventory.getOrDefault(denom, 0);
                int needed = remaining / denom;
                int actual = Math.min(needed, available);

                if (actual > 0) {
                    changeToGive.put(denom, actual);
                    remaining -= denom * actual;
                    tempInventory.put(denom, available - actual);
                }

                if (remaining == 0) {
                    break;
                }
            }
        }

        if (remaining > 0) {
            throw new InsufficientChangeException("Cannot dispense exact change. Register is short of small denominations.");
        }

        return changeToGive;
    }

    /**
     * Deducts the change from inventory and returns the breakdown.
     */
    public synchronized Map<Integer, Integer> dispenseChange(int amount) throws InsufficientChangeException {
        Map<Integer, Integer> changeBreakdown = calculateChange(amount);
        for (Map.Entry<Integer, Integer> entry : changeBreakdown.entrySet()) {
            removeCash(entry.getKey(), entry.getValue());
        }
        return changeBreakdown;
    }

    public synchronized Map<Integer, Integer> getInventoryReport() {
        return new HashMap<>(cashInventory);
    }
    
    public boolean isSupportedDenomination(int amount) {
        for (int d : ALL_DENOMINATIONS) {
            if (d == amount) return true;
        }
        return false;
    }
}
