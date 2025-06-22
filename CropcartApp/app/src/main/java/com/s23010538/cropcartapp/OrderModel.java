
package com.s23010538.cropcartapp;


class Order {
    private long id;
    private String item;
    private String size;
    private String area;
    private String status;

    public Order(long id, String item, String size, String area, String status) {
        this.id = id;
        this.item = item;
        this.size = size;
        this.area = area;
        this.status = status;
    }

    // Getters and Setters
    public long getId() { return id; }
    public String getItem() { return item; }
    public String getSize() { return size; }
    public String getArea() { return area; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}