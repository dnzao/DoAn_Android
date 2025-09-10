package com.example.appsuckhoe.model;

public class Exercise {
    private String tenBaiTap;
    private String loaiBaiTap;
    private String videoUrl;
    private long caloTieuThu;

    public Exercise() {}

    public Exercise(String tenBaiTap, String loaiBaiTap, String videoUrl, long caloTieuThu) {
        this.tenBaiTap = tenBaiTap;
        this.loaiBaiTap = loaiBaiTap;
        this.videoUrl = videoUrl;
        this.caloTieuThu = caloTieuThu;
    }

    public void setTenBaiTap(String tenBaiTap) {
        this.tenBaiTap = tenBaiTap;
    }

    public void setLoaiBaiTap(String loaiBaiTap) {
        this.loaiBaiTap = loaiBaiTap;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setCaloTieuThu(long caloTieuThu) {
        this.caloTieuThu = caloTieuThu;
    }

    public String getTenBaiTap() { return tenBaiTap; }
    public String getLoaiBaiTap() { return loaiBaiTap; }
    public String getVideoUrl() { return videoUrl; }
    public long getCaloTieuThu() { return caloTieuThu; }

}

