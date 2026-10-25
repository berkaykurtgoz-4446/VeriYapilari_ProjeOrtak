package com.mycompany.budgetmanagementsystem;

public class BudgetManagementSystem {

    public static void main(String[] args) {
        BudgetManager manager = new BudgetManager();

        // Bütçe limitleri tanımlama
        manager.setBudgetLimit("Market", 1500.00);
        manager.setBudgetLimit("Ulaşım", 500.00);

        // Harcamalar ekleme
        manager.addExpense("Market", 500.00, "Haftalık Alışveriş");
        manager.addExpense("Ulaşım", 200.00, "Aylık Kart");
        manager.addExpense("Market", 1100.00, "Süpermarket"); // Limit aşım uyarısı tetiklenecek

        System.out.println("\n-------------------------------------------");

        // BST üzerinde Inorder gezinti ile tutar aralığı filtreleme (150 TL - 1200 TL)
        manager.filterExpensesByAmount(150.0, 1200.0);
    }
}
