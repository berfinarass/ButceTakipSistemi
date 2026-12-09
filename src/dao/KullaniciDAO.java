package dao;

import model.Kullanici;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KullaniciDAO {

    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        String sql = "SELECT * FROM kullanicilar WHERE kullanici_adi = ? AND sifre = ?";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kullaniciAdi);
            ps.setString(2, sifre);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Kullanici(
                    rs.getInt("id"),
                    rs.getString("kullanici_adi"),
                    rs.getString("sifre"),
                    rs.getString("guvenlik_cevabi"),
                    rs.getDouble("aylik_limit")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean kullaniciVarMi(String kullaniciAdi) {
        String sql = "SELECT id FROM kullanicilar WHERE kullanici_adi = ?";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kullaniciAdi);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean kayitOl(String kullaniciAdi, String sifre, String guvenlikCevabi) {
        String sql = "INSERT INTO kullanicilar (kullanici_adi, sifre, guvenlik_cevabi) VALUES (?, ?, ?)";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kullaniciAdi);
            ps.setString(2, sifre);
            ps.setString(3, guvenlikCevabi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean sifreSifirla(String kullaniciAdi, String guvenlikCevabi, String yeniSifre) {
        String sql = "UPDATE kullanicilar SET sifre = ? WHERE kullanici_adi = ? AND guvenlik_cevabi = ?";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, yeniSifre);
            ps.setString(2, kullaniciAdi);
            ps.setString(3, guvenlikCevabi);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean limitGuncelle(int kullaniciId, double yeniLimit) {
        String sql = "UPDATE kullanicilar SET aylik_limit = ? WHERE id = ?";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, yeniLimit);
            ps.setInt(2, kullaniciId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}