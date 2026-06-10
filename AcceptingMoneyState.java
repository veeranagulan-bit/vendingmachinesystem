package vendingmachine;
import java.util.Map;

public class AcceptingMoneyState implements VendingMachineState {

    @Override
    public String selectSlot(VendingMachine machine, String code) {
        Slot slot = machine.getInventory().getSlot(code);
        if (slot == null) {
            return "Invalid slot code: " + code;
        }
        if (slot.isEmpty()) {
            return "Slot " + code + " is Out of Stock! Keeping previous selection (" 
                + (machine.getSelectedSlotCode() != null ? machine.getSelectedSlotCode() : "None") + ").";
        }

        machine.setSelectedSlotCode(code.toUpperCase());
        int price = slot.getProduct().getPrice();
        int balance = machine.getInsertedBalance();

        if (balance >= price) {
            int changeNeeded = balance - price;
            try {
                // Test commit of inserted cash to verify change making
                commitSessionCashTemporarily(machine);
                machine.getCashRegister().calculateChange(changeNeeded);
                revertSessionCashTemporarily(machine);
                
                return "Selected " + slot.getProduct().getName() + " (₹" + price + "). Balance: ₹" + balance + ". Ready to dispense!";
            } catch (InsufficientChangeException e) {
                revertSessionCashTemporarily(machine);
                return "Selected " + slot.getProduct().getName() + " (₹" + price + "). Exact change cannot be made. Please insert exact amount or cancel.";
            }
        } else {
            return "Selected " + slot.getProduct().getName() + ". Price: ₹" + price + ". Balance: ₹" + balance + ". Need ₹" + (price - balance) + " more.";
        }
    }

    @Override
    public String insertMoney(VendingMachine machine, int denomination) {
        if (!machine.getCashRegister().isSupportedDenomination(denomination)) {
            return "Unsupported denomination: ₹" + denomination;
        }

        machine.addInsertedCash(denomination, 1);
        int balance = machine.getInsertedBalance();
        String selected = machine.getSelectedSlotCode();

        if (selected != null) {
            Slot slot = machine.getInventory().getSlot(selected);
            int price = slot.getProduct().getPrice();
            if (balance >= price) {
                int changeNeeded = balance - price;
                try {
                    commitSessionCashTemporarily(machine);
                    machine.getCashRegister().calculateChange(changeNeeded);
                    revertSessionCashTemporarily(machine);
                    
                    return "Accepted ₹" + denomination + ". Total Balance: ₹" + balance + ". Ready to dispense!";
                } catch (InsufficientChangeException e) {
                    revertSessionCashTemporarily(machine);
                    return "Accepted ₹" + denomination + ". Total Balance: ₹" + balance + ". WARNING: Exact change cannot be made. Try adding exact money.";
                }
            } else {
                return "Accepted ₹" + denomination + ". Total Balance: ₹" + balance + ". Need ₹" + (price - balance) + " more.";
            }
        }
        return "Accepted ₹" + denomination + ". Total Balance: ₹" + balance + ". Please select an item.";
    }

    @Override
    public String pressCancel(VendingMachine machine) {
        Map<Integer, Integer> refund = machine.getInsertedCash();
        StringBuilder refundDetails = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : refund.entrySet()) {
            if (entry.getValue() > 0) {
                if (refundDetails.length() > 0) refundDetails.append(", ");
                refundDetails.append("₹").append(entry.getKey()).append("x").append(entry.getValue());
            }
        }

        machine.clearInsertedCash();
        machine.setSelectedSlotCode(null);
        machine.changeState(new IdleState());

        return "Transaction cancelled. Refunded: " + (refundDetails.length() > 0 ? refundDetails.toString() : "₹0");
    }

    @Override
    public String dispense(VendingMachine machine) {
        String code = machine.getSelectedSlotCode();
        if (code == null) {
            return "Please select an item slot.";
        }

        Slot slot = machine.getInventory().getSlot(code);
        int price = slot.getProduct().getPrice();
        int balance = machine.getInsertedBalance();

        if (balance < price) {
            return "Insufficient funds. Need ₹" + (price - balance) + " more.";
        }

        int changeNeeded = balance - price;
        try {
            // Commit session cash permanently to the Cash Register
            commitSessionCashPermanently(machine);
            
            // Perform change-making validation check
            machine.getCashRegister().calculateChange(changeNeeded);
            
            // Transition to DispensingState
            machine.changeState(new DispensingState(changeNeeded));
            
            // Clear current inserted balance tracking
            machine.clearInsertedCash();
            
            return machine.dispense();
        } catch (InsufficientChangeException e) {
            // Revert session cash from register
            revertSessionCashPermanently(machine);
            return "Cannot purchase: " + e.getMessage() + " Press Cancel to receive your refund.";
        }
    }

    @Override
    public String enterMaintenance(VendingMachine machine) {
        return "Cannot enter maintenance while a transaction is active. Cancel or complete the purchase first.";
    }

    @Override
    public String exitMaintenance(VendingMachine machine) {
        return "Already in operational mode.";
    }

    @Override
    public String getStateName() {
        return "AcceptingMoneyState";
    }

    // Helper methods for session cash manipulation
    private void commitSessionCashTemporarily(VendingMachine machine) {
        for (Map.Entry<Integer, Integer> entry : machine.getInsertedCash().entrySet()) {
            machine.getCashRegister().addCash(entry.getKey(), entry.getValue());
        }
    }

    private void revertSessionCashTemporarily(VendingMachine machine) {
        for (Map.Entry<Integer, Integer> entry : machine.getInsertedCash().entrySet()) {
            machine.getCashRegister().removeCash(entry.getKey(), entry.getValue());
        }
    }

    private void commitSessionCashPermanently(VendingMachine machine) {
        // Commits current session cash directly to register inventory
        for (Map.Entry<Integer, Integer> entry : machine.getInsertedCash().entrySet()) {
            machine.getCashRegister().addCash(entry.getKey(), entry.getValue());
        }
    }

    private void revertSessionCashPermanently(VendingMachine machine) {
        // Removes cash in case check fails at the very last second
        for (Map.Entry<Integer, Integer> entry : machine.getInsertedCash().entrySet()) {
            try {
                machine.getCashRegister().removeCash(entry.getKey(), entry.getValue());
            } catch (Exception ignored) {}
        }
    }
}
