package com.jewelryshop.app.models;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private int userId;
    private String address;
    private String phone;
    private double totalAmount;
    private String status;
    private String dateTime;
    private List<OrderItem> orderItems;

    public Order() {
        this.orderItems = new ArrayList<>();
    }

    public Order(int id, int userId, String address, String phone,
                 double totalAmount, String status, String dateTime) {
        this.id = id;
        this.userId = userId;
        this.address = address;
        this.phone = phone;
        this.totalAmount = totalAmount;
        this.status = status;
        this.dateTime = dateTime;
        this.orderItems = new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> orderItems) { this.orderItems = orderItems; }

    // Inner class for order items
    public static class OrderItem {
        private int id;
        private int orderId;
        private int productId;
        private String productName;
        private int quantity;
        private double price;

        public OrderItem() {}

        public OrderItem(int orderId, int productId, String productName,
                         int quantity, double price) {
            this.orderId = orderId;
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }

        public OrderItem(int id, int orderId, int productId, String productName,
                         int quantity, double price) {
            this.id = id;
            this.orderId = orderId;
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }

        public double getItemTotal() {
            return price * quantity;
        }

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public int getOrderId() { return orderId; }
        public void setOrderId(int orderId) { this.orderId = orderId; }

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }
}
