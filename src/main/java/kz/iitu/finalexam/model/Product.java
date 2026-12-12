package kz.iitu.finalexam.model;

public class Product {
    private String name;
    private int stock;
    private double price;
    private String imagePath;

    public Product(String name, int stock, double price, String imagePath) {
        this.name = name;
        this.stock = stock;
        this.price = price;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public int getStock() {
        return stock;
    }

    public double getPrice() {
        return price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}
