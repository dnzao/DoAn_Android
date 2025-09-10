package com.example.appsuckhoe.model;

import java.util.Date;

public class FoodItem {
    private String tenMon;
    private int calo;
    private Date date;

    public FoodItem() {
        // Constructor mặc định cần cho Firestore
    }

    public FoodItem(String tenMon, int calo) {
        this.tenMon = tenMon;
        this.calo = calo;
        this.date = new Date(); // Lưu ngày hiện tại
    }

    public FoodItem(String tenMon, int calo, Date date) {
        this.tenMon = tenMon;
        this.calo = calo;
        this.date = date;
    }

    // Getter và Setter
    public String getTenMon() { return tenMon; }
    public void setTenMon(String tenMon) { this.tenMon = tenMon; }

    public int getCalo() { return calo; }
    public void setCalo(int calo) { this.calo = calo; }

    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
}


