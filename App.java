package vendingmachine;

import java.util.Map;
import java.util.Scanner;

/**
 * Main application class running the simulator loops.
 * Controls both customer transaction actions and admin configuration settings.
 */
public class App {

    public static void main(String[] args) {
        VendingMachine machine = new VendingMachine();
        String notification = "Welcome to Rupee Vending Machine!";
        Scanner scanner = new Scanner(System.in);

        try {
            while (true) {
                VendingMachineDisplay.clearScreen();
                System.out.print(VendingMachineDisplay.render(machine, notification));
                notification = ""; // Clear notification

                String stateName = machine.getState().getStateName();

                if ("MaintenanceState".equals(stateName)) {
                    System.out.println("\n=== ADMIN MAINTENANCE MENU ===");
                    System.out.println("1. Restock Existing Slot");
                    System.out.println("2. Reconfigure Slot (Product/Price/Capacity)");
                    System.out.println("3. Collect All Cash from Machine");
                    System.out.println("4. Refill Register Cash (Add Float Coins/Bills)");
                    System.out.println("5. View Sales & Revenue Report");
                    System.out.println("6. Show Cash Register Inventory");
                    System.out.println("7. Exit Maintenance Mode (Return to Customer Mode)");
                    System.out.println("8. Shutdown Machine");
                    System.out.print("\nEnter admin action (1-8): ");

                    String choice = scanner.nextLine().trim();
                    switch (choice) {
                        case "1":
                            System.out.print("Enter slot code (e.g., A1, B3): ");
                            String code1 = scanner.nextLine().trim().toUpperCase();
                            System.out.print("Enter quantity to add: ");
                            try {
                                int qty = Integer.parseInt(scanner.nextLine().trim());
                                notification = machine.restockSlot(code1, qty);
                            } catch (NumberFormatException e) {
                                notification = "Invalid quantity format.";
                            }
                            break;
                        case "2":
                            System.out.print("Enter slot code (e.g., A1, B3): ");
                            String code2 = scanner.nextLine().trim().toUpperCase();
                            System.out.print("Enter product name: ");
                            String name = scanner.nextLine().trim();
                            System.out.print("Enter price (₹): ");
                            try {
                                int price = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter slot capacity: ");
                                int cap = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter starting stock quantity: ");
                                int qty = Integer.parseInt(scanner.nextLine().trim());
                                notification = machine.configureSlot(code2, name, price, cap, qty);
                            } catch (NumberFormatException e) {
                                notification = "Invalid number format for price, capacity, or quantity.";
                            }
                            break;
                        case "3":
                            try {
                                VendingMachine.CollectCashResult result = machine.collectAllCash();
                                StringBuilder sb = new StringBuilder();
                                for (Map.Entry<Integer, Integer> entry : result.getBreakdown().entrySet()) {
                                    if (entry.getValue() > 0) {
                                        if (sb.length() > 0) sb.append(", ");
                                        sb.append("₹").append(entry.getKey()).append("x").append(entry.getValue());
                                    }
                                }
                                notification = "Collected ₹" + result.getTotalCollected() + ". Details: " + (sb.length() > 0 ? sb.toString() : "None");
                            } catch (Exception e) {
                                notification = "Error: " + e.getMessage();
                            }
                            break;
                        case "4":
                            System.out.println("\nSupported Denominations: 1, 2, 5, 10, 20, 50, 100, 200, 500");
                            System.out.print("Enter denomination (₹): ");
                            try {
                                int denom = Integer.parseInt(scanner.nextLine().trim());
                                System.out.print("Enter quantity to add: ");
                                int qty = Integer.parseInt(scanner.nextLine().trim());
                                notification = machine.refillCashRegister(denom, qty);
                            } catch (NumberFormatException e) {
                                notification = "Invalid integer format.";
                            }
                            break;
                        case "5":
                            try {
                                VendingMachine.SalesReport report = machine.getSalesReport();
                                System.out.println("\n--- SALES REPORT ---");
                                System.out.println("Total Revenue: ₹" + report.getTotalRevenue());
                                System.out.println("Total Transactions: " + report.getTotalSalesCount());
                                System.out.println("Sales by Item:");
                                for (Map.Entry<String, Integer> entry : report.getItemSales().entrySet()) {
                                    System.out.println("  - " + entry.getKey() + ": " + entry.getValue() + " units sold");
                                }
                                System.out.println("--------------------");
                                System.out.print("\nPress Enter to return to Admin Menu...");
                                scanner.nextLine();
                            } catch (Exception e) {
                                notification = "Error: " + e.getMessage();
                            }
                            break;
                        case "6":
                            Map<Integer, Integer> inv = machine.getCashRegister().getInventoryReport();
                            System.out.println("\n--- CASH REGISTER INVENTORY ---");
                            int totalVal = 0;
                            for (int denom : CashRegister.ALL_DENOMINATIONS) {
                                int count = inv.getOrDefault(denom, 0);
                                int val = denom * count;
                                totalVal += val;
                                if (count > 0) {
                                    System.out.printf("  ₹%-3d : %3d units (₹%d)%n", denom, count, val);
                                }
                            }
                            System.out.println("Total Cash Held: ₹" + totalVal);
                            System.out.println("--------------------------------");
                            System.out.print("\nPress Enter to return to Admin Menu...");
                            scanner.nextLine();
                            break;
                        case "7":
                            notification = machine.exitMaintenance();
                            break;
                        case "8":
                            System.out.println("\nShutting down vending machine. Goodbye!");
                            System.exit(0);
                        default:
                            notification = "Invalid choice. Please select 1-8.";
                    }
                } else {
                    // Customer Mode Interface
                    System.out.println("\n=== CUSTOMER OPTIONS ===");
                    System.out.println("1. Select Item Slot (e.g., A1, B2)");
                    System.out.println("2. Insert Money (Coins/Bills)");
                    System.out.println("3. Confirm Purchase (Dispense)");
                    System.out.println("4. Press Refund / Cancel");
                    System.out.println("5. Access Admin Panel");
                    System.out.println("6. Exit Simulator");
                    System.out.print("\nEnter choice (1-6): ");

                    String choice = scanner.nextLine().trim();
                    switch (choice) {
                        case "1":
                            System.out.print("Enter slot code (A1-C3): ");
                            String code = scanner.nextLine().trim().toUpperCase();
                            notification = machine.selectSlot(code);
                            break;
                        case "2":
                            System.out.println("\nSupported Denominations: Coins (1, 2, 5, 10) | Bills (10, 20, 50, 100, 200, 500)");
                            System.out.print("Enter amount to insert (₹): ");
                            try {
                                int amount = Integer.parseInt(scanner.nextLine().trim());
                                notification = machine.insertMoney(amount);
                            } catch (NumberFormatException e) {
                                notification = "Please enter an integer amount.";
                            }
                            break;
                        case "3":
                            notification = machine.dispense();
                            break;
                        case "4":
                            notification = machine.pressCancel();
                            break;
                        case "5":
                            System.out.print("Enter admin password: ");
                            String pwd = scanner.nextLine().trim();
                            if ("admin123".equals(pwd)) {
                                notification = machine.enterMaintenance();
                            } else {
                                notification = "Access Denied: Incorrect Password.";
                            }
                            break;
                        case "6":
                            System.out.println("\nExiting simulator. Thank you!");
                            System.exit(0);
                        default:
                            notification = "Invalid choice. Please select 1-6.";
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("\nAn error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
