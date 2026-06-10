package vendingmachine;

public class IdleState implements VendingMachineState {

    @Override
    public String selectSlot(VendingMachine machine, String code) {
        Slot slot = machine.getInventory().getSlot(code);
        if (slot == null) {
            return "Invalid slot code: " + code;
        }
        if (slot.isEmpty()) {
            String name = (slot.getProduct() != null) ? slot.getProduct().getName() : "Empty";
            return "Slot " + code + " (" + name + ") is Out of Stock!";
        }

        machine.setSelectedSlotCode(code.toUpperCase());
        machine.changeState(new AcceptingMoneyState());
        return "Selected " + slot.getProduct().getName() + ". Price: ₹" + slot.getProduct().getPrice() + ". Please insert money.";
    }

    @Override
    public String insertMoney(VendingMachine machine, int denomination) {
        if (!machine.getCashRegister().isSupportedDenomination(denomination)) {
            return "Unsupported denomination: ₹" + denomination;
        }
        
        machine.addInsertedCash(denomination, 1);
        machine.changeState(new AcceptingMoneyState());
        return "Accepted ₹" + denomination + ". Total Balance: ₹" + machine.getInsertedBalance() + ".";
    }

    @Override
    public String pressCancel(VendingMachine machine) {
        return "Nothing to cancel.";
    }

    @Override
    public String dispense(VendingMachine machine) {
        return "Please select an item and insert money first.";
    }

    @Override
    public String enterMaintenance(VendingMachine machine) {
        machine.changeState(new MaintenanceState());
        return "Entered Maintenance Mode.";
    }

    @Override
    public String exitMaintenance(VendingMachine machine) {
        return "Already in operational mode.";
    }

    @Override
    public String getStateName() {
        return "IdleState";
    }
}
