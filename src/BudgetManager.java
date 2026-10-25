package com.mycompany.budgetmanagementsystem;

import java.util.HashMap;
import java.util.Map;

public class BudgetManager {
    private Map<String, Double> categoryTotals;
    private Map<String, Double> categoryLimits;
    private ExpenseBST bst;

    public BudgetManager() {
        this.categoryTotals = new HashMap<>();
        this.categoryLimits = new HashMap<>();
        this.bst = new ExpenseBST();
    }

    public void setBudgetLimit(String category, double limit) {
        categoryLimits.put(category, limit);
    }

    public void addExpense(String category, double amount, String description) {
        Transaction tx = new Transaction(category, amount, description);
        
        bst.insert(tx);

        double currentTotal = categoryTotals.getOrDefault(category, 0.0);
        double newTotal = currentTotal + amount;
        categoryTotals.put(category, newTotal);

        System.out.println("Harcama eklendi: " + tx);

        if (categoryLimits.containsKey(category)) {
            double limit = categoryLimits.get(category);
            if (newTotal > limit) {
                System.err.println("UYARI: [" + category + "] kategorisi için bütçe limiti aşıldı! (Harcanan: " 
                        + newTotal + " TL / Limit: " + limit + " TL)");
            }
        }
    }

    public void filterExpensesByAmount(double min, double max) {
        bst.filterByAmountRange(min, max);
    }
}
