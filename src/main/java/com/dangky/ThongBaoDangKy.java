package com.dangky;

import com.google.gson.Gson;

import java.util.UUID;

public class ThongBaoDangKy {
    private static final Gson GSON = new Gson();

    private String maThongBao;
    private String maSinhVien;
    private String maMon;
    private int soTinChi;

    public ThongBaoDangKy() {
    }

    public ThongBaoDangKy(String maSinhVien, String maMon, int soTinChi) {
        this.maThongBao = UUID.randomUUID().toString();
        this.maSinhVien = maSinhVien;
        this.maMon = maMon;
        this.soTinChi = soTinChi;
    }

    public String getMaThongBao() {
        return maThongBao;
    }

    public String getMaSinhVien() {
        return maSinhVien;
    }

    public String getMaMon() {
        return maMon;
    }

    public int getSoTinChi() {
        return soTinChi;
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static ThongBaoDangKy fromJson(String json) {
        return GSON.fromJson(json, ThongBaoDangKy.class);
    }

    @Override
    public String toString() {
        return String.format("[ID=%s] SV=%s | Mon=%s | TinChi=%d",
                maThongBao, maSinhVien, maMon, soTinChi);
    }
}
