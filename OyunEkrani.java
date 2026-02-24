/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */


package com.mycompany.mavenprojecttasarim1;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import org.json.JSONArray;
import org.json.JSONObject;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicProgressBarUI;



/**
 *
 * @author petek
 */
public class OyunEkrani extends javax.swing.JFrame {
    
    private JButton jokerSeyirci;
    private boolean seyirciJokerKullanildi = false;
    // Daha önce gelen soruları tutar
    private final java.util.Set<String> gelenSorular = new java.util.HashSet<>();
    private boolean[] cozuldu = new boolean[15];
    private int guvenliOdulIndex = -1;
    private final int[] BARAJLAR = {3, 7, 11, 15};
    private JButton joker5050;
    private boolean jokerKullanildi = false;
    private boolean cevapVerildi = false;
    private DaireTimer daireTimer;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(OyunEkrani.class.getName());
    private String correctAnswer = "";
    private boolean cevapYanlisMi = false;
    private boolean cevapDogruMu = false;
    private int soruIndex = 0;  // Şu an kaçıncı sorudayız
    private final int toplamSoru = 15; // Toplam soru
    private Timer timer;
    private int timeLeft = 100; // yüzde 100 = tam süre
    private int soruNumarasi = 1;
    private final String[] zorluklar = {"Çok Kolay","Kolay", "Orta", "Zor"}; // istersen 4 yap: {"Kolay","Orta","Zor","Çok Zor"}
    private final java.util.List<YedekSoru> yedekSorular = new java.util.ArrayList<>();
    private int yedekIndex = 0;
    private static class YedekSoru {
    String soru, a, b, c, d, cevap;

    YedekSoru(String soru, String a, String b, String c, String d, String cevap) {
        this.soru = soru;
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.cevap = cevap;
    }
}
    private void yedektenSoruGetir() {

    if (yedekSorular.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Yedek soru yok!");
        return;
    }

    if (yedekIndex >= yedekSorular.size()) {
        yedekIndex = 0;
    }

    YedekSoru s = yedekSorular.get(yedekIndex++);

    lblSoru.setText("<html>" + s.soru + "</html>");
    btnA.setText(s.a);
    btnB.setText(s.b);
    btnC.setText(s.c);
    btnD.setText(s.d);
    correctAnswer = s.cevap;

    sureyiBaslat();
}


 private void resetButonlar() {

    quizButon(btnA);
    quizButon(btnB);
    quizButon(btnC);
    quizButon(btnD);

    btnA.setEnabled(true);
    btnB.setEnabled(true);
    btnC.setEnabled(true);
    btnD.setEnabled(true);


}





    private final String[] oduller = {
    "100", "200", "300", "500", "1.000",
    "2.000", "4.000", "8.000", "16.000", "32.000",
    "64.000", "125.000", "250.000", "500.000", "1.000.000"
     };




    /**
     * Creates new form OyunEkrani
     */
private void tabloVurgula() {

    JLabel[] satirlar = {
        lblP1, lblP2, lblP3, lblP4, lblP5,
        lblP6, lblP7, lblP8, lblP9, lblP10,
        lblP11, lblP12, lblP13, lblP14, lblP15
    };
    
    for (int i = 0; i < satirlar.length; i++) {

        JLabel lbl = satirlar[i];
        
        // varsayılan
        lbl.setOpaque(false);
        lbl.setForeground(Color.BLACK);

        // çözülen sorular
        if (cozuldu[i]) {
            lbl.setOpaque(true);
            lbl.setBackground(new Color(76, 175, 80)); // yeşil
            lbl.setForeground(Color.WHITE);
        }

        //  AKTİF SORU
        if (i == soruIndex) {
            lbl.setOpaque(true);
            lbl.setBackground(new Color(255, 193, 7)); // sarı
            lbl.setForeground(Color.BLACK);
        }
        int soruIndexi = i + 1;
        for (int b : BARAJLAR) {
            if (soruIndexi == b) {
                lbl.setForeground(new Color(120, 120, 120)); // gri ton
            }
        }
    }
}








private void sureyiBaslat() {

    if (soruIndex >= 7) {
    daireTimer.setVisible(false);
    joker5050.setVisible(true);
} else {
    daireTimer.setVisible(true);
    joker5050.setVisible(false);
}

    //  8. sorudan sonra süre ve daire timer kapalı
    // (soruIndex 0'dan başladığı için 8. soru = index 7)
    if (soruIndex >= 1) {
        if (timer != null) {
            timer.stop();
        }
        daireTimer.setVisible(false); //  DAİRE TIMER GİZLENDİ
        return;
    }

    //  İlk 8 soru için timer aktif
    daireTimer.setVisible(true); //  TEKRAR GÖRÜNÜR YAP

    if (timer != null) {
        timer.stop();
    }

    timeLeft = 100;
    cevapVerildi = false;
    daireTimer.setValue(timeLeft);

    timer = new Timer(200, e -> {
        timeLeft--;
        daireTimer.setValue(timeLeft);

        if (timeLeft <= 0) {
            timer.stop();
            cevapVerildi = true;

            JOptionPane.showMessageDialog(this, "Süre bitti!");
            System.exit(0);
        }
    });

    timer.start();
}


private void kontrolEt(String secilenYazi) {

    if (cevapVerildi) return;
    cevapVerildi = true;

    if (timer != null) timer.stop();

    JButton secilenButon = null;
    JButton dogruButon = null;

    if (secilenYazi.equals(btnA.getText())) secilenButon = btnA;
    else if (secilenYazi.equals(btnB.getText())) secilenButon = btnB;
    else if (secilenYazi.equals(btnC.getText())) secilenButon = btnC;
    else if (secilenYazi.equals(btnD.getText())) secilenButon = btnD;

    if (secilenButon == null) return;

    String dogruHarf = correctAnswer.substring(0, 1).toUpperCase();

    if (btnA.getText().startsWith(dogruHarf)) dogruButon = btnA;
    else if (btnB.getText().startsWith(dogruHarf)) dogruButon = btnB;
    else if (btnC.getText().startsWith(dogruHarf)) dogruButon = btnC;
    else if (btnD.getText().startsWith(dogruHarf)) dogruButon = btnD;

   
        //DOĞRU CEVAP
      
    if (secilenButon == dogruButon) {

        secilenButon.setOpaque(true);
        secilenButon.setContentAreaFilled(true);
        secilenButon.setBackground(new Color(60, 180, 75));
        secilenButon.setForeground(Color.BLACK);

        cozuldu[soruIndex] = true;   //  çözüldü

        Timer t = new Timer(700, e -> {

            //  BARAJ KONTROLÜ (GEÇİLDİKTEN SONRA)
            for (int baraj : BARAJLAR) {
                if (soruIndex + 1 == baraj) {
                    guvenliOdulIndex = soruIndex;
                }
            }
             if (soruIndex == 14) { // 0'dan başladığı için 14 = 15. soru
            JOptionPane.showMessageDialog(
                this,
                "🎉 TEBRİKLER!\n\n" +
                "BÜYÜK ÖDÜLÜ KAZANDINIZ:\n" +
                "1.000.000 TL 🏆",
                "ŞAMPİYON!",
                JOptionPane.INFORMATION_MESSAGE
            );
            System.exit(0);
            return;
        }
            resetButonlar();
            soruIndex++;              //  ÖNCE artır
            tabloVurgula();           //  PARAMETRESİZ
            cevapVerildi = false;
            soruGetir();
        });

        t.setRepeats(false);
        t.start();
    }

    /* =======================
        YANLIŞ CEVAP
       ======================= */
    else {

        secilenButon.setOpaque(true);
        secilenButon.setContentAreaFilled(true);
        secilenButon.setBackground(new Color(200, 50, 50));
        secilenButon.setForeground(Color.WHITE);

        if (dogruButon != null) {
            dogruButon.setOpaque(true);
            dogruButon.setContentAreaFilled(true);
            dogruButon.setBackground(new Color(60, 180, 75));
            dogruButon.setForeground(Color.BLACK);
        }

        Timer t = new Timer(700, e -> {

            String mesaj;
            if (guvenliOdulIndex >= 0) {
                mesaj = "Oyun bitti!\n\n"
                      + "Kazandığınız güvenli ödül:\n"
                      + oduller[guvenliOdulIndex] + " TL";
            } else {
                mesaj = "Oyun bitti!\n\n"
                      + "Maalesef ödül kazanamadınız.";
            }

            JOptionPane.showMessageDialog(this, mesaj);
            System.exit(0);
        });

        t.setRepeats(false);
        t.start();
    }
}









  public OyunEkrani() {

    GradientPanel panel = new GradientPanel();
    panel.setLayout(null);
    setContentPane(panel);

    initComponents();
    setLocationRelativeTo(null);
   
    daireTimer = new DaireTimer();
    daireTimer.setBounds(40, 20, 90, 90);
    panel.add(daireTimer);
  
    jokerSeyirci = new JokerAIButton();
    jokerSeyirci.setFont(new Font("Segoe UI", Font.BOLD, 14));
    jokerSeyirci.setFocusPainted(false);
    jokerSeyirci.setBounds(160, 20, 90, 90);
    getContentPane().add(jokerSeyirci);

    jokerSeyirci.addActionListener(e -> {
        seyirciyeSorGoster();
        jokerSeyirci.setEnabled(false); // tek kullanımlık
    });
   
    yedekSorulariTxtdenOku();

    joker5050 = new JButton("50:50");
    joker5050.setFont(new Font("Segoe UI", Font.BOLD, 16));
    joker5050.setBackground(new Color(150, 150, 200));
    joker5050.setForeground(Color.WHITE);
    joker5050.setFocusPainted(false);
    joker5050.setVisible(false); // başta gizli

    joker5050.setBounds(
        daireTimer.getX(),
        daireTimer.getY(),
        daireTimer.getWidth(),
        daireTimer.getHeight()
    );

    joker5050.addActionListener(e -> joker5050Kullan());
    panel.add(joker5050);

    //  SORU KARTI TASARIMI
    lblSoru.setOpaque(true);
    lblSoru.setBackground(new Color(38, 41, 48));
    lblSoru.setForeground(Color.WHITE);
    lblSoru.setFont(new Font("Segoe UI", Font.BOLD, 15));
    lblSoru.setBorder(
        BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(60, 60, 60), 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        )
    );

    //  BUTONLAR
    quizButon(btnA);
    quizButon(btnB);
    quizButon(btnC);
    quizButon(btnD);

    hoverEkle(btnA);
    hoverEkle(btnB);
    hoverEkle(btnC);
    hoverEkle(btnD);

    //  EN SON: İLK SORU
    soruGetir();
}
  public void soruGetir() {

       tabloVurgula();
    if (timer != null && timer.isRunning()) {
        timer.stop();
    }

    cevapVerildi = false;

        String apiKey = "*************";  
    HttpClient client = HttpClient.newHttpClient();

    int seed = (int) (Math.random() * 1_000_000);

   String konu[] = {
    "Tarih", "Coğrafya", "Bilim", "Teknoloji",
    "Sanat", "Spor", "Genel Kültür", "Bilgisayar"
};

String secilenKonu = konu[new java.util.Random().nextInt(konu.length)];
String uniqueId = java.util.UUID.randomUUID().toString();

String requestBody = """
{
  "model": "gpt-4o-mini",
  "temperature": 1.3,
  "presence_penalty": 1.2,
  "frequency_penalty": 1.2,
  "messages": [
   
    {
      "role": "user",
            "content": 
                "ID: %ID%\n" +
                "Konu: %KONU%\n" +
                "Bu soru daha önce bu oyunda sorulmuş herhangi bir soruya
                BENZER OLAMAZ. Aynı konu, aynı cevap, aynı yapı yasaktır.\n" +
                "Öncekilerden tamamen farklı, özgün, tekil bir soru üret.\n" +
                "ZORUNLU FORMAT:\n" +
                "Soru: ...\nA) ...\nB) ...\nC) ...\nD) ...\nCevap: A/B/C/D"
                         }
  ]
}
"""
.replace("%ID%", uniqueId)
.replace("%KONU%", secilenKonu);

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://api.openai.com/v1/chat/completions"))
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + apiKey)
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

    new SwingWorker<Void, Void>() {

        String soru;
        String A, B, C, D, cevap;

        @Override
        protected Void doInBackground() throws Exception {

            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            JSONObject root = new JSONObject(response.body());
            String content = root
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            String[] lines = content.split("\\n");

            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("Soru:")) soru = line.replace("Soru:", "").trim();
                else if (line.startsWith("A)")) A = line;
                else if (line.startsWith("B)")) B = line;
                else if (line.startsWith("C)")) C = line;
                else if (line.startsWith("D)")) D = line;
                else if (line.startsWith("Cevap:"))
                    cevap = line.replace("Cevap:", "").trim();
            }

            //  FORMAT GÜVENLİĞİ
            if (soru == null || A == null || B == null || C == null || D == null || cevap == null) {
                throw new RuntimeException("Soru formatı bozuk");
            }

            return null;
        }

        @Override
        protected void done() {

            try {
                get(); // hata varsa yakala

            //  Aynı soru kontrolü
if (gelenSorular.contains(soru)) {
    System.out.println("⚠️ AYNI SORU GELDİ → YEDEĞE GEÇİLDİ");
    yedektenSoruGetir();
    return;
}

//  Yeni soru → kaydet
gelenSorular.add(soru);

//  EKRANA BAS
lblSoru.setText("<html>" + soru + "</html>");
btnA.setText(A);
btnB.setText(B);
btnC.setText(C);
btnD.setText(D);

correctAnswer = cevap;
cevapVerildi = false;

sureyiBaslat();


            } catch (Exception e) {
                 System.out.println("API ÇÖKTÜ → TXT YEDEK");
                 yedektenSoruGetir();
            }
        }

    }.execute();
}
  

private void yedekSorulariTxtdenOku() {

    try (java.io.BufferedReader br =
         new java.io.BufferedReader(new java.io.FileReader("yedek_sorular.txt"))) {

        String line;
        java.util.List<String> blok = new java.util.ArrayList<>();

        while ((line = br.readLine()) != null) {

            if (line.equals("---")) {

                yedekSorular.add(new YedekSoru(
                        blok.get(0),
                        blok.get(1),
                        blok.get(2),
                        blok.get(3),
                        blok.get(4),
                        blok.get(5).replace("Cevap: ", "").trim()
                ));
                blok.clear();
            } else {
                if (!line.trim().isEmpty()) {
                    blok.add(line.trim());
                }
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Yedek soru dosyası okunamadı!",
                "Hata",
                JOptionPane.ERROR_MESSAGE);
    }
}




private void quizButon(javax.swing.JButton btn) {
    btn.setBackground(new Color(45, 48, 55));
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    btn.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
}
private void hoverEkle(javax.swing.JButton btn) {
    btn.addMouseListener(new java.awt.event.MouseAdapter() {

        @Override
        public void mouseEntered(java.awt.event.MouseEvent evt) {

            if (cevapDogruMu) {
                btn.setBackground(new Color(60, 180, 75)); //  yeşil
                btn.setForeground(Color.BLACK);

            } else if (cevapYanlisMi) {
                btn.setBackground(new Color(200, 50, 50)); //  kırmızı
                btn.setForeground(Color.WHITE);

            } else {
                btn.setBackground(new Color(255, 165, 0)); //  turuncu
                btn.setForeground(Color.BLACK);
            }
        }

        @Override
        public void mouseExited(java.awt.event.MouseEvent evt) {
            btn.setBackground(new Color(45, 48, 55));
            btn.setForeground(Color.WHITE);
        }
    });
}


private void joker5050Kullan() {

    // doğru butonu bul
    JButton dogruButon = null;

    if (btnA.getText().startsWith(correctAnswer)) dogruButon = btnA;
    else if (btnB.getText().startsWith(correctAnswer)) dogruButon = btnB;
    else if (btnC.getText().startsWith(correctAnswer)) dogruButon = btnC;
    else if (btnD.getText().startsWith(correctAnswer)) dogruButon = btnD;

    java.util.List<JButton> yanlislar = new java.util.ArrayList<>();

    if (btnA != dogruButon) yanlislar.add(btnA);
    if (btnB != dogruButon) yanlislar.add(btnB);
    if (btnC != dogruButon) yanlislar.add(btnC);
    if (btnD != dogruButon) yanlislar.add(btnD);

    // 2 yanlış şıkkı pasifleştir
    java.util.Collections.shuffle(yanlislar);

    for (int i = 0; i < 2; i++) {
        JButton b = yanlislar.get(i);
        b.setEnabled(false);
        b.setBackground(new Color(80, 80, 80));   // gri
        b.setForeground(Color.LIGHT_GRAY);
    }

    // joker bir kere kullanılsın
    joker5050.setEnabled(false);
    
}

private void seyirciyeSorGoster() {
    

 //  DOĞRU ŞIKKA GÖRE YÜZDE HESABI
int[] yuzdeler = new int[4];

// doğru şık indexi (A=0, B=1, C=2, D=3)
int dogruIndex = correctAnswer.charAt(0) - 'A';

// doğru cevaba yüksek oran
int dogruYuzde = 45 + (int)(Math.random() * 20); 
yuzdeler[dogruIndex] = dogruYuzde;

// kalan yüzde
int kalan = 100 - dogruYuzde;

// diğer 3 şık için rastgele dağıt
java.util.List<Integer> digerler = new java.util.ArrayList<>();
for (int i = 0; i < 4; i++) {
    if (i != dogruIndex) digerler.add(i);
}

int r1 = (int)(Math.random() * (kalan - 2)) + 1;
int r2 = (int)(Math.random() * (kalan - r1 - 1)) + 1;
int r3 = kalan - r1 - r2;

yuzdeler[digerler.get(0)] = r1;
yuzdeler[digerler.get(1)] = r2;
yuzdeler[digerler.get(2)] = r3;

int a = yuzdeler[0];
int b = yuzdeler[1];
int c = yuzdeler[2];
int d = yuzdeler[3];


    JDialog dialog = new JDialog(this, "Yapay Zekaya Sor", true);
    dialog.setSize(240, 270);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(null);
    dialog.getContentPane().setBackground(new Color(235,235,235));

    int barHeight = 120;
    int barWidth  = 14;
    int baseY     = 50;
    int gap       = 45;
    int startX    = 45;

    Font f = new Font("Segoe UI", Font.BOLD, 12);

    JProgressBar[] bars = new JProgressBar[4];

    for (int i = 0; i < 4; i++) {

        JProgressBar bar = new JProgressBar(SwingConstants.VERTICAL, 0, 100);
        bar.setValue(0); //  ÖNCE SIFIR
        bar.setBounds(startX + i * gap, baseY, barWidth, barHeight);

        bar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI());
        bar.setForeground(new Color(70,70,70));      // KOYU GRİ
        bar.setBackground(new Color(200,200,200));
        bar.setBorderPainted(false);
        bar.setOpaque(true);

        dialog.add(bar);
        bars[i] = bar;

        JLabel lbl = new JLabel(String.valueOf((char)('A'+i)), SwingConstants.CENTER);
        lbl.setFont(f);
        lbl.setBounds(startX + i * gap - 8, baseY + barHeight + 5, 30, 18);
        dialog.add(lbl);

        JLabel yuzde = new JLabel("%" + yuzdeler[i], SwingConstants.CENTER);
        yuzde.setFont(f);
        yuzde.setBounds(startX + i * gap - 10, baseY - 22, 40, 18);
        dialog.add(yuzde);
    }

    //  ANİMASYON
    Timer anim = new Timer(15, null);
    anim.addActionListener(e -> {
        boolean bitti = true;
        for (int i = 0; i < 4; i++) {
            if (bars[i].getValue() < yuzdeler[i]) {
                bars[i].setValue(bars[i].getValue() + 1);
                bitti = false;
            }
        }
        if (bitti) anim.stop();
    });
    anim.start();

    JButton ok = new JButton("OK");
    ok.setBounds(80, 200, 80, 28);
    ok.addActionListener(e -> dialog.dispose());
    dialog.add(ok);

    dialog.setVisible(true);
}




private void animateBar(JProgressBar bar, int hedef) {
    bar.setValue(0);

    Timer t = new Timer(15, null);
    t.addActionListener(e -> {
        if (bar.getValue() < hedef) {
            bar.setValue(bar.getValue() + 1);
        } else {
            t.stop();
        }
    });
    t.start();
}



















    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblSoru = new javax.swing.JLabel();
        btnA = new javax.swing.JButton();
        btnB = new javax.swing.JButton();
        btnC = new javax.swing.JButton();
        btnD = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        lblP1 = new javax.swing.JLabel();
        lblP2 = new javax.swing.JLabel();
        lblP3 = new javax.swing.JLabel();
        lblP4 = new javax.swing.JLabel();
        lblP5 = new javax.swing.JLabel();
        lblP6 = new javax.swing.JLabel();
        lblP7 = new javax.swing.JLabel();
        lblP8 = new javax.swing.JLabel();
        lblP9 = new javax.swing.JLabel();
        lblP10 = new javax.swing.JLabel();
        lblP11 = new javax.swing.JLabel();
        lblP12 = new javax.swing.JLabel();
        lblP13 = new javax.swing.JLabel();
        lblP14 = new javax.swing.JLabel();
        lblP15 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(249, 249, 249));

        lblSoru.setText("jLabel1");

        btnA.setText("jButton1");
        btnA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAActionPerformed(evt);
            }
        });

        btnB.setText("jButton2");
        btnB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBActionPerformed(evt);
            }
        });

        btnC.setText("jButton3");
        btnC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCActionPerformed(evt);
            }
        });

        btnD.setText("jButton4");
        btnD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDActionPerformed(evt);
            }
        });

        jPanel1.setForeground(new java.awt.Color(204, 204, 204));
        jPanel1.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N

        lblP1.setText("1-100 TL");

        lblP2.setText("2-200 TL");

        lblP3.setText("3-300 TL");

        lblP4.setText("4-500 TL");

        lblP5.setText("5-1000 TL");

        lblP6.setText("6-2000 TL");

        lblP7.setText("7-4000 TL");

        lblP8.setText("8-8000 TL");

        lblP9.setText("9-16000 TL");

        lblP10.setText("10-32000 TL");

        lblP11.setText("11-64000 TL");

        lblP12.setText("12-125000 TL");

        lblP13.setText("13-250000 TL");

        lblP14.setText("14-500000 TL");

        lblP15.setText("15-1000000 TL");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lblP5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP15, javax.swing.GroupLayout.DEFAULT_SIZE, 133, Short.MAX_VALUE)
                    .addComponent(lblP14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblP6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(75, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblP15)
                .addGap(12, 12, 12)
                .addComponent(lblP14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblP4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblP1)
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnA, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnC, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnD, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblSoru, javax.swing.GroupLayout.PREFERRED_SIZE, 253, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(61, 61, 61)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(47, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblSoru, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnA, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnB, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnC, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnD, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(17, 17, 17))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAActionPerformed
         kontrolEt(btnA.getText()); // TODO add your handling code here:
    }//GEN-LAST:event_btnAActionPerformed

    private void btnBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBActionPerformed
         kontrolEt(btnB.getText()); // TODO add your handling code here:
    }//GEN-LAST:event_btnBActionPerformed

    private void btnCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCActionPerformed
         kontrolEt(btnC.getText()); // TODO add your handling code here:
    }//GEN-LAST:event_btnCActionPerformed

    private void btnDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDActionPerformed
         kontrolEt(btnD.getText()); // TODO add your handling code here:
    }//GEN-LAST:event_btnDActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new OyunEkrani().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnA;
    private javax.swing.JButton btnB;
    private javax.swing.JButton btnC;
    private javax.swing.JButton btnD;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblP1;
    private javax.swing.JLabel lblP10;
    private javax.swing.JLabel lblP11;
    private javax.swing.JLabel lblP12;
    private javax.swing.JLabel lblP13;
    private javax.swing.JLabel lblP14;
    private javax.swing.JLabel lblP15;
    private javax.swing.JLabel lblP2;
    private javax.swing.JLabel lblP3;
    private javax.swing.JLabel lblP4;
    private javax.swing.JLabel lblP5;
    private javax.swing.JLabel lblP6;
    private javax.swing.JLabel lblP7;
    private javax.swing.JLabel lblP8;
    private javax.swing.JLabel lblP9;
    private javax.swing.JLabel lblSoru;
    // End of variables declaration//GEN-END:variables
}
