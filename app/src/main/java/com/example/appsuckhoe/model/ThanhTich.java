package com.example.appsuckhoe.model;

import com.google.firebase.Timestamp;
import java.io.Serializable;

public class ThanhTich implements Serializable {
    private String maThanhTich;
    private String idThuThach;
    private Timestamp ngayDatDuoc;
    private String moTaThanhTich;

    public ThanhTich() {}

    public ThanhTich(String maThanhTich, String idThuThach, Timestamp ngayDatDuoc, String moTaThanhTich) {
        this.maThanhTich = maThanhTich;
        this.idThuThach = idThuThach;
        this.ngayDatDuoc = ngayDatDuoc;
        this.moTaThanhTich = moTaThanhTich;
    }

    public String getMaThanhTich() {
        return maThanhTich;
    }

    public String getIdThuThach() {
        return idThuThach;
    }

    public Timestamp getNgayDatDuoc() {
        return ngayDatDuoc;
    }

    public String getMoTaThanhTich() {
        return moTaThanhTich;
    }
}
