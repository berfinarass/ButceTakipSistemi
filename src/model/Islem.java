package model;

import java.time.LocalDate;

public abstract class Islem implements Raporlanabilir {
    private int id;
    private int kullaniciId;
    private String baslik;
    private String kategori;
    private double tutar;
    private LocalDate tarih;

    public Islem(int id, int kullaniciId, String baslik, String kategori, double tutar, LocalDate tarih) {
        this.id = id;
        this.kullaniciId = kullaniciId;
        this.baslik = baslik;
        this.kategori = kategori;
        this.tutar = tutar;
        this.tarih = tarih;
    }

    public abstract String getTur();
    public abstract double bakiyeEtkisi();

    @Override
    public String raporSatiriOlustur() {
        return String.format("[%s] %-7s | %-14s | %-22s | %10.2f TL",
                tarih, getTur(), kategori, baslik, tutar);
    }

    public int getId() { return id; }
    public int getKullaniciId() { return kullaniciId; }
    public String getBaslik() { return baslik; }
    public String getKategori() { return kategori; }
    public double getTutar() { return tutar; }
    public LocalDate getTarih() { return tarih; }
}