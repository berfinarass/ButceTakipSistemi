package ui;

import dao.KullaniciDAO;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class SifreSifirlaEkrani extends JFrame {
    private JTextField txtKullaniciAdi, txtGuvenlikCevabi;
    private JPasswordField txtYeniSifre;
    private KullaniciDAO kullaniciDAO = new KullaniciDAO();

    public SifreSifirlaEkrani() {
        setTitle("Şifre Sıfırlama");
        setSize(420, 410);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.ARKA_PLAN);
        setLayout(new GridBagLayout());

        JPanel kart = new JPanel();
        kart.setLayout(new BoxLayout(kart, BoxLayout.Y_AXIS));
        kart.setBackground(Tema.KART_BEYAZ);
        kart.setBorder(new CompoundBorder(
                new LineBorder(Tema.KENARLIK, 1, true),
                new EmptyBorder(25, 30, 25, 30)
        ));

        JLabel lblBaslik = new JLabel("Şifremi Sıfırla");
        lblBaslik.setFont(Tema.FONT_BASLIK);
        lblBaslik.setForeground(Tema.YAZI_KOYU);
        lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtKullaniciAdi = new JTextField();
        txtGuvenlikCevabi = new JTextField();
        txtYeniSifre = new JPasswordField();

        Tema.stilInput(txtKullaniciAdi);
        Tema.stilInput(txtGuvenlikCevabi);
        Tema.stilInput(txtYeniSifre);

        txtKullaniciAdi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        txtGuvenlikCevabi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        txtYeniSifre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        txtKullaniciAdi.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtGuvenlikCevabi.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtYeniSifre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkGoster = new JCheckBox("Yeni Şifreyi Göster");
        chkGoster.setBackground(Tema.KART_BEYAZ);
        chkGoster.setFont(Tema.FONT_KUCUK);
        chkGoster.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel butonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        butonPanel.setBackground(Tema.KART_BEYAZ);
        butonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        butonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnSifirla = new JButton("Şifreyi Güncelle");
        Tema.stilButon(btnSifirla, Tema.MAVI_ANA, Color.WHITE);

        JButton btnGeri = new JButton("Girişe Dön");
        Tema.stilButon(btnGeri, Tema.GRI_IKINCIL, Color.WHITE);

        butonPanel.add(btnSifirla);
        butonPanel.add(btnGeri);

        kart.add(lblBaslik);
        kart.add(Box.createVerticalStrut(15));
        kart.add(etiket("Kullanıcı Adı"));
        kart.add(txtKullaniciAdi);
        kart.add(Box.createVerticalStrut(10));
        kart.add(etiket("Güvenlik Kelimesi"));
        kart.add(txtGuvenlikCevabi);
        kart.add(Box.createVerticalStrut(10));
        kart.add(etiket("Yeni Şifre (En az 4 karakter)"));
        kart.add(txtYeniSifre);
        kart.add(Box.createVerticalStrut(6));
        kart.add(chkGoster);
        kart.add(Box.createVerticalStrut(16));
        kart.add(butonPanel);

        add(kart);

        chkGoster.addActionListener(e -> {
            txtYeniSifre.setEchoChar(chkGoster.isSelected() ? (char) 0 : '\u2022');
        });

        btnSifirla.addActionListener(e -> {
            String kul = txtKullaniciAdi.getText().trim();
            String guv = txtGuvenlikCevabi.getText().trim();
            String yeniSifre = new String(txtYeniSifre.getPassword());

            if (kul.isEmpty() || guv.isEmpty() || yeniSifre.length() < 4) {
                JOptionPane.showMessageDialog(this, "Tüm alanları doldurun ve en az 4 karakterli şifre girin!");
                return;
            }

            if (kullaniciDAO.sifreSifirla(kul, guv, yeniSifre)) {
                JOptionPane.showMessageDialog(this, "Şifreniz başarıyla güncellendi!");
                new GirisEkrani().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Kullanıcı adı veya güvenlik kelimesi hatalı!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnGeri.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            this.dispose();
        });
    }

    private JLabel etiket(String s) {
        JLabel l = new JLabel(s);
        l.setFont(Tema.FONT_KALIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}