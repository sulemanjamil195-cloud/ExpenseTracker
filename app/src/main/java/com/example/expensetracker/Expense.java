package com.example.expensetracker;

import com.google.firebase.firestore.Exclude;

// Model class: one expense record (Lab 1 & 2)
public class Expense {
    private String id;        // Firestore document id (not stored inside the document)
    private String title;
    private double amount;
    private String category;
    private String date;      // format: yyyy-MM-dd
    private String note;
    private String userId;    // who owns this expense

    // Empty constructor (Firestore needs this)
    public Expense() {
    }

    public Expense(String title, double amount, String category,
                   String date, String note, String userId) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.note = note;
        this.userId = userId;
    }

    @Exclude
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
}
