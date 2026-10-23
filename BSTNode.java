package com.mycompany.budgetmanagementsystem;

public class BSTNode {
    Transaction transaction;
    BSTNode left;
    BSTNode right;

    public BSTNode(Transaction transaction) {
        this.transaction = transaction;
        this.left = null;
        this.right = null;
    }
}
