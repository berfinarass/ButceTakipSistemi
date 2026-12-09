package model;

import java.time.LocalDate;

public class Gider extends Islem {
    public Gider(int id, int kullaniciId, String baslik, String kategori, double tutar, LocalDate tarih) {
        super(id, kullaniciId, baslik, kategori, tutar, tarih);
    }

    @Override
    public String getTur() {
        return "GIDER";
    }

    @Override
    public double bakiyeEtkisi() {
        return -getTutar();
    }
}