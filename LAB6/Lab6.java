import javax.swing.*;
import java.awt.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/*
 * Laboratorul 6, varianta 7 - producator / consumator cu clase de sincronizare
 * X = 3 producatori, Y = 3 consumatori, Z = 42 obiecte produse si consumate in total,
 * D = 6 locuri in depozit, obiectele sunt vocale (char), F = 1 obiect pe productie.
 * Regula: producatorii umplu depozitul pana e PLIN, abia apoi consumatorii il golesc
 * pana e GOL, apoi iar producatorii, s.a.m.d. (42 = 7 cicluri x 6).
 *
 * Fisierul comun: constantele, depozitul, main si fereastra.
 * Producator6.java - Manoli Bogdan (productie + sincronizarea producatorului)
 * Consumator6.java - Lavreca Artiom (consum + sincronizarea consumatorului)
 */
public class Lab6 {

    static final int X = 3;    // producatori
    static final int Y = 3;    // consumatori
    static final int Z = 42;   // obiecte produse si consumate in total
    static final int D = 6;    // locuri in depozit

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(Lab6::deschideFereastra);

        Depozit6 depozit = new Depozit6();
        Thread[] fire = new Thread[X + Y];
        for (int i = 0; i < X; i++) {
            fire[i] = new Producator6(depozit, i + 1);
        }
        for (int i = 0; i < Y; i++) {
            fire[X + i] = new Consumator6(depozit, i + 1);
        }
        for (Thread t : fire) {
            t.start();
        }
        for (Thread t : fire) {
            t.join();                 // asteptam sa se termine toate firele
        }

        log("========== GATA ==========");
        log("Produse: " + depozit.produse + "   Consumate: " + depozit.consumate
                + "   Cicluri umplere/golire: " + depozit.cicluri);
        SwingUtilities.invokeLater(() -> faza.setText("GATA: " + depozit.produse + " produse, "
                + depozit.consumate + " consumate, " + depozit.cicluri + " cicluri"));
    }

    // ---------------- fereastra ----------------

    static JLabel[] locuri = new JLabel[D];
    static JLabel stareDepozit;
    static JLabel faza;
    static JProgressBar barProduse;
    static JProgressBar barConsumate;
    static JLabel[] producatori = new JLabel[X];
    static JLabel[] consumatori = new JLabel[Y];
    static JTextArea jurnal;

    static void deschideFereastra() {
        JFrame f = new JFrame("Laboratorul 6 - varianta 7 - ReentrantLock si Condition");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(1100, 760);
        f.setLocationRelativeTo(null);

        JPanel radacina = new JPanel(new BorderLayout(10, 10));
        radacina.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        f.setContentPane(radacina);

        JLabel titlu = new JLabel("Lab 6, varianta 7  |  X = " + X + ", Y = " + Y + ", Z = " + Z
                + ", D = " + D + ", vocale  |  Manoli Bogdan, Lavreca Artiom");
        titlu.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JPanel casute = new JPanel(new GridLayout(1, D, 6, 6));
        for (int i = 0; i < D; i++) {
            locuri[i] = new JLabel("", SwingConstants.CENTER);
            locuri[i].setOpaque(true);
            locuri[i].setBackground(Color.WHITE);
            locuri[i].setFont(new Font("Segoe UI", Font.BOLD, 28));
            locuri[i].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            locuri[i].setPreferredSize(new Dimension(70, 70));
            casute.add(locuri[i]);
        }
        stareDepozit = new JLabel("Depozit: 0 / " + D + "   GOL");
        stareDepozit.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JPanel panouDepozit = new JPanel(new BorderLayout(10, 0));
        panouDepozit.setBorder(BorderFactory.createTitledBorder("Depozitul (D = " + D + ")"));
        panouDepozit.add(casute, BorderLayout.CENTER);
        panouDepozit.add(stareDepozit, BorderLayout.EAST);

        faza = new JLabel("Faza: UMPLERE - produc producatorii");
        faza.setFont(new Font("Segoe UI", Font.BOLD, 18));
        faza.setForeground(new Color(46, 125, 50));

        barProduse = new JProgressBar(0, Z);
        barProduse.setStringPainted(true);
        barProduse.setString("Produse: 0 / " + Z);
        barConsumate = new JProgressBar(0, Z);
        barConsumate.setStringPainted(true);
        barConsumate.setString("Consumate: 0 / " + Z);
        JPanel bare = new JPanel(new GridLayout(1, 2, 10, 0));
        bare.add(barProduse);
        bare.add(barConsumate);

        bare.setPreferredSize(new Dimension(0, 26));
        JPanel infoFaza = new JPanel(new BorderLayout(0, 6));
        infoFaza.add(faza, BorderLayout.NORTH);
        infoFaza.add(bare, BorderLayout.CENTER);

        JPanel sus = new JPanel(new BorderLayout(0, 8));
        sus.add(titlu, BorderLayout.NORTH);
        sus.add(panouDepozit, BorderLayout.CENTER);
        sus.add(infoFaza, BorderLayout.SOUTH);
        radacina.add(sus, BorderLayout.NORTH);

        JPanel stanga = new JPanel(new GridLayout(X, 1, 0, 6));
        stanga.setBorder(BorderFactory.createTitledBorder("Producatori (Manoli Bogdan)"));
        for (int i = 0; i < X; i++) {
            producatori[i] = new JLabel("Producator " + (i + 1) + ": porneste");
            producatori[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            stanga.add(producatori[i]);
        }
        JPanel dreapta = new JPanel(new GridLayout(Y, 1, 0, 6));
        dreapta.setBorder(BorderFactory.createTitledBorder("Consumatori (Lavreca Artiom)"));
        for (int i = 0; i < Y; i++) {
            consumatori[i] = new JLabel("Consumator " + (i + 1) + ": porneste");
            consumatori[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            dreapta.add(consumatori[i]);
        }
        JPanel mijloc = new JPanel(new GridLayout(1, 2, 10, 0));
        mijloc.add(stanga);
        mijloc.add(dreapta);
        mijloc.setPreferredSize(new Dimension(0, 150));

        jurnal = new JTextArea();
        jurnal.setEditable(false);
        jurnal.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(jurnal);
        scroll.setBorder(BorderFactory.createTitledBorder("Jurnal"));

        JPanel centru = new JPanel(new BorderLayout(0, 10));
        centru.add(mijloc, BorderLayout.NORTH);
        centru.add(scroll, BorderLayout.CENTER);
        radacina.add(centru, BorderLayout.CENTER);

        f.setVisible(true);
    }

    // ---------------- metode apelate de fire ----------------

    static void log(String text) {
        System.out.println(text);
        SwingUtilities.invokeLater(() -> {
            jurnal.append(text + "\n");
            jurnal.setCaretPosition(jurnal.getDocument().getLength());
        });
    }

    // se apeleaza cand firul tine lacatul, deci facem o copie a datelor
    static void arataDepozit(Depozit6 d) {
        ArrayList<Character> copie = new ArrayList<>(d.obiecte);
        boolean umplere = d.umplere;
        int produse = d.produse, consumate = d.consumate;
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < D; i++) {
                boolean ocupat = i < copie.size();
                locuri[i].setText(ocupat ? String.valueOf(copie.get(i)) : "");
                locuri[i].setBackground(ocupat ? new Color(255, 236, 179) : Color.WHITE);
            }
            String stare = copie.size() == D ? "PLIN" : (copie.isEmpty() ? "GOL" : "");
            stareDepozit.setText("Depozit: " + copie.size() + " / " + D + "   " + stare);
            faza.setText(umplere ? "Faza: UMPLERE - produc producatorii"
                                 : "Faza: GOLIRE - consuma consumatorii");
            faza.setForeground(umplere ? new Color(46, 125, 50) : new Color(198, 40, 40));
            barProduse.setValue(produse);
            barProduse.setString("Produse: " + produse + " / " + Z);
            barConsumate.setValue(consumate);
            barConsumate.setString("Consumate: " + consumate + " / " + Z);
        });
    }

    static void producator(int nr, String text) {
        SwingUtilities.invokeLater(() -> producatori[nr - 1].setText("Producator " + nr + ": " + text));
    }

    static void consumator(int nr, String text) {
        SwingUtilities.invokeLater(() -> consumatori[nr - 1].setText("Consumator " + nr + ": " + text));
    }
}

// ---------------- depozitul (resursa comuna) ----------------
class Depozit6 {

    // colectie simpla; e protejata de lacatul de mai jos
    final ArrayDeque<Character> obiecte = new ArrayDeque<>(Lab6.D);

    // clasele de sincronizare: un lacat si doua conditii (doua "sali de asteptare")
    final ReentrantLock lacat = new ReentrantLock(true);         // true = corect, pe rand
    final Condition poateProduce = lacat.newCondition();         // aici asteapta producatorii
    final Condition poateConsuma = lacat.newCondition();         // aici asteapta consumatorii

    boolean umplere = true;     // true = faza producatorilor, false = faza consumatorilor
    boolean gata = false;       // true cand s-au produs si consumat toate cele Z obiecte
    int produse = 0;
    int consumate = 0;
    int cicluri = 0;
}
