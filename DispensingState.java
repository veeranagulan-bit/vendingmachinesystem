package vendingmachine;

public class DispensingState implements VendingMachineState {

    private final int changeNeeded;

    public DispensingState(int changeNeeded) {
        this.changeNeeded = changeNeeded;
    }

    @Override
    public String selectSlot(VendingMachine machine, String code) {
        return "Dispensing in progress. Please wait.";
    }

    @Override
    public String insertMoney(VendingMachine machine, int denomination) {
        return "Dispensing in progress. Cannot accept money now.";
    }

    @Override
    public String pressCancel(VendingMachine machine) {
        return "Cannot cancel. Dispensing in progress.";
    }

    @Override
    public String dispense(VendingMachine machine) {
        String code = machine.getSelectedSlotCode();
        Slot slot = machine.getInventory().getSlot(code);
        
        // Decrement item inventory
        slot.decrement();
        
        String productName = slot.getProduct().getName();
        int price = slot.getProduct().getPrice();

        // Record sale in history
        machine.recordSale(productName, price);

        if (changeNeeded > 0) {
            // Transition to change dispensing state
            machine.changeState(new ChangeDispensingState(changeNeeded));
            return "Dispensed " + productName + "! Change due: ₹" + changeNeeded + ". Press Confirm to get change.";
        } else {
            // Clear slot selection and transition back to idle
            machine.setSelectedSlotCode(null);
            machine.changeState(new IdleState());
            return "Dispensed " + productName + "! Thank you for your purchase.";
        }
    }

    @Override
    public String enterMaintenance(VendingMachine machine) {
        return "Dispensing in progress.";
    }

    @Override
    public String exitMaintenance(VendingMachine machine) {
        return "Dispensing in progress.";
    }

    @Override
    public String getStateName() {
        return "DispensingState";
    }
}
