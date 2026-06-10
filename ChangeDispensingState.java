package vendingmachine;

import java.util.Map;

public class ChangeDispensingState implements VendingMachineState {

    private final int changeAmount;

    public ChangeDispensingState(int changeAmount) {
        this.changeAmount = changeAmount;
    }

    @Override
    public String selectSlot(VendingMachine machine, String code) {
        return "Dispensing change. Please wait.";
    }

    @Override
    public String insertMoney(VendingMachine machine, int denomination) {
        return "Dispensing change. Cannot accept money now.";
    }

    @Override
    public String pressCancel(VendingMachine machine) {
        return "Dispensing change. Cannot cancel.";
    }

    @Override
    public String dispense(VendingMachine machine) {
        try {
            Map<Integer, Integer> changeBreakdown = machine.getCashRegister().dispenseChange(changeAmount);
            
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<Integer, Integer> entry : changeBreakdown.entrySet()) {
                if (entry.getValue() > 0) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append("₹").append(entry.getKey()).append("x").append(entry.getValue());
                }
            }

            machine.setSelectedSlotCode(null);
            machine.changeState(new IdleState());
            return "Change dispensed: " + sb.toString() + ".";
        } catch (InsufficientChangeException e) {
            machine.setSelectedSlotCode(null);
            machine.changeState(new IdleState());
            return "Fatal: Error dispensing change: " + e.getMessage() + ". Please call administrator.";
        }
    }

    @Override
    public String enterMaintenance(VendingMachine machine) {
        return "Dispensing change.";
    }

    @Override
    public String exitMaintenance(VendingMachine machine) {
        return "Dispensing change.";
    }

    @Override
    public String getStateName() {
        return "ChangeDispensingState";
    }
}
