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
    private static final String[] RENKLER = {"#C9874A", "#CBD2DA", "#E8B931", "#2E9E71", "#F08C2E", "#2F6FDE", "#B04A9A", "#0E9384", "#1B2559"};

    private Canvas tuval = new Canvas();
    private Kumbara kumbara;

    public Kavanoz(Kumbara kumbara) {
        this.kumbara = kumbara;
        tuval.setManaged(false); // tuvalin boyutu pane'in boyutunu buyutmesin
        getChildren().add(tuval);
        setPrefSize(170, 210);
        setMinSize(170, 210);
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

        // paralari tek tek siraya diz: hangi paradan kac tane varsa o kadar
        int sayi=kumbara.paraSayisi();
        int[] parcalar=new int[sayi];
        int k=0;
        for(int s=0; s<Kumbara.DEGERLER.length; s++) {
            for(int a=0; a<kumbara.adetGetir(s); a++) {
                parcalar[k] = s;
                k++;
            }
        }

        // ayni paralar hep ust uste gelmesin diye sabit bir kuralla karistir, her cizimde ayni sonuc cikar
        for(int i=sayi-1; i>0; i--) {
            int j=(i*7919 + 12) % (i+1);
            int gecici=parcalar[i];
            parcalar[i]=parcalar[j];
            parcalar[j]=gecici;
        }

        // paralar sadece govdenin icinde gorunsun
        g.save();
        yuvarlakDortgen(g, gx, gy, gw, gh, 22);
        g.clip();
        // dipten baslayarak her satira 4 para, biraz kaymis ve egik
        for(int i = 0; i < sayi; i++) {
            int satir = i / 4;
            int sutun = i % 4;
            double x = gx + (sutun + 0.5) * gw / 4 + ((i * 13) % 11 - 5);
            double y = gAlt - 14 - satir * 13 - ((i * 7) % 5);
            if(y < gy) break; // kavanoz doldu, fazlasi cizilmez
            double aci = (i * 37) % 60 - 30;
            paraCiz(g, parcalar[i], x, y, aci);
        }
        g.restore();

        // cam: acik mavi yari saydam govde ve kenar cizgisi
        yuvarlakDortgen(g, gx, gy, gw, gh, 22);
        g.setFill(Color.web("#DCEBFA", 0.25));
        g.fill();
        g.setStroke(Color.web("#9DB7D5"));
        g.setLineWidth(2.5);
        g.stroke();
        // sol taraftaki parlama
        g.setFill(Color.web("#FFFFFF", 0.45));
        g.fillRoundRect(gx + 10, gy + 14, 8, gh * 0.6, 8, 8);
        // boyun
        g.setFill(Color.web("#DCEBFA", 0.5));
        g.fillRect(w * 0.3, 26, w * 0.4, gy - 26);
        g.strokeRect(w * 0.3, 26, w * 0.4, gy - 26);
        // mor kapak ve ustundeki para atma yarigi
        g.setFill(Color.web("#4318FF"));
        g.fillRoundRect(w * 0.25, 10, w * 0.5, 18, 6, 6);
        g.setFill(Color.web("#1B2559"));
        g.fillRoundRect(w * 0.42, 16, w * 0.16, 5, 3, 3);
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
            g.fillRoundRect(-24, -12, 48, 24, 4, 4);
            g.setStroke(renk.brighter());
            g.setLineWidth(1);
            g.strokeRoundRect(-21, -9, 42, 18, 3, 3);
            g.setFill(Color.WHITE);
            g.setFont(Font.font("System", FontWeight.BOLD, 9));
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
