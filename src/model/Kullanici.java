package model;

public class Kullanici {
    private int id;
    private String kullaniciAdi;
    private String sifre;
    private String guvenlikCevabi;
    private double aylikLimit;

    public Kullanici(int id, String kullaniciAdi, String sifre, String guvenlikCevabi, double aylikLimit) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifre = sifre;
        this.guvenlikCevabi = guvenlikCevabi;
        this.aylikLimit = aylikLimit;
    }

    public Kullanici(int id, String kullaniciAdi, String sifre) {
        this(id, kullaniciAdi, sifre, "bolu", 5000.00);
    }

    public int getId() { return id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getSifre() { return sifre; }
    public String getGuvenlikCevabi() { return guvenlikCevabi; }
    public double getAylikLimit() { return aylikLimit; }
    public void setAylikLimit(double aylikLimit) { this.aylikLimit = aylikLimit; }
}