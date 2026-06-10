package vendingmachine;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages the collection of product slots in the vending machine.
 */
public class Inventory {
    private final Map<String, Slot> slots = new HashMap<>();

    public void addSlot(Slot slot) {
        slots.put(slot.getCode().toUpperCase(), slot);
    }

    public Slot getSlot(String code) {
        if (code == null) return null;
        return slots.get(code.toUpperCase());
    }

    public Map<String, Slot> getAllSlots() {
        return slots;
    }

    public boolean isAvailable(String code) {
        Slot slot = getSlot(code);
        return slot != null && !slot.isEmpty();
    }
}
