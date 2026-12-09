package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Tema {
    public static final Color ARKA_PLAN = new Color(244, 246, 249);
    public static final Color KART_BEYAZ = Color.WHITE;
    public static final Color MAVI_ANA = new Color(37, 99, 235);
    public static final Color MAVI_KOYU = new Color(30, 58, 138);
    public static final Color YESIL_GELIR = new Color(22, 163, 74);
    public static final Color KIRMIZI_GIDER = new Color(220, 38, 38);
    public static final Color TURUNCU_UYARI = new Color(217, 119, 6);
    public static final Color GRI_IKINCIL = new Color(100, 116, 139);
    public static final Color YAZI_KOYU = new Color(30, 41, 59);
    public static final Color KENARLIK = new Color(226, 232, 240);

    public static final Font FONT_BASLIK = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_ALT_BASLIK = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_KALIN = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_KUCUK = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_KART_TUTAR = new Font("Segoe UI", Font.BOLD, 18);

    public static void uygula() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            UIManager.put("control", ARKA_PLAN);
            UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void stilButon(JButton btn, Color arkaPlan, Color yaziRengi) {
        btn.setBackground(arkaPlan);
        btn.setForeground(yaziRengi);
        btn.setFont(FONT_KALIN);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
    }

    public static void stilInput(JTextField txt) {
        txt.setFont(FONT_NORMAL);
        txt.setPreferredSize(new Dimension(110, 34));
    }

    // İki bölmeli giriş/kayıt ekranları için sol karşılama paneli üretir
    public static JPanel karsilamaPaneliOlustur(String baslik, String aciklama) {
        JPanel solPanel = new JPanel();
        solPanel.setLayout(new BoxLayout(solPanel, BoxLayout.Y_AXIS));
        solPanel.setBackground(MAVI_ANA);
        solPanel.setBorder(new EmptyBorder(35, 30, 35, 30));

        JLabel lblLogo = new JLabel("BütçeTakip Pro");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAlt = new JLabel("<html><body style='width:210px'>" + baslik + "</body></html>");
        lblAlt.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblAlt.setForeground(new Color(219, 234, 254));
        lblAlt.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDetay = new JLabel("<html><body style='width:210px'>" + aciklama + "</body></html>");
        lblDetay.setFont(FONT_NORMAL);
        lblDetay.setForeground(new Color(239, 246, 255));
        lblDetay.setAlignmentX(Component.LEFT_ALIGNMENT);

        solPanel.add(lblLogo);
        solPanel.add(Box.createVerticalStrut(18));
        solPanel.add(lblAlt);
        solPanel.add(Box.createVerticalStrut(12));
        solPanel.add(lblDetay);
        solPanel.add(Box.createVerticalGlue());

        return solPanel;
    }
}