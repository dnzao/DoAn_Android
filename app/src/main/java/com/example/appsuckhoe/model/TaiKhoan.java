package com.example.appsuckhoe.model;

public class TaiKhoan {
    public String email, matKhau, ngayTao;

    public TaiKhoan() {}  // Constructor mặc định

    public TaiKhoan(String email, String matKhau, String ngayTao) {
        this.email = email;
        this.matKhau = matKhau;
        this.ngayTao = ngayTao;
    }
}
