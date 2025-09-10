package com.example.appsuckhoe.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class GiacNgu {
    private String ngayGhiNhan;
    private String thoiGianDiNgu;
    private String thoiGianThucDay;
    private int tongThoiGianNgu; // Tính theo phút

    public GiacNgu() {}

    public GiacNgu(String ngayGhiNhan, String thoiGianDiNgu, String thoiGianThucDay, int tongThoiGianNgu) {
        this.ngayGhiNhan = ngayGhiNhan;
        this.thoiGianDiNgu = thoiGianDiNgu;
        this.thoiGianThucDay = thoiGianThucDay;
        this.tongThoiGianNgu = tongThoiGianNgu;
    }

    public String getNgayGhiNhan() { return ngayGhiNhan; }
    public String getThoiGianDiNgu() { return thoiGianDiNgu; }
    public String getThoiGianThucDay() { return thoiGianThucDay; }
    public int getTongThoiGianNgu() { return tongThoiGianNgu; }

    public void setNgayGhiNhan(String ngayGhiNhan) {
        this.ngayGhiNhan = ngayGhiNhan;
    }

    public void setThoiGianDiNgu(String thoiGianDiNgu) {
        this.thoiGianDiNgu = thoiGianDiNgu;
    }

    public void setThoiGianThucDay(String thoiGianThucDay) {
        this.thoiGianThucDay = thoiGianThucDay;
    }

    public void setTongThoiGianNgu(int tongThoiGianNgu) {
        this.tongThoiGianNgu = tongThoiGianNgu;
    }

    @Exclude // Để Firebase không lưu thuộc tính này
    public String getTongThoiGianNguFormatted() {
        return String.format("%d giờ %d phút", tongThoiGianNgu / 60, tongThoiGianNgu % 60);
    }
}
