package ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import managers.Kumbara;

// bir kumbarayi cam kavanoz olarak cizer, icine atilan madeni ve kagit paralar dipten baslayarak yigilir
public class Kavanoz extends Pane {
    // her paranin rengi, Kumbara.DEGERLER ile ayni sirada: 1, 5, 10 TL madeni, 20 - 1000 Tl kagit
    public static final String[] RENKLER = {"#C9874A", "#CBD2DA", "#E8B931", "#2E9E71", "#F08C2E", "#2F6FDE", "#B04A9A", "#0E9384", "#1B2559"};

    // kapak ve cam icin renk secenekleri, her kumbara adina gore bunlardan birini alir
    private static final String[] KAPAK_RENKLERI = {"#4318FF", "#DD2590", "#F79009", "#0E9384", "#1570EF", "#2E9E71", "#D92D20", "#7A5AF8"};

    private Color kapakRengi;

    private Canvas tuval = new Canvas();
    private Kumbara kumbara;

    public Kavanoz(Kumbara kumbara) {
        this.kumbara = kumbara;

        // renk kumbaranin adindan hesaplanir: kumbaralar farkli renklerde olur ama ayni kumbara her acilista ayni renkte kalir
        kapakRengi = Color.web(KAPAK_RENKLERI[Math.abs(kumbara.adGetir().hashCode()) % KAPAK_RENKLERI.length]);

        tuval.setManaged(false); // tuvalin boyutu pane'in boyutunu buyutmesin
        getChildren().add(tuval);
        setPrefSize(200, 250);
        setMinSize(200, 250);
    }

    // kumbaraya para atilinca kavanozu yeniden cizmek icin
    public void yenile() {
        ciz();
    }

    // pane'in boyutu degisince tuvali de ayni boyuta getirip yeniden cizer
    @Override
    protected void layoutChildren() {
        tuval.setWidth(getWidth());
        tuval.setHeight(getHeight());
        ciz();
    }

    // kavanozun tamamini bastan cizer
    private void ciz() {
        GraphicsContext g = tuval.getGraphicsContext2D();
        double w = tuval.getWidth();
        double h = tuval.getHeight();
        g.clearRect(0, 0, w, h);
        if(w < 50 || h < 50) return;

        // kavanoz govdesinin yeri ve boyutu
        double gx=w * 0.12;
        double gy = 40;
        double gw= w * 0.76;
        double gAlt=h-6;
        double gh=gAlt-gy;

        // kavanoza en fazla kac para sigar: her satirda 5 para, satirlar 11 piksel arayla
        int satirdaki = 4;
        int kapasite = satirdaki * (int) ((gh - 10) / 12);

        // cizilecek paralari sec: buyuk paradan kucuge dogru, kavanoz dolana kadar
        // kavanoz tasarsa kucuk madeni paralar cizilmez, attigin buyuk paralar her zaman gorunur
        int sayi = Math.min(kumbara.paraSayisi(), kapasite);
        int[] parcalar = new int[sayi];
        int k = 0;
        for(int s = Kumbara.DEGERLER.length - 1; s >= 0 && k < sayi; s--) {
            for(int a = 0; a < kumbara.adetGetir(s) && k < sayi; a++) {
                parcalar[k] = s;
                k++;
            }
        }
        // ayni paralar hep ust uste gelmesin diye sabit bir kuralla karistir, her cizimde ayni sonuc cikar
        for(int i = sayi - 1; i > 0; i--) {
            int j = (i * 7919 + 13) % (i + 1);
            int gecici = parcalar[i];
            parcalar[i] = parcalar[j];
            parcalar[j] = gecici;
        }

        // paralar sadece govdenin icinde gorunsun
        g.save();
        yuvarlakDortgen(g, gx, gy, gw, gh, 22);
        g.clip();
        // dipten baslayarak her satira 5 para, biraz kaymis ve egik
        for(int i = 0; i < sayi; i++) {
            int satir = i / satirdaki;
            int sutun = i % satirdaki;

            // paranin merkezi kavanoz kenarindan en az yarim kagit para (22 piksel) iceride kalir, boylece cama carpip kesilmez
            double x = gx + 22 + sutun * (gw - 44) / (satirdaki - 1) + ((i * 13) % 9 - 4);
            double y = gAlt - 14 - satir * 12 - ((i * 7) % 5);

            double aci = (i * 37) % 40 - 20;
            paraCiz(g, parcalar[i], x, y, aci);
        }
        g.restore();

        // cam: kumbaranin renginde cok hafif tonlu govde ve kenar cizgisi
        yuvarlakDortgen(g, gx, gy, gw, gh, 22);
        g.setFill(kapakRengi.deriveColor(0, 1, 1, 0.10));
        g.fill();
        g.setStroke(kapakRengi.deriveColor(0, 1, 1, 0.55));
        g.setLineWidth(2.5);
        g.stroke();
        // sol taraftaki parlama
        g.setFill(Color.web("#FFFFFF", 0.45));
        g.fillRoundRect(gx + 10, gy + 14, 8, gh * 0.6, 8, 8);
        // boyun
        g.setFill(kapakRengi.deriveColor(0, 1, 1, 0.15));
        g.fillRect(w * 0.3, 26, w * 0.4, gy - 26);
        g.strokeRect(w * 0.3, 26, w * 0.4, gy - 26);
        // kapak: kumbaranin renginde, ustunde kumbaranin adi
        g.setFill(kapakRengi);
        g.fillRoundRect(w * 0.15, 4, w * 0.7, 26, 8, 8);
        g.setFill(Color.WHITE);
        g.setFont(Font.font("System", FontWeight.BOLD, 13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(kumbara.adGetir(), w / 2, 17, w * 0.64); // son sayi en fazla genislik: uzun ad kapaga sigsin diye daraltilir
    }

    // verilen siradaki parayi (x, y) noktasina, verilen aciyla egik olarak cizer
    private void paraCiz(GraphicsContext g, int sira, double x, double y, double aci) {
        Color renk = Color.web(RENKLER[sira]);
        String yazi = String.valueOf(Kumbara.DEGERLER[sira]);
        g.save();
        g.translate(x, y);
        g.rotate(aci);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);

        if(Kumbara.madeniMi(sira)) {
            // madeni para: dolu daire, koyu kenar, ic halka ve ortada degeri
            double r = 9 + sira * 1.5; // 1 TL en kucuk, 10 TL en buyuk
            g.setFill(renk);
            g.fillOval(-r, -r, 2 * r, 2 * r);
            g.setStroke(renk.darker());
            g.setLineWidth(1.5);
            g.strokeOval(-r, -r, 2 * r, 2 * r);
            g.strokeOval(-r + 2.5, -r + 2.5, 2 * r - 5, 2 * r - 5);
            g.setFill(renk.darker().darker());
            g.setFont(Font.font("System", FontWeight.BOLD, r * 0.9));
            g.fillText(yazi, 0, 0);
        }else {
            // kagit para: hepsi ayni boyda, rengi farkli, ic cerceve ve ortada degeri
            g.setFill(renk);

            g.fillRoundRect(-21, -10.5, 42, 21, 4, 4);
            g.setStroke(renk.brighter());
            g.setLineWidth(1);
            g.strokeRoundRect(-18.5, -8, 37, 16, 3, 3);
            g.setFill(Color.WHITE);
            g.setFont(Font.font("System", FontWeight.BOLD, 8.5));

            g.fillText(yazi + " TL", 0, 0);
        }
        g.restore();
    }

    // koseleri yuvarlak bir dortgen yolu olusturur (doldurmak, cizmek veya kirpmak icin)
    private void yuvarlakDortgen(GraphicsContext g, double x, double y, double w, double h, double r) {
        g.beginPath();
        g.moveTo(x + r, y);
        g.lineTo(x + w - r, y);
        g.quadraticCurveTo(x + w, y, x + w, y + r);
        g.lineTo(x + w, y + h - r);
        g.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
        g.lineTo(x + r, y + h);
        g.quadraticCurveTo(x, y + h, x, y + h - r);
        g.lineTo(x, y + r);
        g.quadraticCurveTo(x, y, x + r, y);
        g.closePath();
    }
}
