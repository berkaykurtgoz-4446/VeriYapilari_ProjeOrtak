package com.mycompany.budgetmanagementsystem;

public class Transaction {
    private String category;
    private double amount;
    private String description;

    public Transaction(String category, double amount, String description) {
        this.category = category;
        this.amount = amount;
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "[" + category + "] " + description + " - Tutar: " + amount + " TL";
    }
}
