package ui;

import dao.IslemDAO;
import dao.KullaniciDAO;
import model.Gelir;
import model.Gider;
import model.Islem;
import model.Kullanici;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AnaEkran extends JFrame {
    private static final String[] GELIR_KATEGORILERI = {
        "Eğitim/Burs", "Harçlık", "Maaş", "Ek Gelir", "Diğer"
    };
    private static final String[] GIDER_KATEGORILERI = {
        "Gıda", "Barınma", "Ulaşım", "Eğlence", "Fatura", "Giyim", "Sağlık", "Diğer"
    };

    private JTextField txtBaslik, txtTutar, txtTarih, txtArama;
    private JComboBox<String> cmbTur, cmbKategori, cmbFiltreTur;
    private JButton btnEkle, btnGuncelle, btnIptalDuzenleme;
    private JLabel lblToplamGelir, lblToplamGider, lblBakiye, lblLimitBilgi;
    private JProgressBar progressLimit;
    private JTable tablo;
    private DefaultTableModel tabloModeli;
    private JPanel kategoriListePaneli;

    private IslemDAO islemDAO = new IslemDAO();
    private KullaniciDAO kullaniciDAO = new KullaniciDAO();
    private Kullanici aktifKullanici;
    private List<Islem> tumIslemler = new ArrayList<>();
    private Integer duzenlenenIslemId = null; // null ise yeni kayıt, dolu ise güncelleme modu

    public AnaEkran() {
        this(new Kullanici(1, "esra", "1234", "bolu", 5000.00));
    }

    public AnaEkran(Kullanici kullanici) {
        this.aktifKullanici = kullanici;

        setTitle("BütçeTakip Pro - Kişisel Finans Yönetimi");
        setSize(1140, 740);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.ARKA_PLAN);

        JPanel anaKapsayici = new JPanel(new BorderLayout(15, 12));
        anaKapsayici.setBackground(Tema.ARKA_PLAN);
        anaKapsayici.setBorder(new EmptyBorder(15, 20, 15, 20));

        // ================= 1. ÜST BÖLÜM =================
        JPanel ustBolum = new JPanel();
        ustBolum.setLayout(new BoxLayout(ustBolum, BoxLayout.Y_AXIS));
        ustBolum.setBackground(Tema.ARKA_PLAN);

        // Üst Bar: Hoş Geldin + Rapor Dışa Aktar + Çıkış Yap
        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setBackground(Tema.ARKA_PLAN);
        ustBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel lblHosgeldin = new JLabel("Merhaba, " + aktifKullanici.getKullaniciAdi());
        lblHosgeldin.setFont(Tema.FONT_BASLIK);
        lblHosgeldin.setForeground(Tema.YAZI_KOYU);

        JPanel sagUstButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sagUstButonlar.setBackground(Tema.ARKA_PLAN);

        JButton btnRaporAktar = new JButton("Raporu Dışa Aktar (.txt)");
        Tema.stilButon(btnRaporAktar, Tema.YESIL_GELIR, Color.WHITE);

        JButton btnCikis = new JButton("Çıkış Yap");
        Tema.stilButon(btnCikis, Tema.GRI_IKINCIL, Color.WHITE);

        sagUstButonlar.add(btnRaporAktar);
        sagUstButonlar.add(btnCikis);

        ustBar.add(lblHosgeldin, BorderLayout.WEST);
        ustBar.add(sagUstButonlar, BorderLayout.EAST);

        // 3'lü Özet Kartları
        JPanel kartlarPaneli = new JPanel(new GridLayout(1, 3, 15, 0));
        kartlarPaneli.setBackground(Tema.ARKA_PLAN);
        kartlarPaneli.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        lblToplamGelir = new JLabel("0,00 TL");
        lblToplamGider = new JLabel("0,00 TL");
        lblBakiye = new JLabel("0,00 TL");

        kartlarPaneli.add(ozetKartiOlustur("Toplam Gelir", lblToplamGelir, Tema.YESIL_GELIR));
        kartlarPaneli.add(ozetKartiOlustur("Toplam Gider", lblToplamGider, Tema.KIRMIZI_GIDER));
        kartlarPaneli.add(ozetKartiOlustur("Güncel Bakiye", lblBakiye, Tema.MAVI_ANA));

        // Aylık Harcama Limiti Paneli (JProgressBar)
        JPanel limitKarti = new JPanel(new BorderLayout(15, 6));
        limitKarti.setBackground(Tema.KART_BEYAZ);
        limitKarti.setBorder(new CompoundBorder(
                new LineBorder(Tema.KENARLIK, 1, true),
                new EmptyBorder(10, 16, 10, 16)
        ));
        limitKarti.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JPanel limitUst = new JPanel(new BorderLayout());
        limitUst.setBackground(Tema.KART_BEYAZ);

        lblLimitBilgi = new JLabel("Aylık Harcama Limiti: 0,00 TL / 5000,00 TL");
        lblLimitBilgi.setFont(Tema.FONT_KALIN);
        lblLimitBilgi.setForeground(Tema.YAZI_KOYU);

        JButton btnLimitBelirle = new JButton("Limit Belirle");
        Tema.stilButon(btnLimitBelirle, Tema.MAVI_KOYU, Color.WHITE);

        limitUst.add(lblLimitBilgi, BorderLayout.WEST);
        limitUst.add(btnLimitBelirle, BorderLayout.EAST);

        progressLimit = new JProgressBar(0, 100);
        progressLimit.setStringPainted(true);
        progressLimit.setFont(Tema.FONT_KUCUK);
        progressLimit.setPreferredSize(new Dimension(0, 20));

        limitKarti.add(limitUst, BorderLayout.NORTH);
        limitKarti.add(progressLimit, BorderLayout.SOUTH);

        // Yeni İşlem Ekleme / Güncelleme Form Kartı
        JPanel formKarti = new JPanel(new BorderLayout(8, 8));
        formKarti.setBackground(Tema.KART_BEYAZ);
        formKarti.setBorder(new CompoundBorder(
                new LineBorder(Tema.KENARLIK, 1, true),
                new EmptyBorder(12, 16, 14, 16)
        ));
        formKarti.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        JLabel lblFormBaslik = new JLabel("İşlem Ekle / Düzenle");
        lblFormBaslik.setFont(Tema.FONT_ALT_BASLIK);
        lblFormBaslik.setForeground(Tema.YAZI_KOYU);

        JPanel formGrid = new JPanel(new GridLayout(2, 6, 10, 6));
        formGrid.setBackground(Tema.KART_BEYAZ);

        cmbTur = new JComboBox<>(new String[]{"GELIR", "GIDER"});
        cmbKategori = new JComboBox<>(GELIR_KATEGORILERI);
        txtBaslik = new JTextField();
        txtTutar = new JTextField();

        // Tarih kutusu + yanında "Bugün" ibresi (butonu)
        JPanel tarihPaneli = new JPanel(new BorderLayout(4, 0));
        tarihPaneli.setBackground(Tema.KART_BEYAZ);
        txtTarih = new JTextField(LocalDate.now().toString());
        Tema.stilInput(txtTarih);
        txtTarih.setToolTipText("Format: YYYY-AA-GG (Örn: 2026-12-07)");

        JButton btnBugun = new JButton("Bugün");
        btnBugun.setFont(Tema.FONT_KUCUK);
        btnBugun.setBackground(new Color(219, 234, 254));
        btnBugun.setForeground(Tema.MAVI_KOYU);
        btnBugun.setFocusPainted(false);
        btnBugun.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBugun.setToolTipText("Tarihi bugüne ayarlar");

        tarihPaneli.add(txtTarih, BorderLayout.CENTER);
        tarihPaneli.add(btnBugun, BorderLayout.EAST);

        // Form Butonları (+ Kaydet, Güncelle, İptal)
        JPanel formButonlari = new JPanel(new GridLayout(1, 2, 5, 0));
        formButonlari.setBackground(Tema.KART_BEYAZ);

        btnEkle = new JButton("+ Kaydet");
        Tema.stilButon(btnEkle, Tema.MAVI_ANA, Color.WHITE);

        btnGuncelle = new JButton("Güncelle");
        Tema.stilButon(btnGuncelle, Tema.TURUNCU_UYARI, Color.WHITE);
        btnGuncelle.setVisible(false);

        btnIptalDuzenleme = new JButton("İptal");
        Tema.stilButon(btnIptalDuzenleme, Tema.GRI_IKINCIL, Color.WHITE);
        btnIptalDuzenleme.setVisible(false);

        formButonlari.add(btnEkle);
        formButonlari.add(btnGuncelle);
        formButonlari.add(btnIptalDuzenleme);

        cmbTur.setFont(Tema.FONT_NORMAL);
        cmbKategori.setFont(Tema.FONT_NORMAL);
        Tema.stilInput(txtBaslik);
        Tema.stilInput(txtTutar);

        formGrid.add(kalinEtiket("İşlem Türü"));
        formGrid.add(kalinEtiket("Kategori"));
        formGrid.add(kalinEtiket("Açıklama / Başlık"));
        formGrid.add(kalinEtiket("Tutar (TL)"));
        formGrid.add(kalinEtiket("Tarih (YYYY-AA-GG)"));
        formGrid.add(new JLabel(""));

        formGrid.add(cmbTur);
        formGrid.add(cmbKategori);
        formGrid.add(txtBaslik);
        formGrid.add(txtTutar);
        formGrid.add(tarihPaneli);
        formGrid.add(formButonlari);

        formKarti.add(lblFormBaslik, BorderLayout.NORTH);
        formKarti.add(formGrid, BorderLayout.CENTER);

        ustBolum.add(ustBar);
        ustBolum.add(Box.createVerticalStrut(10));
        ustBolum.add(kartlarPaneli);
        ustBolum.add(Box.createVerticalStrut(10));
        ustBolum.add(limitKarti);
        ustBolum.add(Box.createVerticalStrut(10));
        ustBolum.add(formKarti);

        anaKapsayici.add(ustBolum, BorderLayout.NORTH);

        // ================= 2. ORTA BÖLÜM: ARAMA + TABLO =================
        JPanel tabloKarti = new JPanel(new BorderLayout(0, 10));
        tabloKarti.setBackground(Tema.KART_BEYAZ);
        tabloKarti.setBorder(new CompoundBorder(
                new LineBorder(Tema.KENARLIK, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JPanel tabloUstBar = new JPanel(new BorderLayout(10, 0));
        tabloUstBar.setBackground(Tema.KART_BEYAZ);

        JLabel lblTabloBaslik = new JLabel("Hesap Hareketleri");
        lblTabloBaslik.setFont(Tema.FONT_ALT_BASLIK);
        lblTabloBaslik.setForeground(Tema.YAZI_KOYU);

        // Arama ve Tür Filtresi
        JPanel filtrePaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtrePaneli.setBackground(Tema.KART_BEYAZ);

        txtArama = new JTextField(16);
        Tema.stilInput(txtArama);
        txtArama.setToolTipText("Başlık veya kategori ara...");

        cmbFiltreTur = new JComboBox<>(new String[]{"Tümü", "GELIR", "GIDER"});
        cmbFiltreTur.setFont(Tema.FONT_NORMAL);

        filtrePaneli.add(new JLabel("Ara:"));
        filtrePaneli.add(txtArama);
        filtrePaneli.add(new JLabel("Tür:"));
        filtrePaneli.add(cmbFiltreTur);

        tabloUstBar.add(lblTabloBaslik, BorderLayout.WEST);
        tabloUstBar.add(filtrePaneli, BorderLayout.EAST);

        String[] kolonlar = {"ID", "Başlık", "Kategori", "Tür", "Tutar (TL)", "Tarih"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(tabloModeli);
        tablo.setFont(Tema.FONT_NORMAL);
        tablo.setRowHeight(30);
        tablo.getTableHeader().setFont(Tema.FONT_KALIN);
        tablo.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tablo.setSelectionBackground(new Color(219, 234, 254));
        tablo.setSelectionForeground(Tema.YAZI_KOYU);
        tablo.setShowVerticalLines(false);

        tablo.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(Tema.FONT_KALIN);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("GELIR".equals(value)) {
                    setForeground(Tema.YESIL_GELIR);
                } else {
                    setForeground(Tema.KIRMIZI_GIDER);
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablo);
        scrollPane.setBorder(new LineBorder(Tema.KENARLIK, 1));

        tabloKarti.add(tabloUstBar, BorderLayout.NORTH);
        tabloKarti.add(scrollPane, BorderLayout.CENTER);

        anaKapsayici.add(tabloKarti, BorderLayout.CENTER);

        // ================= 3. SAĞ PANEL: KATEGORİ DAĞILIMI =================
        JPanel kategoriKarti = new JPanel(new BorderLayout(0, 10));
        kategoriKarti.setBackground(Tema.KART_BEYAZ);
        kategoriKarti.setPreferredSize(new Dimension(270, 0));
        kategoriKarti.setBorder(new CompoundBorder(
                new LineBorder(Tema.KENARLIK, 1, true),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblKategoriBaslik = new JLabel("Kategori Dağılımı");
        lblKategoriBaslik.setFont(Tema.FONT_ALT_BASLIK);
        lblKategoriBaslik.setForeground(Tema.YAZI_KOYU);

        kategoriListePaneli = new JPanel();
        kategoriListePaneli.setLayout(new BoxLayout(kategoriListePaneli, BoxLayout.Y_AXIS));
        kategoriListePaneli.setBackground(Tema.KART_BEYAZ);

        JScrollPane kategoriScroll = new JScrollPane(kategoriListePaneli);
        kategoriScroll.setBorder(null);
        kategoriScroll.getViewport().setBackground(Tema.KART_BEYAZ);

        kategoriKarti.add(lblKategoriBaslik, BorderLayout.NORTH);
        kategoriKarti.add(kategoriScroll, BorderLayout.CENTER);

        anaKapsayici.add(kategoriKarti, BorderLayout.EAST);

        // ================= 4. ALT BÖLÜM: DÜZENLE VE SİL =================
        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBackground(Tema.ARKA_PLAN);

        JPanel solAltButonlar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        solAltButonlar.setBackground(Tema.ARKA_PLAN);

        JButton btnDuzenle = new JButton("Seçili Kaydı Düzenle");
        Tema.stilButon(btnDuzenle, Tema.TURUNCU_UYARI, Color.WHITE);

        JButton btnSil = new JButton("Seçili Kaydı Sil");
        Tema.stilButon(btnSil, Tema.KIRMIZI_GIDER, Color.WHITE);

        solAltButonlar.add(btnDuzenle);
        solAltButonlar.add(btnSil);

        JLabel lblIpucu = new JLabel("İpucu: Tablodan bir satır seçip düzenleyebilir veya silebilirsiniz.");
        lblIpucu.setFont(Tema.FONT_KUCUK);
        lblIpucu.setForeground(Tema.GRI_IKINCIL);

        altPanel.add(solAltButonlar, BorderLayout.WEST);
        altPanel.add(lblIpucu, BorderLayout.EAST);

        anaKapsayici.add(altPanel, BorderLayout.SOUTH);
        add(anaKapsayici);

        // ================= OLAY DİNLEYİCİLERİ =================
        cmbTur.addActionListener(e -> kategoriListesiniYenile());
        btnBugun.addActionListener(e -> txtTarih.setText(LocalDate.now().toString()));
        btnEkle.addActionListener(e -> kayitEkleVeyaGuncelle(false));
        btnGuncelle.addActionListener(e -> kayitEkleVeyaGuncelle(true));
        btnIptalDuzenleme.addActionListener(e -> formuSifirla());
        btnDuzenle.addActionListener(e -> duzenlemeModunuAc());
        btnSil.addActionListener(e -> kayitSil());
        btnLimitBelirle.addActionListener(e -> limitBelirle());
        btnRaporAktar.addActionListener(e -> raporuDisaAktar());

        btnCikis.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            this.dispose();
        });

        // Anlık arama ve tür filtresi
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tabloyuFiltrele(); }
            public void removeUpdate(DocumentEvent e) { tabloyuFiltrele(); }
            public void changedUpdate(DocumentEvent e) { tabloyuFiltrele(); }
        });
        cmbFiltreTur.addActionListener(e -> tabloyuFiltrele());

        verileriYenile();
    }

    private JLabel kalinEtiket(String metin) {
        JLabel l = new JLabel(metin);
        l.setFont(Tema.FONT_KALIN);
        return l;
    }

    private void kategoriListesiniYenile() {
        String secilenTur = (String) cmbTur.getSelectedItem();
        if ("GELIR".equals(secilenTur)) {
            cmbKategori.setModel(new DefaultComboBoxModel<>(GELIR_KATEGORILERI));
        } else {
            cmbKategori.setModel(new DefaultComboBoxModel<>(GIDER_KATEGORILERI));
        }
    }

    private JPanel ozetKartiOlustur(String baslik, JLabel degerEtiketi, Color vurguRengi) {
        JPanel kart = new JPanel(new GridLayout(2, 1, 0, 2));
        kart.setBackground(Tema.KART_BEYAZ);
        kart.setBorder(new CompoundBorder(
                new MatteBorder(0, 5, 0, 0, vurguRengi),
                new CompoundBorder(
                        new MatteBorder(1, 0, 1, 1, Tema.KENARLIK),
                        new EmptyBorder(10, 16, 10, 16)
                )
        ));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(Tema.FONT_NORMAL);
        lblBaslik.setForeground(Tema.GRI_IKINCIL);

        degerEtiketi.setFont(Tema.FONT_KART_TUTAR);
        degerEtiketi.setForeground(vurguRengi);

        kart.add(lblBaslik);
        kart.add(degerEtiketi);
        return kart;
    }

    private void kayitEkleVeyaGuncelle(boolean guncellemeMi) {
        try {
            String baslik = txtBaslik.getText().trim();
            String kategori = (String) cmbKategori.getSelectedItem();
            double tutar = Double.parseDouble(txtTutar.getText().trim().replace(",", "."));
            String tur = (String) cmbTur.getSelectedItem();
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());

            if (baslik.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen açıklama/başlık alanını doldurun!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tutar <= 0) {
                JOptionPane.showMessageDialog(this, "Tutar 0'dan büyük olmalıdır!", "Uyarı", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int kayitId = guncellemeMi && duzenlenenIslemId != null ? duzenlenenIslemId : 0;
            Islem islemNesnesi = "GELIR".equals(tur)
                    ? new Gelir(kayitId, aktifKullanici.getId(), baslik, kategori, tutar, tarih)
                    : new Gider(kayitId, aktifKullanici.getId(), baslik, kategori, tutar, tarih);

            boolean basarili = guncellemeMi
                    ? islemDAO.islemGuncelle(islemNesnesi)
                    : islemDAO.islemEkle(islemNesnesi);

            if (basarili) {
                formuSifirla();
                verileriYenile();
            } else {
                JOptionPane.showMessageDialog(this, "İşlem sırasında hata oluştu!", "Hata", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lütfen tutar kısmına geçerli bir sayı girin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Tarih formatı hatalı! YYYY-AA-GG şeklinde girin veya 'Bugün' butonuna basın.", "Uyarı", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void duzenlemeModunuAc() {
        int seciliSatir = tablo.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan düzenlemek istediğiniz satırı seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int islemId = (int) tabloModeli.getValueAt(seciliSatir, 0);
        for (Islem i : tumIslemler) {
            if (i.getId() == islemId) {
                duzenlenenIslemId = i.getId();
                cmbTur.setSelectedItem(i.getTur());
                kategoriListesiniYenile();
                cmbKategori.setSelectedItem(i.getKategori());
                txtBaslik.setText(i.getBaslik());
                txtTutar.setText(String.valueOf(i.getTutar()));
                txtTarih.setText(i.getTarih().toString());

                btnEkle.setVisible(false);
                btnGuncelle.setVisible(true);
                btnIptalDuzenleme.setVisible(true);
                break;
            }
        }
    }

    private void formuSifirla() {
        duzenlenenIslemId = null;
        txtBaslik.setText("");
        txtTutar.setText("");
        txtTarih.setText(LocalDate.now().toString());
        btnEkle.setVisible(true);
        btnGuncelle.setVisible(false);
        btnIptalDuzenleme.setVisible(false);
    }

    private void kayitSil() {
        int seciliSatir = tablo.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan silmek istediğiniz bir satırı seçin!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int onay = JOptionPane.showConfirmDialog(this, "Seçili işlemi silmek istediğinize emin misiniz?", "Silme Onayı", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            int islemId = (int) tabloModeli.getValueAt(seciliSatir, 0);
            if (islemDAO.islemSil(islemId)) {
                formuSifirla();
                verileriYenile();
            } else {
                JOptionPane.showMessageDialog(this, "Silme işlemi başarısız!", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limitBelirle() {
        String girdi = JOptionPane.showInputDialog(this, "Yeni aylık harcama limitinizi girin (TL):", aktifKullanici.getAylikLimit());
        if (girdi != null && !girdi.trim().isEmpty()) {
            try {
                double yeniLimit = Double.parseDouble(girdi.trim().replace(",", "."));
                if (yeniLimit <= 0) {
                    JOptionPane.showMessageDialog(this, "Limit 0'dan büyük olmalıdır!");
                    return;
                }
                if (kullaniciDAO.limitGuncelle(aktifKullanici.getId(), yeniLimit)) {
                    aktifKullanici.setAylikLimit(yeniLimit);
                    verileriYenile();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Geçerli bir sayı girin!");
            }
        }
    }

    private void verileriYenile() {
        tumIslemler = islemDAO.islemleriGetir(aktifKullanici.getId());
        double toplamGelir = 0;
        double toplamGider = 0;

        Map<String, Double> gelirKategorileri = new LinkedHashMap<>();
        gelirKategorileri.put("Eğitim/Burs", 0.0);
        gelirKategorileri.put("Harçlık", 0.0);

        Map<String, Double> giderKategorileri = new LinkedHashMap<>();
        giderKategorileri.put("Gıda", 0.0);
        giderKategorileri.put("Barınma", 0.0);
        giderKategorileri.put("Ulaşım", 0.0);
        giderKategorileri.put("Eğlence", 0.0);

        for (Islem i : tumIslemler) {
            if (i instanceof Gelir) {
                toplamGelir += i.getTutar();
                gelirKategorileri.put(i.getKategori(), gelirKategorileri.getOrDefault(i.getKategori(), 0.0) + i.getTutar());
            } else {
                toplamGider += i.getTutar();
                giderKategorileri.put(i.getKategori(), giderKategorileri.getOrDefault(i.getKategori(), 0.0) + i.getTutar());
            }
        }

        double guncelBakiye = toplamGelir - toplamGider;

        lblToplamGelir.setText(String.format("+ %.2f TL", toplamGelir));
        lblToplamGider.setText(String.format("- %.2f TL", toplamGider));
        lblBakiye.setText(String.format("%.2f TL", guncelBakiye));

        // Limit ilerleme çubuğunu güncelle
        double limit = aktifKullanici.getAylikLimit();
        int yuzde = limit > 0 ? (int) Math.round((toplamGider / limit) * 100) : 0;
        progressLimit.setValue(Math.min(yuzde, 100));

        if (yuzde > 100) {
            progressLimit.setForeground(Tema.KIRMIZI_GIDER);
            lblLimitBilgi.setForeground(Tema.KIRMIZI_GIDER);
            lblLimitBilgi.setText(String.format("Aylık Harcama Limiti: %.2f TL / %.2f TL (%%%d - LİMİT AŞILDI!)", toplamGider, limit, yuzde));
        } else if (yuzde >= 80) {
            progressLimit.setForeground(Tema.TURUNCU_UYARI);
            lblLimitBilgi.setForeground(Tema.TURUNCU_UYARI);
            lblLimitBilgi.setText(String.format("Aylık Harcama Limiti: %.2f TL / %.2f TL (%%%d - Limite Yaklaşıldı)", toplamGider, limit, yuzde));
        } else {
            progressLimit.setForeground(Tema.YESIL_GELIR);
            lblLimitBilgi.setForeground(Tema.YAZI_KOYU);
            lblLimitBilgi.setText(String.format("Aylık Harcama Limiti: %.2f TL / %.2f TL (%%%d)", toplamGider, limit, yuzde));
        }

        tabloyuFiltrele();
        kategoriOzetiniGuncelle(gelirKategorileri, giderKategorileri);
    }

    private void tabloyuFiltrele() {
        tabloModeli.setRowCount(0);
        String aranan = txtArama.getText().trim().toLowerCase();
        String secilenTur = (String) cmbFiltreTur.getSelectedItem();

        for (Islem i : tumIslemler) {
            boolean turUygun = "Tümü".equals(secilenTur) || i.getTur().equals(secilenTur);
            boolean aramaUygun = aranan.isEmpty()
                    || i.getBaslik().toLowerCase().contains(aranan)
                    || i.getKategori().toLowerCase().contains(aranan);

            if (turUygun && aramaUygun) {
                tabloModeli.addRow(new Object[]{
                    i.getId(),
                    i.getBaslik(),
                    i.getKategori(),
                    i.getTur(),
                    String.format("%.2f TL", i.getTutar()),
                    i.getTarih()
                });
            }
        }
    }

    private void kategoriOzetiniGuncelle(Map<String, Double> gelirler, Map<String, Double> giderler) {
        kategoriListePaneli.removeAll();

        JLabel lblGelirBaslik = new JLabel("Gelir Kalemleri");
        lblGelirBaslik.setFont(Tema.FONT_KALIN);
        lblGelirBaslik.setForeground(Tema.YESIL_GELIR);
        lblGelirBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        kategoriListePaneli.add(lblGelirBaslik);
        kategoriListePaneli.add(Box.createVerticalStrut(6));

        for (Map.Entry<String, Double> entry : gelirler.entrySet()) {
            kategoriListePaneli.add(kategoriSatiriOlustur(
                entry.getKey(),
                String.format("+ %.2f TL", entry.getValue()),
                Tema.YESIL_GELIR
            ));
        }

        kategoriListePaneli.add(Box.createVerticalStrut(14));

        JLabel lblGiderBaslik = new JLabel("Gider Kalemleri");
        lblGiderBaslik.setFont(Tema.FONT_KALIN);
        lblGiderBaslik.setForeground(Tema.KIRMIZI_GIDER);
        lblGiderBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);
        kategoriListePaneli.add(lblGiderBaslik);
        kategoriListePaneli.add(Box.createVerticalStrut(6));

        for (Map.Entry<String, Double> entry : giderler.entrySet()) {
            kategoriListePaneli.add(kategoriSatiriOlustur(
                entry.getKey() + " Harcaması",
                String.format("- %.2f TL", entry.getValue()),
                Tema.KIRMIZI_GIDER
            ));
        }

        kategoriListePaneli.revalidate();
        kategoriListePaneli.repaint();
    }

    private JPanel kategoriSatiriOlustur(String etiket, String tutarMetni, Color tutarRengi) {
        JPanel satir = new JPanel(new BorderLayout());
        satir.setBackground(new Color(248, 250, 252));
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        satir.setAlignmentX(Component.LEFT_ALIGNMENT);
        satir.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, Tema.KENARLIK),
                new EmptyBorder(5, 8, 5, 8)
        ));

        JLabel lblAd = new JLabel(etiket);
        lblAd.setFont(Tema.FONT_NORMAL);
        lblAd.setForeground(Tema.YAZI_KOYU);

        JLabel lblTutar = new JLabel(tutarMetni);
        lblTutar.setFont(Tema.FONT_KALIN);
        lblTutar.setForeground(tutarRengi);

        satir.add(lblAd, BorderLayout.WEST);
        satir.add(lblTutar, BorderLayout.EAST);
        return satir;
    }

    private void raporuDisaAktar() {
        JFileChooser secici = new JFileChooser();
        secici.setSelectedFile(new File("butce_raporu_" + aktifKullanici.getKullaniciAdi() + ".txt"));

        if (secici.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File dosya = secici.getSelectedFile();
            try (BufferedWriter yazici = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8))) {

                yazici.write("====================================================================\n");
                yazici.write("KİŞİSEL FİNANS VE BÜTÇE RAPORU - Kullanıcı: " + aktifKullanici.getKullaniciAdi() + "\n");
                yazici.write("Rapor Tarihi: " + LocalDate.now() + "\n");
                yazici.write("====================================================================\n\n");

                for (Islem i : tumIslemler) {
                    // Raporlanabilir interface metodunu kullanıyoruz
                    yazici.write(i.raporSatiriOlustur() + "\n");
                }

                yazici.write("\n--------------------------------------------------------------------\n");
                yazici.write(lblToplamGelir.getText() + " | " + lblToplamGider.getText() + " | Bakiye: " + lblBakiye.getText() + "\n");
                yazici.write("====================================================================\n");

                JOptionPane.showMessageDialog(this, "Rapor başarıyla kaydedildi:\n" + dosya.getAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Dosya yazma hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        Tema.uygula();
        SwingUtilities.invokeLater(() -> {
            new AnaEkran().setVisible(true);
        });
    }
}