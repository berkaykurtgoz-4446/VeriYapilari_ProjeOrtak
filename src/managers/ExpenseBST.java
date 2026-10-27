package managers;

import models.Transaction;

public class ExpenseBST {
    private BSTNode root;

    public ExpenseBST() {
        this.root = null;
    }

    public void insert(Transaction transaction) {
        root = insertRec(root, transaction);
    }

    private BSTNode insertRec(BSTNode root, Transaction transaction) {
        if (root == null) {
            return new BSTNode(transaction);
        }
        if (transaction.getAmount() < root.transaction.getAmount()) {
            root.left = insertRec(root.left, transaction);
        } else {
            root.right = insertRec(root.right, transaction);
        }
        return root;
    }

    public void filterByAmountRange(double minAmount, double maxAmount) {
        System.out.println("--- Harcama Filtresi (" + minAmount + " TL - " + maxAmount + " TL) ---");
        filterByAmountRangeRec(root, minAmount, maxAmount);
    }

    private void filterByAmountRangeRec(BSTNode root, double min, double max) {
        if (root == null) {
            return;
        }

        if (root.transaction.getAmount() > min) {
            filterByAmountRangeRec(root.left, min, max);
        }

        if (root.transaction.getAmount() >= min && root.transaction.getAmount() <= max) {
            System.out.println(root.transaction);
        }

        if (root.transaction.getAmount() < max) {
            filterByAmountRangeRec(root.right, min, max);
        }
    }
}
