package com.pv.expense.model;

public class Category {
    private String id;    // e.g. "food"
    private String name;  // e.g. "Hrana"

    public Category() {}
    public Category(String id, String name) { this.id = id; this.name = name; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
