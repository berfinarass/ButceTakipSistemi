package dao;

import model.Gelir;
import model.Gider;
import model.Islem;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class IslemDAO {

    public boolean islemEkle(Islem islem) {
        String sql = "INSERT INTO islemler (kullanici_id, baslik, kategori, tutar, tur, tarih) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, islem.getKullaniciId());
            ps.setString(2, islem.getBaslik());
            ps.setString(3, islem.getKategori());
            ps.setDouble(4, islem.getTutar());
            ps.setString(5, islem.getTur());
            ps.setDate(6, Date.valueOf(islem.getTarih()));

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Islem> islemleriGetir(int kullaniciId) {
        List<Islem> liste = new ArrayList<>();
        String sql = "SELECT * FROM islemler WHERE kullanici_id = ? ORDER BY tarih DESC, id DESC";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, kullaniciId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String baslik = rs.getString("baslik");
                String kategori = rs.getString("kategori");
                double tutar = rs.getDouble("tutar");
                String tur = rs.getString("tur");
                LocalDate tarih = rs.getDate("tarih").toLocalDate();

                if ("GELIR".equals(tur)) {
                    liste.add(new Gelir(id, kullaniciId, baslik, kategori, tutar, tarih));
                } else {
                    liste.add(new Gider(id, kullaniciId, baslik, kategori, tutar, tarih));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    public boolean islemGuncelle(Islem islem) {
        String sql = "UPDATE islemler SET baslik = ?, kategori = ?, tutar = ?, tur = ?, tarih = ? WHERE id = ?";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, islem.getBaslik());
            ps.setString(2, islem.getKategori());
            ps.setDouble(3, islem.getTutar());
            ps.setString(4, islem.getTur());
            ps.setDate(5, Date.valueOf(islem.getTarih()));
            ps.setInt(6, islem.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean islemSil(int islemId) {
        String sql = "DELETE FROM islemler WHERE id = ?";

        try (Connection conn = VeritabaniBaglantisi.baglan();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, islemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}