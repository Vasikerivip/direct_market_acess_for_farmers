package com.example.capstone_project_2025;

public class Product {
    private String id;
    private String name;
    private double price;
    private int quantity;
    private String imageUrl;
    private String farmerId;

    public Product() { }

    public Product(String id, String name, double price, int quantity, String imageUrl, String farmerId) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.farmerId = farmerId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImageUrl() { return imageUrl; }
    public String getFarmerId() { return farmerId; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setFarmerId(String farmerId) { this.farmerId = farmerId; }
}
