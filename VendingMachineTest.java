package vendingmachine;

import java.util.Map;

/**
 * Self-contained verification suite for testing Vending Machine LLD components.
 * Runs without external testing dependencies like JUnit.
 */
public class VendingMachineTest {

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   RUNNING JAVA VENDING MACHINE LLD TESTS");
        System.out.println("=========================================");

        try {
            testProductAndSlot();
            System.out.println("[ PASS ] testProductAndSlot");

            testCashRegisterChange();
            System.out.println("[ PASS ] testCashRegisterChange");

            testCustomerPurchaseFlow();
            System.out.println("[ PASS ] testCustomerPurchaseFlow");

            testPurchaseWithChange();
            System.out.println("[ PASS ] testPurchaseWithChange");

            testCancelTransaction();
            System.out.println("[ PASS ] testCancelTransaction");

            testAdminOperations();
            System.out.println("[ PASS ] testAdminOperations");

            System.out.println("\n>>> ALL TESTS PASSED SUCCESSFULLY! (6/6) <<<");
        } catch (Throwable t) {
            System.err.println("\n>>> TEST RUN FAILURE! <<<");
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void assertEquals(Object expected, Object actual) {
        if (expected == null && actual == null) return;
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError("Comparison Failure - Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Assertion Failed: " + message);
        }
    }

    private static void testProductAndSlot() {
        Product p = new Product("Chips", 20);
        assertEquals("Chips", p.getName());
        assertEquals(20, p.getPrice());

        Slot s = new Slot("A1", 5);
        assertEquals("A1", s.getCode());
        assertTrue(s.isEmpty(), "Slot should be empty initially");

        s.assignProduct(p, 3);
        assertEquals(3, s.getQuantity());
        assertEquals("Chips", s.getProduct().getName());

        s.restock(4); // 3 + 4 = 7, but capped at 5
        assertEquals(5, s.getQuantity());

        s.decrement();
        assertEquals(4, s.getQuantity());
    }

    private static void testCashRegisterChange() throws Exception {
        CashRegister reg = new CashRegister();
        // Reset inventory to test exact change calculations in isolation
        for (int denom : CashRegister.ALL_DENOMINATIONS) {
            reg.getInventoryReport().put(denom, 0);
            try {
                reg.removeCash(denom, reg.getInventoryReport().getOrDefault(denom, 0));
            } catch (Exception ignored) {}
        }
        
        reg.addCash(10, 5);  // ₹50 in ₹10
        reg.addCash(2, 5);   // ₹10 in ₹2
        reg.addCash(1, 10);  // ₹10 in ₹1

        // Request ₹14 change
        Map<Integer, Integer> change = reg.calculateChange(14);
        assertEquals(1, change.getOrDefault(10, 0));
        assertEquals(2, change.getOrDefault(2, 0));
        assertEquals(0, change.getOrDefault(1, 0));

        // Dispense change
        Map<Integer, Integer> dispensed = reg.dispenseChange(14);
        assertEquals(1, dispensed.getOrDefault(10, 0));
        assertEquals(2, dispensed.getOrDefault(2, 0));

        // Check remaining register balances
        Map<Integer, Integer> report = reg.getInventoryReport();
        assertEquals(4, report.getOrDefault(10, 0));
        assertEquals(3, report.getOrDefault(2, 0));

        // Attempt impossible change
        try {
            reg.calculateChange(100);
            throw new AssertionError("Should have failed to calculate change for ₹100");
        } catch (InsufficientChangeException expected) {
            // Success
        }
    }

    private static void testCustomerPurchaseFlow() {
        VendingMachine machine = new VendingMachine();
        assertTrue(machine.getState() instanceof IdleState, "Should start in IdleState");

        // Select slot A1 (Coca-Cola, ₹40)
        String msg = machine.selectSlot("A1");
        assertTrue(msg.contains("Selected Coca-Cola"), "Selection feedback incorrect");
        assertEquals("A1", machine.getSelectedSlotCode());
        assertTrue(machine.getState() instanceof AcceptingMoneyState, "Should transition to AcceptingMoneyState");

        // Insert ₹20
        machine.insertMoney(20);
        assertEquals(20, machine.getInsertedBalance());

        // Insert ₹20 more
        machine.insertMoney(20);
        assertEquals(40, machine.getInsertedBalance());

        // Complete purchase
        msg = machine.dispense();
        assertTrue(msg.contains("Dispensed Coca-Cola"), "Dispensing feedback incorrect");
        assertTrue(machine.getState() instanceof IdleState, "Should transition back to IdleState");
        assertEquals(null, machine.getSelectedSlotCode());

        // Verify stock decremented
        Slot slot = machine.getInventory().getSlot("A1");
        assertEquals(4, slot.getQuantity()); // 5 -> 4
    }

    private static void testPurchaseWithChange() {
        VendingMachine machine = new VendingMachine();
        // Select B1 (Lay's Chips, ₹20, stock 8)
        machine.selectSlot("B1");
        // Insert ₹50 bill
        machine.insertMoney(50);

        String msg = machine.dispense();
        assertTrue(msg.contains("Dispensed Lay's Chips"), "Failed to dispense");
        assertTrue(msg.contains("Change due: ₹30") || msg.contains("Change dispensed"), "Failed to prompt for change return");

        // Complete change dispensing
        String changeMsg = machine.dispense();
        assertTrue(changeMsg.contains("Change dispensed"), "Failed to return change");
        assertTrue(machine.getState() instanceof IdleState, "Should end in IdleState");

        // Verify stock
        assertEquals(7, machine.getInventory().getSlot("B1").getQuantity());
    }

    private static void testCancelTransaction() {
        VendingMachine machine = new VendingMachine();
        machine.selectSlot("C2"); // Frooti Mango, ₹15
        machine.insertMoney(10);
        machine.insertMoney(5);

        String msg = machine.pressCancel();
        assertTrue(msg.contains("Refunded"), "Cancellation feedback incorrect");
        assertTrue(msg.contains("₹10x1"), "Failed to refund ₹10 bill");
        assertTrue(msg.contains("₹5x1"), "Failed to refund ₹5 coin");

        assertTrue(machine.getState() instanceof IdleState, "Should return to IdleState");
        assertEquals(0, machine.getInsertedBalance());
        assertEquals(null, machine.getSelectedSlotCode());
    }

    private static void testAdminOperations() {
        VendingMachine machine = new VendingMachine();

        // Unauthorized restock in IdleState
        String msg = machine.restockSlot("A1", 5);
        assertTrue(msg.contains("Unauthorized"), "Restock should be blocked in operational mode");

        // Enter maintenance
        machine.enterMaintenance();
        assertTrue(machine.getState() instanceof MaintenanceState, "Should enter MaintenanceState");

        // Restock
        msg = machine.restockSlot("A1", 5);
        assertTrue(msg.contains("Restocked slot A1"), "Admin restock failed");
        assertEquals(10, machine.getInventory().getSlot("A1").getQuantity()); // 5 + 5

        // Configure new slot D1
        msg = machine.configureSlot("D1", "Samosa", 25, 10, 5);
        assertTrue(msg.contains("Configured slot D1 with Samosa"), "Configuration failed");
        assertEquals("Samosa", machine.getInventory().getSlot("D1").getProduct().getName());
        assertEquals(25, machine.getInventory().getSlot("D1").getProduct().getPrice());

        // Exit maintenance
        machine.exitMaintenance();
        assertTrue(machine.getState() instanceof IdleState, "Exiting maintenance should enter IdleState");
    }
}
