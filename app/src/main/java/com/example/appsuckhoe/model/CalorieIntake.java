package com.example.appsuckhoe.model;

public class CalorieIntake {
    private int tongCaloTieuHao;
    private String gioCapNhat;
    private int stepCount;  //

    // Constructor không tham số cho Firestore
    public CalorieIntake() {
    }

    public CalorieIntake(int tongCaloTieuHao, String thoiGianCapNhat) {
        this.tongCaloTieuHao = tongCaloTieuHao;
        this.gioCapNhat = thoiGianCapNhat;
    }

    // Constructor có tham số
    public CalorieIntake(int tongCaloTieuHao, String thoiGianCapNhat, int stepCount) {
        this.tongCaloTieuHao = tongCaloTieuHao;
        this.gioCapNhat = thoiGianCapNhat;
        this.stepCount = stepCount;
    }

    // Getter và Setter
    public int getTongCaloTieuHao() {
        return tongCaloTieuHao;
    }

    public void setTongCaloTieuHao(int tongCaloTieuHao) {
        this.tongCaloTieuHao = tongCaloTieuHao;
    }

    public String getGioCapNhat() {
        return gioCapNhat;
    }

    public void setGioCapNhat(String gioCapNhat) {
        this.gioCapNhat = gioCapNhat;
    }
    public int getStepCount() {
        return stepCount;
    }

    public void setStepCount(int stepCount) {
        this.stepCount = stepCount;
    }
}
