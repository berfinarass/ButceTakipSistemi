package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class VeritabaniBaglantisi {
    private static final String URL = "jdbc:mysql://localhost:3306/butce_takip";
    private static final String KULLANICI = "root";
    private static final String SIFRE = "sql sifresi"; 

    public static Connection baglan() {
        try {
            return DriverManager.getConnection(URL, KULLANICI, SIFRE);
        } catch (SQLException e) {
            System.out.println("Veritabanı bağlantı hatası: " + e.getMessage());
            return null;
        }
    }
}
