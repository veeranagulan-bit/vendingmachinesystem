package vendingmachine;

/**
 * Represents a physical slot in the vending machine holding inventory of a product.
 */
public class Slot {
    private final String code;
    private final int capacity;
    private Product product;
    private int quantity;

    public Slot(String code, int capacity) {
        this.code = code.toUpperCase();
        this.capacity = capacity;
        this.product = null;
        this.quantity = 0;
    }

    public void assignProduct(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.min(quantity, this.capacity);
    }

    public void restock(int qty) {
        if (this.product == null) {
            throw new IllegalStateException("Cannot restock slot " + code + " without a product assigned.");
        }
        if (qty < 0) {
            throw new IllegalArgumentException("Quantity to restock must be positive.");
        }
        this.quantity = Math.min(this.quantity + qty, this.capacity);
    }

    public void decrement() {
        if (this.quantity > 0) {
            this.quantity--;
        } else {
            throw new IllegalStateException("Slot " + code + " is already empty!");
        }
    }

    public boolean isEmpty() {
        return this.quantity == 0;
    }

    public void clear() {
        this.product = null;
        this.quantity = 0;
    }

    public String getCode() {
        return code;
    }

    public int getCapacity() {
        return capacity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        String prodStr = (product != null) ? product.getName() + " [₹" + product.getPrice() + "]" : "EMPTY";
        return "Slot " + code + ": " + prodStr + " (Qty: " + quantity + "/" + capacity + ")";
    }
}
