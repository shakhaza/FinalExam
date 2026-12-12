package kz.iitu.finalexam.model;

public class CartItem {
    private Product product;
    private String size;
    private int amount;

    public CartItem(Product product, String size, int amount) {
        this.product = product;
        this.size = size;
        this.amount = amount;
    }

    public Product getProduct() {
        return product;
    }

    public String getSize() {
        return size;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}
