package com.example.appsuckhoe.model;

public class Muctieu {
    private double canNangMongMuon;
    private double caloTieuThu;
    private double caloNapVao;
    private int thoiHan;

    public Muctieu() {}

    public Muctieu(double canNangMongMuon, double caloTieuThu, double caloNapVao, int thoiHan) {
        this.canNangMongMuon = canNangMongMuon;
        this.caloTieuThu = caloTieuThu;
        this.caloNapVao = caloNapVao;
        this.thoiHan = thoiHan;
    }

    public int getThoiHan() {
        return thoiHan;
    }

    public void setThoiHan(int thoiHan) {
        this.thoiHan = thoiHan;
    }

    public double getCanNangMongMuon() { return canNangMongMuon; }
    public void setCanNangMongMuon(double canNangMongMuon) { this.canNangMongMuon = canNangMongMuon; }

    public double getCaloTieuThu() { return caloTieuThu; }
    public void setCaloTieuThu(double caloTieuThu) { this.caloTieuThu = caloTieuThu; }

    public double getCaloNapVao() { return caloNapVao; }
    public void setCaloNapVao(double caloNapVao) { this.caloNapVao = caloNapVao; }
}
