package model;

import java.time.LocalDate;

public class Gelir extends Islem {
    public Gelir(int id, int kullaniciId, String baslik, String kategori, double tutar, LocalDate tarih) {
        super(id, kullaniciId, baslik, kategori, tutar, tarih);
    }

    @Override
    public String getTur() {
        return "GELIR";
    }

    @Override
    public double bakiyeEtkisi() {
        return getTutar();
    }
}