package vendingmachine;

import java.util.Map;

/**
 * Visual engine responsible for displaying the state of the vending machine
 * in the terminal with Unicode borders and formatted cells.
 */
public class VendingMachineDisplay {

    public static String render(VendingMachine machine, String notification) {
        String stateName = machine.getState().getStateName();
        int balance = machine.getInsertedBalance();
        String selected = machine.getSelectedSlotCode() != null ? machine.getSelectedSlotCode() : "NONE";

        // Determine LED display lines
        String statusLine;
        switch (stateName) {
            case "IdleState":
                statusLine = "      INSERT COIN / CHOOSE SLOT";
                break;
            case "AcceptingMoneyState":
                statusLine = "  SLOT: " + selected + " | INSERT MORE CASH";
                break;
            case "DispensingState":
                statusLine = "       DISPENSING ITEM...";
                break;
            case "ChangeDispensingState":
                statusLine = "       DISPENSING CHANGE...";
                break;
            case "MaintenanceState":
                statusLine = "      * MAINTENANCE MODE *";
                break;
            default:
                statusLine = "        STATE: " + stateName;
        }

        String balanceLine = "       BALANCE: ₹" + balance;
        
        // Format notification
        String notificationLine = "";
        if (notification != null && !notification.isEmpty()) {
            String temp = notification.length() > 42 ? notification.substring(0, 39) + "..." : notification;
            int totalPad = 42 - temp.length();
            int leftPad = totalPad / 2;
            int rightPad = totalPad - leftPad;
            notificationLine = " ".repeat(leftPad) + temp + " ".repeat(rightPad);
        }

        // Fetch slots
        Inventory inventory = machine.getInventory();
        
        // Rows and Columns grid representation
        String[][] grid = {
            {"A1", "A2", "A3"},
            {"B1", "B2", "B3"},
            {"C1", "C2", "C3"}
        };

        StringBuilder sb = new StringBuilder();
        
        // Draw the top header
        sb.append("  =======================================================\n");
        sb.append("  #               SIVA VENDING MACHINE                 #\n");
        sb.append("  =======================================================\n");
        sb.append("  ┌─────────────────────────────────────────────────────┐\n");
        sb.append("  │                   SHELVES DISPLAY                   │\n");
        sb.append("  └─────────────────────────────────────────────────────┘\n");

        for (int i = 0; i < grid.length; i++) {
            if (i == 0) {
                sb.append("  ┌─────────────────┬─────────────────┬─────────────────┐\n");
            } else {
                sb.append("  ├─────────────────┼─────────────────┼─────────────────┤\n");
            }

            String code1 = grid[i][0];
            String code2 = grid[i][1];
            String code3 = grid[i][2];

            sb.append("  │ ").append(formatCellLine1(inventory, code1))
              .append(" │ ").append(formatCellLine1(inventory, code2))
              .append(" │ ").append(formatCellLine1(inventory, code3))
              .append(" │\n");

            sb.append("  │ ").append(formatCellLine2(inventory, code1))
              .append(" │ ").append(formatCellLine2(inventory, code2))
              .append(" │ ").append(formatCellLine2(inventory, code3))
              .append(" │\n");
        }
        sb.append("  └─────────────────┴─────────────────┴─────────────────┘\n");

        // Digital LED Display panel
        sb.append("  ┌─────────────────────────────────────────────────────┐\n");
        sb.append("  │                 DIGITAL LED DISPLAY                 │\n");
        sb.append("  │ ┌─────────────────────────────────────────────────┐ │\n");
        sb.append("  │ │ ").append(padRight(statusLine, 47)).append(" │ │\n");
        sb.append("  │ │ ").append(padRight(balanceLine, 47)).append(" │ │\n");
        if (!notificationLine.isEmpty()) {
            sb.append("  │ ├─────────────────────────────────────────────────┤ │\n");
            sb.append("  │ │ ").append(padRight(notificationLine, 47)).append(" │ │\n");
        }
        sb.append("  │ └─────────────────────────────────────────────────┘ │\n");
        sb.append("  └─────────────────────────────────────────────────────┘\n");

        // Coin / Bill Slots UI
        sb.append("  ┌─────────────────────────────────┬───────────────────┐\n");
        sb.append("  │         COIN/BILL SLOTS         │   REFUND LEVER    │\n");
        sb.append("  │ Coins: ₹1, ₹2, ₹5, ₹10          │                   │\n");
        sb.append("  │ Bills: ₹10, ₹20, ₹50, ₹100, etc.│  [ PUSH TO CANCEL]│\n");
        sb.append("  └─────────────────────────────────┴───────────────────┘\n");
        sb.append("  ┌─────────────────────────────────────────────────────┐\n");
        sb.append("  │                 ITEM  DISPENSE  CORNER              │\n");
        sb.append("  │ ┌───────────────────────────────────────────────┐   │\n");

        // Chute message
        String dispenseBin = "[  Empty  ]";
        if ("DispensingState".equals(stateName) && machine.getSelectedSlotCode() != null) {
            Slot s = inventory.getSlot(machine.getSelectedSlotCode());
            if (s != null && s.getProduct() != null) {
                dispenseBin = "* Dispensing: " + s.getProduct().getName() + " *";
            }
        }
        
        sb.append("  │ │").append(centerString(dispenseBin, 47)).append("│   │\n");
        sb.append("  │ └───────────────────────────────────────────────┘   │\n");
        sb.append("  └─────────────────────────────────────────────────────┘\n");
        sb.append("  =======================================================\n");

        return sb.toString();
    }

    private static String formatCellLine1(Inventory inventory, String code) {
        Slot slot = inventory.getSlot(code);
        if (slot == null || slot.getProduct() == null) {
            return padRight(code + ": [EMPTY]", 15);
        }
        String name = slot.getProduct().getName();
        if (name.length() > 10) {
            name = name.substring(0, 9) + "..";
        }
        return padRight(code + ": " + name, 15);
    }

    private static String formatCellLine2(Inventory inventory, String code) {
        Slot slot = inventory.getSlot(code);
        if (slot == null || slot.getProduct() == null) {
            return padRight("Price: ₹-- Q:0", 15);
        }
        return padRight("₹" + slot.getProduct().getPrice() + " Q:" + slot.getQuantity(), 15);
    }

    private static String padRight(String s, int n) {
        if (s.length() >= n) return s.substring(0, n);
        return s + " ".repeat(n - s.length());
    }

    private static String centerString(String s, int width) {
        if (s.length() >= width) return s.substring(0, width);
        int padSize = width - s.length();
        int leftPad = padSize / 2;
        int rightPad = padSize - leftPad;
        return " ".repeat(leftPad) + s + " ".repeat(rightPad);
    }

    public static void clearScreen() {
        // ANSI code clear sequence
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
