package vendingmachine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The core controller (Context) in the State design pattern.
 * Manages inventory, cash register, sales logs, and session balances.
 */
public class VendingMachine {

    private final Inventory inventory;
    private final CashRegister cashRegister;
    private VendingMachineState state;

    // Session state
    private String selectedSlotCode = null;
    private final Map<Integer, Integer> insertedCash = new HashMap<>();

    // Sales audit history
    private final List<Sale> salesHistory = new ArrayList<>();

    public VendingMachine() {
        this.inventory = new Inventory();
        this.cashRegister = new CashRegister();
        this.state = new IdleState();

        // Initialize inserted balance map
        for (int denom : CashRegister.ALL_DENOMINATIONS) {
            insertedCash.put(denom, 0);
        }

        setupInitialInventory();
    }

    private void setupInitialInventory() {
        // Row A: Beverages
        inventory.addSlot(createSlot("A1", new Product("Coca-Cola", 40), 10, 5));
        inventory.addSlot(createSlot("A2", new Product("Pepsi", 40), 10, 6));
        inventory.addSlot(createSlot("A3", new Product("Sprite", 35), 10, 4));

        // Row B: Snacks
        inventory.addSlot(createSlot("B1", new Product("Lay's Chips", 20), 15, 8));
        inventory.addSlot(createSlot("B2", new Product("Kurkure Masala", 20), 15, 5));
        inventory.addSlot(createSlot("B3", new Product("Oreo Cookies", 30), 12, 6));

        // Row C: Refreshments
        inventory.addSlot(createSlot("C1", new Product("Kinley Water", 20), 20, 10));
        inventory.addSlot(createSlot("C2", new Product("Frooti Mango", 15), 15, 7));
        inventory.addSlot(createSlot("C3", new Product("Red Bull", 110), 8, 3));
    }

    private Slot createSlot(String code, Product product, int capacity, int quantity) {
        Slot slot = new Slot(code, capacity);
        slot.assignProduct(product, quantity);
        return slot;
    }

    public synchronized void changeState(VendingMachineState newState) {
        this.state = newState;
    }

    // State Pattern Delegates
    public synchronized String selectSlot(String code) {
        return state.selectSlot(this, code);
    }

    public synchronized String insertMoney(int denomination) {
        return state.insertMoney(this, denomination);
    }

    public synchronized String pressCancel() {
        return state.pressCancel(this);
    }

    public synchronized String dispense() {
        return state.dispense(this);
    }

    public synchronized String enterMaintenance() {
        return state.enterMaintenance(this);
    }

    public synchronized String exitMaintenance() {
        return state.exitMaintenance(this);
    }

    // Getters and Setters
    public Inventory getInventory() {
        return inventory;
    }

    public CashRegister getCashRegister() {
        return cashRegister;
    }

    public VendingMachineState getState() {
        return state;
    }

    public synchronized String getSelectedSlotCode() {
        return selectedSlotCode;
    }

    public synchronized void setSelectedSlotCode(String selectedSlotCode) {
        this.selectedSlotCode = selectedSlotCode;
    }

    public synchronized Map<Integer, Integer> getInsertedCash() {
        return new HashMap<>(insertedCash);
    }

    public synchronized void addInsertedCash(int denomination, int quantity) {
        insertedCash.put(denomination, insertedCash.getOrDefault(denomination, 0) + quantity);
    }

    public synchronized void clearInsertedCash() {
        for (int denom : CashRegister.ALL_DENOMINATIONS) {
            insertedCash.put(denom, 0);
        }
    }

    public synchronized int getInsertedBalance() {
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : insertedCash.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }

    public synchronized void recordSale(String productName, int price) {
        salesHistory.add(new Sale(productName, price));
    }

    // Admin Operations (only active during MaintenanceState)
    public synchronized String restockSlot(String code, int quantity) {
        if (!(state instanceof MaintenanceState)) {
            return "Unauthorized. Machine must be in Maintenance Mode.";
        }
        Slot slot = inventory.getSlot(code);
        if (slot == null) {
            return "Invalid slot code: " + code;
        }
        try {
            slot.restock(quantity);
            return "Restocked slot " + code + ". Current stock: " + slot.getQuantity() + "/" + slot.getCapacity() + ".";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public synchronized String configureSlot(String code, String productName, int price, int capacity, int quantity) {
        if (!(state instanceof MaintenanceState)) {
            return "Unauthorized. Machine must be in Maintenance Mode.";
        }
        Slot slot = inventory.getSlot(code);
        if (slot == null) {
            slot = new Slot(code, capacity);
            inventory.addSlot(slot);
        }
        Product product = new Product(productName, price);
        slot.clear();
        slot.assignProduct(product, quantity);
        return "Configured slot " + code + " with " + productName + " (₹" + price + "), stock: " + quantity + "/" + capacity + ".";
    }

    public synchronized CollectCashResult collectAllCash() {
        if (!(state instanceof MaintenanceState)) {
            throw new SecurityException("Unauthorized. Machine must be in Maintenance Mode.");
        }
        int total = cashRegister.getTotalValue();
        Map<Integer, Integer> report = cashRegister.getInventoryReport();
        
        // Remove cash from register
        for (int denom : CashRegister.ALL_DENOMINATIONS) {
            cashRegister.getInventoryReport().put(denom, 0);
            try {
                cashRegister.removeCash(denom, report.getOrDefault(denom, 0));
            } catch (Exception ignored) {}
        }
        
        return new CollectCashResult(total, report);
    }

    public synchronized String refillCashRegister(int denomination, int quantity) {
        if (!(state instanceof MaintenanceState)) {
            return "Unauthorized. Machine must be in Maintenance Mode.";
        }
        try {
            cashRegister.addCash(denomination, quantity);
            return "Refilled " + quantity + " x ₹" + denomination + " into the cash register.";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    public synchronized SalesReport getSalesReport() {
        if (!(state instanceof MaintenanceState)) {
            throw new SecurityException("Unauthorized. Machine must be in Maintenance Mode.");
        }
        int totalRevenue = 0;
        Map<String, Integer> counts = new HashMap<>();
        for (Sale sale : salesHistory) {
            totalRevenue += sale.getPrice();
            counts.put(sale.getProductName(), counts.getOrDefault(sale.getProductName(), 0) + 1);
        }
        return new SalesReport(totalRevenue, salesHistory.size(), counts);
    }

    // Domain DTOs
    public static class Sale {
        private final String productName;
        private final int price;

        public Sale(String productName, int price) {
            this.productName = productName;
            this.price = price;
        }

        public String getProductName() {
            return productName;
        }

        public int getPrice() {
            return price;
        }
    }

    public static class SalesReport {
        private final int totalRevenue;
        private final int totalSalesCount;
        private final Map<String, Integer> itemSales;

        public SalesReport(int totalRevenue, int totalSalesCount, Map<String, Integer> itemSales) {
            this.totalRevenue = totalRevenue;
            this.totalSalesCount = totalSalesCount;
            this.itemSales = itemSales;
        }

        public int getTotalRevenue() {
            return totalRevenue;
        }

        public int getTotalSalesCount() {
            return totalSalesCount;
        }

        public Map<String, Integer> getItemSales() {
            return itemSales;
        }
    }

    public static class CollectCashResult {
        private final int totalCollected;
        private final Map<Integer, Integer> breakdown;

        public CollectCashResult(int totalCollected, Map<Integer, Integer> breakdown) {
            this.totalCollected = totalCollected;
            this.breakdown = breakdown;
        }

        public int getTotalCollected() {
            return totalCollected;
        }

        public Map<Integer, Integer> getBreakdown() {
            return breakdown;
        }
    }
}
