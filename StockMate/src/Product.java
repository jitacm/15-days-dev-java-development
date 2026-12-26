import java.math.BigDecimal;

public class Product {
    private final int id;
    private final String name;
    private final BigDecimal price;
    private int quantity;

    public Product(int id, String name, BigDecimal price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }
    public String getName() {
    return name;
}

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal stockValue() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public void display() {
        System.out.printf("%-6d %-24s %10d %12s %18s%n",
                id, name, quantity, price.toPlainString(), stockValue().toPlainString());
    }
}
