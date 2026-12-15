package ui;

import java.util.Locale;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

// 12 aylik degerleri canvas (bos tuval) uzerine yumusak egriyle cizen grafik
public class AylikGrafik extends Pane {
    private static final String[] AYLAR = {"Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem", "Ağu", "Eyl", "Eki", "Kas", "Ara"};
    private static final String[] AY_ADLARI = {"Ocak", "Şubat", "Mart", "Nisan", "Mayıs", "Haziran", "Temmuz", "Ağustos", "Eylül", "Ekim", "Kasım", "Aralık"};
    // cizim alaninin kenar bosluklari (solda tutar yazilari, altta ay isimleri icin yer)
    private static final double SOL = 90, SAG = 20, UST = 44, ALT = 36;

    private Canvas tuval = new Canvas();
    private double[] degerler = new double[12];
    private Color renk = Color.web("#4318FF");
    private String seriAdi = "Gider";
    private int secilenAy = -1; // farenin uzerinde oldugu ay, fare disaridaysa -1

    public AylikGrafik() {
        tuval.setManaged(false); // tuvalin boyutu pane'in boyutunu buyutmesin
        getChildren().add(tuval);
        setPrefSize(500, 300);

        // fare hareket edince hangi ayin ustunde oldugunu bulup yeniden cizer
        tuval.setOnMouseMoved(olay -> {
            int ay = ayBul(olay.getX());
            if(ay != secilenAy) {
                secilenAy = ay;
                ciz();
            }
        });
        tuval.setOnMouseExited(olay -> {
            secilenAy = -1;
            ciz();
        });
    }

    // controller buraya 12 aylik degerleri, rengi ve seri adini verir
    public void veriVer(double[] degerler, Color renk, String seriAdi) {
        this.degerler = degerler;
        this.renk = renk;
        this.seriAdi = seriAdi;
        ciz();
    }

    // pane'in boyutu degisince tuvali de ayni boyuta getirip yeniden cizer
    @Override
    protected void layoutChildren() {
        tuval.setWidth(getWidth());
        tuval.setHeight(getHeight());
        ciz();
    }

    // ayin (0-11) yatay eksendeki orta noktasi
    private double xKonum(int ay) {
        return SOL+(tuval.getWidth()-SOL-SAG) * (ay+0.5) / 12;
    }

    // tutarin dikey eksendeki yeri: 0 en altta, ust sinir en ustte
    private double yKonum(double deger, double ust) {
        double altY = tuval.getHeight() - ALT;
        return altY - (altY- UST) * deger / ust;
    }

    // farenin x konumundan ay numarasini bulur, grafik disindaysa -1
    private int ayBul(double x) {
        double genislik = tuval.getWidth() - SOL - SAG;
        if(x < SOL || x > SOL + genislik) return -1;
        return Math.min(11, (int) ((x-SOL) / (genislik/12)));
    }

    // en buyuk degeri yuvarlak bir sayiya tamamlar: 4700 u 5000, 95000 i 100000 yapar gibi
    private double ustSinirBul(double enBuyuk) {
        if(enBuyuk<=0) return 1000;
        double basamak = Math.pow(10, Math.floor(Math.log10(enBuyuk)));
        return Math.ceil(enBuyuk/basamak) * basamak;
    }

    // grafigin tamamini bastan cizer
    private void ciz() {
        GraphicsContext g = tuval.getGraphicsContext2D();
        double w = tuval.getWidth();
        double h = tuval.getHeight();
        g.clearRect(0, 0, w, h);
        if(w < 150 || h < 150) return;

        double altY = h-ALT;
        double enBuyuk = 0;
        for(double d : degerler)
            if(d > enBuyuk) enBuyuk = d;
        double ust = ustSinirBul(enBuyuk);
        Locale tr = Locale.forLanguageTag("tr-TR");

        // 1- yatay kesikli cizgiler ve soldaki tutarlar
        g.setFont(Font.font("System", FontWeight.BOLD, 13));
        g.setTextAlign(TextAlignment.RIGHT);
        g.setTextBaseline(VPos.CENTER);
        g.setLineWidth(1);
        g.setLineDashes(4, 4);
        for(int i=0; i<=5; i++) {
            double deger = ust * i / 5;
            double y = yKonum(deger, ust);
            g.setStroke(Color.web("#F1E9DE"));
            g.strokeLine(SOL, y, w - SAG, y);
            g.setFill(Color.web("#8A7F98"));
            g.fillText(String.format(tr, "%,.0f ₺", deger), SOL-10, y);
        }

        g.setLineDashes();

        // 2- farenin ustundeki ay icin acik renkli dikey bant
        double ayGenisligi = (w-SOL-SAG) / 12;
        if(secilenAy >= 0) {
            g.setFill(renk.deriveColor(0, 1, 1, 0.08));
            g.fillRoundRect(xKonum(secilenAy) - ayGenisligi / 2 + 6, UST, ayGenisligi - 12, altY - UST, 10, 10);
        }

        // 3- alttaki ay isimleri, secili ay kalin ve koyu
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.TOP);
        for(int i=0; i<12; i++) {
            boolean secili = i == secilenAy;
            g.setFont(Font.font("System", secili ? FontWeight.BOLD : FontWeight.NORMAL, 13));
            g.setFill(secili ? Color.web("#1E1B2E") : Color.web("#8A7F98"));
            g.fillText(AYLAR[i], xKonum(i), altY+12);
        }

        // 4- egrinin alti: yukarida koyu, asagi indikce solan renk
        g.beginPath();
        g.moveTo(xKonum(0), altY);
        g.lineTo(xKonum(0), yKonum(degerler[0], ust));
        egriEkle(g, ust);
        g.lineTo(xKonum(11), altY);
        g.closePath();
        g.setFill(new LinearGradient(0, UST, 0, altY, false, CycleMethod.NO_CYCLE, new Stop(0, renk.deriveColor(0, 1, 1, 0.25)), new Stop(1, renk.deriveColor(0, 1, 1, 0.02))));
        g.fill();

        // 5- egrinin kendisi
        g.beginPath();
        g.moveTo(xKonum(0), yKonum(degerler[0], ust));
        egriEkle(g, ust);
        g.setStroke(renk);
        g.setLineWidth(2.5);
        g.stroke();

        // 6- sol ustte seri adi (ornek: ● Gider)
        g.setFill(renk);
        g.fillOval(SOL, 8, 10, 10);
        g.setFont(Font.font(12));
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.setFill(Color.web("#1E1B2E"));
        g.fillText(seriAdi, SOL+16, 13);

        // 7- fare bir ayin ustundeyse nokta ve bilgi kutusu
        if(secilenAy >= 0) kutuCiz(g, ust, tr);
    }

    // noktalar arasina bezier egrisi ekler: egri her noktadan gecer ama koseler yumusar
    private void egriEkle(GraphicsContext g, double ust) {
        double altY = tuval.getHeight() - ALT;
        for(int i=0; i<11; i++) {
            int once = Math.max(i-1, 0);
            int sonra = Math.min(i+2, 11);
            double x0 = xKonum(once), y0=yKonum(degerler[once], ust);
            double x1 = xKonum(i), y1 = yKonum(degerler[i], ust);
            double x2 = xKonum(i+1), y2=yKonum(degerler[i+1], ust);
            double x3 = xKonum(sonra), y3= yKonum(degerler[sonra], ust);
            // iki kontrol noktasi egriyi komsu noktalara gore buker, altY ile egrinin sifirin altina inmesi engellenir
            double k1x = x1+(x2-x0)/6, k1y=Math.min(altY, y1+(y2-y0)/6);
            double k2x = x2-(x3-x1)/6, k2y=Math.min(altY, y2-(y3-y1)/6);
            g.bezierCurveTo(k1x, k1y, k2x, k2y, x2, y2);
        }
    }

    // secili ayin noktasini ve ustundeki beyaz bilgi kutusunu cizer
    private void kutuCiz(GraphicsContext g, double ust, Locale tr) {
        double x = xKonum(secilenAy);
        double y = yKonum(degerler[secilenAy], ust);

        // beyaz icli renkli nokta
        g.setFill(Color.WHITE);
        g.fillOval(x-6, y-6, 12, 12);
        g.setStroke(renk);
        g.setLineWidth(2.5);
        g.strokeOval(x-6, y-6, 12, 12);

        // kutunun yeri: noktanin ustunde, grafikten tasmayacak sekilde
        double kutuG = 200, kutuY = 60;
        double kx = Math.max(SOL, Math.min(x-kutuG / 2, tuval.getWidth() - SAG - kutuG));
        double ky = y - kutuY - 15;
        if(ky < 0) ky = y + 15;
        g.setFill(Color.web("#1E1B2E", 0.08)); // hafif golge
        g.fillRoundRect(kx+1, ky+3, kutuG, kutuY, 12, 12);
        g.setFill(Color.WHITE);
        g.fillRoundRect(kx, ky, kutuG, kutuY, 12, 12);

        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.TOP);
        g.setFont(Font.font(12));
        g.setFill(Color.web("#8A7F98"));
        g.fillText(AY_ADLARI[secilenAy], kx+12, ky+8);
        g.setFill(renk);
        g.fillOval(kx+12, ky+36, 8, 8);
        g.setFont(Font.font("System", FontWeight.BOLD, 14));
        g.setFill(Color.web("#1E1B2E"));
        g.fillText(seriAdi + "  " + String.format(tr, "%,.2f ₺", degerler[secilenAy]), kx + 25, ky + 30);
    }
}