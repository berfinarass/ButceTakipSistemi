package ui;

import dao.KullaniciDAO;
import model.Kullanici;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GirisEkrani extends JFrame {
    private JTextField txtKullaniciAdi;
    private JPasswordField txtSifre;
    private KullaniciDAO kullaniciDAO = new KullaniciDAO();

    public GirisEkrani() {
        setTitle("BütçeTakip Pro - Kullanıcı Girişi");
        setSize(700, 410);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // Sol Karşılama Alanı
        JPanel solPanel = Tema.karsilamaPaneliOlustur(
                "Kişisel Finansınızı Akıllıca Yönetin",
                "• Gelir ve giderlerinizi kategorilere ayırın<br><br>" +
                "• Aylık harcama limitinizi canlı takip edin<br><br>" +
                "• Hesap hareketlerinizi tek tıkla raporlayın"
        );

        // Sağ Form Alanı
        JPanel sagPanel = new JPanel();
        sagPanel.setLayout(new BoxLayout(sagPanel, BoxLayout.Y_AXIS));
        sagPanel.setBackground(Tema.KART_BEYAZ);
        sagPanel.setBorder(new EmptyBorder(30, 32, 25, 32));

        JLabel lblBaslik = new JLabel("Hesaba Giriş Yap");
        lblBaslik.setFont(Tema.FONT_BASLIK);
        lblBaslik.setForeground(Tema.YAZI_KOYU);
        lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKul = new JLabel("Kullanıcı Adı");
        lblKul.setFont(Tema.FONT_KALIN);
        lblKul.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtKullaniciAdi = new JTextField();
        Tema.stilInput(txtKullaniciAdi);
        txtKullaniciAdi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtKullaniciAdi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSif = new JLabel("Şifre");
        lblSif.setFont(Tema.FONT_KALIN);
        lblSif.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSifre = new JPasswordField();
        Tema.stilInput(txtSifre);
        txtSifre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtSifre.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Şifreyi Göster ve Şifremi Unuttum Satırı
        JPanel secenekSatiri = new JPanel(new BorderLayout());
        secenekSatiri.setBackground(Tema.KART_BEYAZ);
        secenekSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        secenekSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkSifreyiGoster = new JCheckBox("Şifreyi Göster");
        chkSifreyiGoster.setBackground(Tema.KART_BEYAZ);
        chkSifreyiGoster.setFont(Tema.FONT_KUCUK);

        JButton btnSifremiUnuttum = new JButton("Şifremi Unuttum?");
        btnSifremiUnuttum.setFont(Tema.FONT_KUCUK);
        btnSifremiUnuttum.setForeground(Tema.MAVI_ANA);
        btnSifremiUnuttum.setBorderPainted(false);
        btnSifremiUnuttum.setContentAreaFilled(false);
        btnSifremiUnuttum.setCursor(new Cursor(Cursor.HAND_CURSOR));

        secenekSatiri.add(chkSifreyiGoster, BorderLayout.WEST);
        secenekSatiri.add(btnSifremiUnuttum, BorderLayout.EAST);

        JPanel butonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        butonPanel.setBackground(Tema.KART_BEYAZ);
        butonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        butonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnGiris = new JButton("Giriş Yap");
        Tema.stilButon(btnGiris, Tema.MAVI_ANA, Color.WHITE);

        JButton btnKayitOl = new JButton("Kayıt Ol");
        Tema.stilButon(btnKayitOl, Tema.GRI_IKINCIL, Color.WHITE);

        butonPanel.add(btnGiris);
        butonPanel.add(btnKayitOl);

        sagPanel.add(lblBaslik);
        sagPanel.add(Box.createVerticalStrut(20));
        sagPanel.add(lblKul);
        sagPanel.add(Box.createVerticalStrut(5));
        sagPanel.add(txtKullaniciAdi);
        sagPanel.add(Box.createVerticalStrut(12));
        sagPanel.add(lblSif);
        sagPanel.add(Box.createVerticalStrut(5));
        sagPanel.add(txtSifre);
        sagPanel.add(Box.createVerticalStrut(6));
        sagPanel.add(secenekSatiri);
        sagPanel.add(Box.createVerticalStrut(18));
        sagPanel.add(butonPanel);

        add(solPanel);
        add(sagPanel);

        // Olaylar
        chkSifreyiGoster.addActionListener(e -> {
            txtSifre.setEchoChar(chkSifreyiGoster.isSelected() ? (char) 0 : '\u2022');
        });

        btnGiris.addActionListener(e -> girisKontrol());

        btnKayitOl.addActionListener(e -> {
            new KayitEkrani().setVisible(true);
            this.dispose();
        });

        btnSifremiUnuttum.addActionListener(e -> {
            new SifreSifirlaEkrani().setVisible(true);
            this.dispose();
        });

        getRootPane().setDefaultButton(btnGiris);
    }

    private void girisKontrol() {
        String kullaniciAdi = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword());

        if (kullaniciAdi.isEmpty() || sifre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen kullanıcı adı ve şifre girin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Kullanici girisYapan = kullaniciDAO.girisYap(kullaniciAdi, sifre);

        if (girisYapan != null) {
            new AnaEkran(girisYapan).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Hatalı kullanıcı adı veya şifre!", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        Tema.uygula();
        SwingUtilities.invokeLater(() -> {
            new GirisEkrani().setVisible(true);
        });
    }
}