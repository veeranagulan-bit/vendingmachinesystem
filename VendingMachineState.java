package vendingmachine;

/**
 * Interface representing all behaviors that depend on the operational state
 * of the Vending Machine.
 */
public interface VendingMachineState {
    String selectSlot(VendingMachine machine, String code);
    String insertMoney(VendingMachine machine, int denomination);
    String pressCancel(VendingMachine machine);
    String dispense(VendingMachine machine);
    String enterMaintenance(VendingMachine machine);
    String exitMaintenance(VendingMachine machine);
    String getStateName();
}
