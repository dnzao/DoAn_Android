package com.example.appsuckhoe.model;

public class NguoiDung {
    private String userId;
    private String hoTen;
    private int tuoi;
    private String gioiTinh;
    private double chieuCao;
    private double canNang;
    private String benhLyNen;
    private String diUngThucPham;
    private String loiSong;

    public NguoiDung() {}

    public NguoiDung(String userId, String hoTen, int tuoi, String gioiTinh, double chieuCao, double canNang, String benhLyNen, String diUngThucPham, String loiSong) {
        this.userId = userId;
        this.hoTen = hoTen;
        this.tuoi = tuoi;
        this.gioiTinh = gioiTinh;
        this.chieuCao = chieuCao;
        this.canNang = canNang;
        this.benhLyNen = benhLyNen;
        this.diUngThucPham = diUngThucPham;
        this.loiSong = loiSong;
    }

    public String getHoTen() { return hoTen; }
    public int getTuoi() { return tuoi; }
    public String getGioiTinh() { return gioiTinh; }
    public double getChieuCao() { return chieuCao; }
    public double getCanNang() { return canNang; }
    public String getBenhLyNen() { return benhLyNen; }
    public String getDiUngThucPham() { return diUngThucPham; }
    public String getLoiSong() { return loiSong; }
}
