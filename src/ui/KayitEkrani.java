package ui;

import dao.KullaniciDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class KayitEkrani extends JFrame {
    private JTextField txtKullaniciAdi, txtGuvenlikCevabi;
    private JPasswordField txtSifre, txtSifreTekrar;
    private JLabel lblAnlikUyari;
    private KullaniciDAO kullaniciDAO = new KullaniciDAO();

    public KayitEkrani() {
        setTitle("BütçeTakip Pro - Yeni Kayıt");
        setSize(720, 490);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        JPanel solPanel = Tema.karsilamaPaneliOlustur(
                "Hemen Ücretsiz Hesap Oluşturun",
                "• Tüm harcamalarınız kişisel hesabınızda güvende tutulur<br><br>" +
                "• Güvenlik kelimeniz sayesinde şifrenizi unuttuğunuzda kolayca yenileyebilirsiniz"
        );

        JPanel sagPanel = new JPanel();
        sagPanel.setLayout(new BoxLayout(sagPanel, BoxLayout.Y_AXIS));
        sagPanel.setBackground(Tema.KART_BEYAZ);
        sagPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel lblBaslik = new JLabel("Yeni Hesap Oluştur");
        lblBaslik.setFont(Tema.FONT_BASLIK);
        lblBaslik.setForeground(Tema.YAZI_KOYU);
        lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtKullaniciAdi = new JTextField();
        txtSifre = new JPasswordField();
        txtSifreTekrar = new JPasswordField();
        txtGuvenlikCevabi = new JTextField();

        Tema.stilInput(txtKullaniciAdi);
        Tema.stilInput(txtSifre);
        Tema.stilInput(txtSifreTekrar);
        Tema.stilInput(txtGuvenlikCevabi);

        txtKullaniciAdi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtSifre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtSifreTekrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtGuvenlikCevabi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        txtKullaniciAdi.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtSifre.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtSifreTekrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtGuvenlikCevabi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkSifreyiGoster = new JCheckBox("Şifreleri Göster");
        chkSifreyiGoster.setBackground(Tema.KART_BEYAZ);
        chkSifreyiGoster.setFont(Tema.FONT_KUCUK);
        chkSifreyiGoster.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblAnlikUyari = new JLabel(" ");
        lblAnlikUyari.setFont(Tema.FONT_KUCUK);
        lblAnlikUyari.setForeground(Tema.KIRMIZI_GIDER);
        lblAnlikUyari.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel butonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        butonPanel.setBackground(Tema.KART_BEYAZ);
        butonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        butonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnKaydet = new JButton("Kaydı Tamamla");
        Tema.stilButon(btnKaydet, Tema.YESIL_GELIR, Color.WHITE);

        JButton btnIptal = new JButton("Girişe Dön");
        Tema.stilButon(btnIptal, Tema.GRI_IKINCIL, Color.WHITE);

        butonPanel.add(btnKaydet);
        butonPanel.add(btnIptal);

        sagPanel.add(lblBaslik);
        sagPanel.add(Box.createVerticalStrut(12));
        sagPanel.add(etiketOlustur("Kullanıcı Adı"));
        sagPanel.add(txtKullaniciAdi);
        sagPanel.add(Box.createVerticalStrut(8));
        sagPanel.add(etiketOlustur("Şifre (En az 4 karakter)"));
        sagPanel.add(txtSifre);
        sagPanel.add(Box.createVerticalStrut(8));
        sagPanel.add(etiketOlustur("Şifre (Tekrar)"));
        sagPanel.add(txtSifreTekrar);
        sagPanel.add(Box.createVerticalStrut(8));
        sagPanel.add(etiketOlustur("Güvenlik Kelimesi (Şifre sıfırlama için)"));
        sagPanel.add(txtGuvenlikCevabi);
        sagPanel.add(Box.createVerticalStrut(4));
        sagPanel.add(chkSifreyiGoster);
        sagPanel.add(lblAnlikUyari);
        sagPanel.add(Box.createVerticalStrut(8));
        sagPanel.add(butonPanel);

        add(solPanel);
        add(sagPanel);

        // Anlık doğrulama dinleyicisi
        DocumentListener dogrulamaDinleyici = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { anlikKontrol(); }
            public void removeUpdate(DocumentEvent e) { anlikKontrol(); }
            public void changedUpdate(DocumentEvent e) { anlikKontrol(); }
        };
        txtKullaniciAdi.getDocument().addDocumentListener(dogrulamaDinleyici);
        txtSifre.getDocument().addDocumentListener(dogrulamaDinleyici);
        txtSifreTekrar.getDocument().addDocumentListener(dogrulamaDinleyici);

        chkSifreyiGoster.addActionListener(e -> {
            char karakter = chkSifreyiGoster.isSelected() ? (char) 0 : '\u2022';
            txtSifre.setEchoChar(karakter);
            txtSifreTekrar.setEchoChar(karakter);
        });

        btnKaydet.addActionListener(e -> kayitIslemi());
        btnIptal.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            this.dispose();
        });
    }

    private JLabel etiketOlustur(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(Tema.FONT_KALIN);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void anlikKontrol() {
        String kul = txtKullaniciAdi.getText();
        String s1 = new String(txtSifre.getPassword());
        String s2 = new String(txtSifreTekrar.getPassword());

        if (kul.contains(" ")) {
            lblAnlikUyari.setText("Uyarı: Kullanıcı adı boşluk içeremez!");
        } else if (!s1.isEmpty() && s1.length() < 4) {
            lblAnlikUyari.setText("Uyarı: Şifre en az 4 karakter olmalıdır!");
        } else if (!s2.isEmpty() && !s1.equals(s2)) {
            lblAnlikUyari.setText("Uyarı: Şifreler birbiriyle eşleşmiyor!");
        } else {
            lblAnlikUyari.setText(" ");
        }
    }

    private void kayitIslemi() {
        String kullaniciAdi = txtKullaniciAdi.getText().trim();
        String sifre = new String(txtSifre.getPassword());
        String sifreTekrar = new String(txtSifreTekrar.getPassword());
        String guvenlik = txtGuvenlikCevabi.getText().trim();

        if (kullaniciAdi.isEmpty() || sifre.isEmpty() || sifreTekrar.isEmpty() || guvenlik.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kullaniciAdi.contains(" ") || sifre.length() < 4 || !sifre.equals(sifreTekrar)) {
            JOptionPane.showMessageDialog(this, "Lütfen kırmızı uyarı mesajlarını düzeltin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (kullaniciDAO.kullaniciVarMi(kullaniciAdi)) {
            JOptionPane.showMessageDialog(this, "Bu kullanıcı adı zaten alınmış!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (kullaniciDAO.kayitOl(kullaniciAdi, sifre, guvenlik)) {
            JOptionPane.showMessageDialog(this, "Kayıt başarılı! Şimdi giriş yapabilirsiniz.");
            new GirisEkrani().setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Kayıt sırasında hata oluştu!", "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}