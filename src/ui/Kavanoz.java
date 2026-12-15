package ui;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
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
        setPrefSize(200, 275); // altlik icin 25 piksel daha uzun
        setMinSize(200, 275);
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

        altlikCiz(g, w, h); // once altlik cizilir, kavanoz onun ustune gelir

        // kavanoz govdesinin yeri ve boyutu: gy boynun bittigi omuz cizgisi, gAlt kavanozun dibi
        double gx = w * 0.10;
        double gy = 52;
        double gw = w * 0.80;
        double gAlt = h - 30; // kavanozun dibi altligin ust yuzunun ortasina oturur
        double gh = gAlt - gy;

        // kavanoza en fazla kac para sigar: her satirda 5 para, satirlar 11 piksel arayla
        int satirdaki = 4;
        int kapasite = satirdaki * (int) ((gh - 40) / 12); // en ust satir omuzlarin altinda kalsin, paralar boyna dayanmasin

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
        kavanozYolu(g, w, gx, gy, gw, gAlt); // paralar sadece kavanoz seklinin icinde gorunsun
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

        // cam govde: kenarlari koyu, ortasi acik tonlu, boylece yuvarlak cam gibi gorunur
        kavanozYolu(g, w, gx, gy, gw, gAlt);
        g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, kapakRengi.deriveColor(0, 1, 1, 0.22)),
                new Stop(0.45, kapakRengi.deriveColor(0, 1, 1, 0.05)),
                new Stop(1, kapakRengi.deriveColor(0, 1, 1, 0.18))));
        g.fill();
        g.setStroke(kapakRengi.deriveColor(0, 1, 1, 0.55));
        g.setLineWidth(2.5);
        g.stroke();

        // parlamalar: solda uzun, sag omuzda kisa beyaz seritler
        g.setFill(Color.web("#FFFFFF", 0.55));
        g.fillRoundRect(gx + 12, gy + 30, 9, gh * 0.55, 9, 9);
        g.setFill(Color.web("#FFFFFF", 0.35));
        g.fillRoundRect(gx + gw - 24, gy + 22, 6, 28, 6, 6);
        // cam dipteki kalinlik cizgisi
        g.setStroke(Color.web("#FFFFFF", 0.6));
        g.setLineWidth(2);
        g.strokeArc(gx + 14, gAlt - 16, gw - 28, 14, 200, 140, ArcType.OPEN);

        // boyun ve agiz halkasi: halkada vida disi gibi iki ince cizgi
        double bx = w * 0.30, bw = w * 0.40;
        g.setFill(kapakRengi.deriveColor(0, 1, 1, 0.18));
        g.fillRect(bx, 44, bw, gy - 44 + 2);
        g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, kapakRengi.deriveColor(0, 1, 1, 0.35)),
                new Stop(0.5, kapakRengi.deriveColor(0, 1, 1, 0.12)),
                new Stop(1, kapakRengi.deriveColor(0, 1, 1, 0.35))));
        g.fillRoundRect(w * 0.27, 33, w * 0.46, 13, 6, 6);
        g.setStroke(kapakRengi.deriveColor(0, 1, 1, 0.55));
        g.setLineWidth(1.5);
        g.strokeRoundRect(w * 0.27, 33, w * 0.46, 13, 6, 6);
        g.setLineWidth(1);
        g.strokeLine(w * 0.29, 37.5, w * 0.71, 37.5);
        g.strokeLine(w * 0.29, 41.5, w * 0.71, 41.5);

        // etiket: kumbaranin renginde, ustunde kumbaranin adi
        g.setFill(kapakRengi);
        g.fillRoundRect(w * 0.15, 2, w * 0.7, 26, 10, 10);
        g.setFill(Color.WHITE);
        g.setFont(Font.font("System", FontWeight.BOLD, 13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(kumbara.adGetir(), w / 2, 15, w * 0.64); // son sayi en fazla genislik: uzun ad etikete sigsin diye daraltilir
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


    // kavanozun oturdugu yuvarlak tahta altlik: golge, yan yuz (kalinlik) ve ustteki elips
    private void altlikCiz(GraphicsContext g, double w, double h) {
        double ax = w * 0.04;   // altlik kavanozdan biraz genis
        double aw = w * 0.92;
        double aUst = h - 30;   // ust yuzun orta cizgisi, kavanozun dibi buraya oturur

        // altligin yere dusen hafif golgesi
        g.setFill(Color.web("#3B2A1A", 0.18));
        g.fillOval(ax + 8, h - 12, aw - 16, 12);

        // yan yuz: ustten asagi koyulasan kahverengi, alt kenari elips
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#B9824F")), new Stop(1, Color.web("#7E5230"))));
        g.fillRect(ax, aUst, aw, 12);
        g.fillOval(ax, aUst + 3, aw, 18);

        // ust yuz: ortasi acik, kenarlari koyu tahta rengi
        g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#D9AE7C")), new Stop(0.5, Color.web("#F3DDBC")), new Stop(1, Color.web("#D2A26E"))));
        g.fillOval(ax, aUst - 9, aw, 18);
        g.setStroke(Color.web("#A9744A", 0.6));
        g.setLineWidth(1);
        g.strokeOval(ax, aUst - 9, aw, 18);
    }

    // kavanoz govdesinin yolunu olusturur: dar boyundan omuzlarla genisler, dibi yuvarlak (doldurmak, cizmek veya kirpmak icin)
    private void kavanozYolu(GraphicsContext g, double w, double gx, double gy, double gw, double gAlt) {
        double bx = w * 0.30, bw = w * 0.40; // boynun sol kenari ve genisligi
        double omuz = gy + 30; // kenarlarin dik inmeye basladigi yer
        double r = 28; // dip koselerinin yuvarlakligi
        g.beginPath();
        g.moveTo(bx, gy);
        g.bezierCurveTo(bx - 4, gy + 14, gx, gy + 8, gx, omuz); // sol omuz
        g.lineTo(gx, gAlt - r);
        g.quadraticCurveTo(gx, gAlt, gx + r, gAlt);
        g.lineTo(gx + gw - r, gAlt);
        g.quadraticCurveTo(gx + gw, gAlt, gx + gw, gAlt - r);
        g.lineTo(gx + gw, omuz);
        g.bezierCurveTo(gx + gw, gy + 8, bx + bw + 4, gy + 14, bx + bw, gy); // sag omuz
        g.closePath();
    }
}
