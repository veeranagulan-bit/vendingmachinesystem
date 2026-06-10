package vendingmachine;

public class MaintenanceState implements VendingMachineState {

    @Override
    public String selectSlot(VendingMachine machine, String code) {
        return "In Maintenance Mode. Use admin options to configure/stock slots.";
    }

    @Override
    public String insertMoney(VendingMachine machine, int denomination) {
        return "In Maintenance Mode. Cash acceptor is disabled.";
    }

    @Override
    public String pressCancel(VendingMachine machine) {
        return "In Maintenance Mode.";
    }

    @Override
    public String dispense(VendingMachine machine) {
        return "In Maintenance Mode.";
    }

    @Override
    public String enterMaintenance(VendingMachine machine) {
        return "Already in Maintenance Mode.";
    }

    @Override
    public String exitMaintenance(VendingMachine machine) {
        machine.changeState(new IdleState());
        return "Exited Maintenance Mode. Vending Machine operational.";
    }

    @Override
    public String getStateName() {
        return "MaintenanceState";
    }
}
