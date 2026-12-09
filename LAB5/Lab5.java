import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * Laboratorul 5, varianta 7 - producator / consumator cu un pool de fire (ExecutorService)
 * X = 3 producatori, Y = 3 consumatori, Z = 5 obiecte pentru fiecare consumator,
 * D = 6 locuri in depozit, obiectele sunt vocale (char).
 * Fiecare producator produce cate 2 obiecte deodata (F).
 *
 * Fisierul comun: constantele, depozitul, main si fereastra.
 * Producator5.java - Manoli Bogdan
 * Consumator5.java - Lavreca Artiom
 */
public class Lab5 {

    static final int X = 3;   // producatori
    static final int Y = 3;   // consumatori
    static final int Z = 5;   // cate obiecte primeste fiecare consumator
    static final int D = 6;   // locuri in depozit

    static final int TOTAL_DE_CONSUMAT = Y * Z;                 // 15
    static final int TOTAL_PERECHI = (TOTAL_DE_CONSUMAT + 1) / 2; // 8 perechi = 16 obiecte

    // depozitul: o coada cu loc pentru D obiecte; put() asteapta daca e plina, take() daca e goala
    static final BlockingQueue<Character> depozit = new ArrayBlockingQueue<>(D);

    // contoare comune, sigure pentru mai multe fire
    static final AtomicInteger perechiProduse = new AtomicInteger(0);
    static final AtomicInteger totalProduse = new AtomicInteger(0);
    static final AtomicInteger totalConsumate = new AtomicInteger(0);

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(Lab5::deschideFereastra);

        // pool fix de fire: cate un fir pentru fiecare producator si consumator
        ExecutorService pool = Executors.newFixedThreadPool(X + Y);
        for (int i = 1; i <= X; i++) {
            pool.execute(new Producator5(i));
        }
        for (int i = 1; i <= Y; i++) {
            pool.execute(new Consumator5(i));
        }

        pool.shutdown();                              // nu mai primeste sarcini noi
        pool.awaitTermination(2, TimeUnit.MINUTES);   // asteapta sa se termine toate

        log("========== RAPORT FINAL ==========");
        log("Total produse: " + totalProduse.get() + "   Total consumate: " + totalConsumate.get()
                + "   Ramase in depozit: " + depozit.size());
        log("Pool-ul s-a inchis: isTerminated() = " + pool.isTerminated());
        SwingUtilities.invokeLater(() -> raport.setText("Gata: produse " + totalProduse.get()
                + ", consumate " + totalConsumate.get() + ", ramase in depozit " + depozit.size()
                + "  |  pool inchis"));
    }

    // ---------------- fereastra ----------------

    static JLabel[] locuri = new JLabel[D];
    static JLabel stareDepozit;
    static JLabel raport;
    static JLabel[] producatori = new JLabel[X];
    static JLabel[] consumatori = new JLabel[Y];
    static JProgressBar[] progres = new JProgressBar[Y];
    static JTextArea jurnal;

    static void deschideFereastra() {
        JFrame f = new JFrame("Laboratorul 5 - varianta 7 - pool de fire");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(1100, 740);
        f.setLocationRelativeTo(null);

        JPanel radacina = new JPanel(new BorderLayout(10, 10));
        radacina.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        f.setContentPane(radacina);

        JLabel titlu = new JLabel("Lab 5, varianta 7  |  pool fix de " + (X + Y) + " fire  |  X = " + X
                + ", Y = " + Y + ", Z = " + Z + ", D = " + D + ", vocale  |  Manoli Bogdan, Lavreca Artiom");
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
        panouDepozit.setBorder(BorderFactory.createTitledBorder("Depozitul - BlockingQueue (D = " + D + ")"));
        panouDepozit.add(casute, BorderLayout.CENTER);
        panouDepozit.add(stareDepozit, BorderLayout.EAST);

        JPanel sus = new JPanel(new BorderLayout(0, 10));
        sus.add(titlu, BorderLayout.NORTH);
        sus.add(panouDepozit, BorderLayout.CENTER);
        radacina.add(sus, BorderLayout.NORTH);

        JPanel stanga = new JPanel(new GridLayout(X, 1, 0, 6));
        stanga.setBorder(BorderFactory.createTitledBorder("Producatori (Manoli Bogdan)"));
        for (int i = 0; i < X; i++) {
            producatori[i] = new JLabel("Producator " + (i + 1) + ": in asteptarea pornirii");
            producatori[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            stanga.add(producatori[i]);
        }
        JPanel dreapta = new JPanel(new GridLayout(Y, 1, 0, 6));
        dreapta.setBorder(BorderFactory.createTitledBorder("Consumatori (Lavreca Artiom)"));
        for (int i = 0; i < Y; i++) {
            consumatori[i] = new JLabel("Consumator " + (i + 1) + ": in asteptarea pornirii");
            consumatori[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            progres[i] = new JProgressBar(0, Z);
            progres[i].setStringPainted(true);
            progres[i].setString("0 / " + Z);
            JPanel rand = new JPanel(new BorderLayout(0, 2));
            rand.add(consumatori[i], BorderLayout.NORTH);
            rand.add(progres[i], BorderLayout.CENTER);
            dreapta.add(rand);
        }
        JPanel mijloc = new JPanel(new GridLayout(1, 2, 10, 0));
        mijloc.add(stanga);
        mijloc.add(dreapta);
        mijloc.setPreferredSize(new Dimension(0, 200));

        jurnal = new JTextArea();
        jurnal.setEditable(false);
        jurnal.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(jurnal);
        scroll.setBorder(BorderFactory.createTitledBorder("Jurnal (in paranteze: firul din pool care executa sarcina)"));

        raport = new JLabel(" ");
        raport.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JPanel centru = new JPanel(new BorderLayout(0, 10));
        centru.add(mijloc, BorderLayout.NORTH);
        centru.add(scroll, BorderLayout.CENTER);
        centru.add(raport, BorderLayout.SOUTH);
        radacina.add(centru, BorderLayout.CENTER);

        f.setVisible(true);
    }

    // ---------------- metode apelate de sarcini ----------------

    static void log(String text) {
        System.out.println(text);
        SwingUtilities.invokeLater(() -> {
            jurnal.append(text + "\n");
            jurnal.setCaretPosition(jurnal.getDocument().getLength());
        });
    }

    static void arataDepozit() {
        ArrayList<Character> copie = new ArrayList<>(depozit);
        SwingUtilities.invokeLater(() -> {
            for (int i = 0; i < D; i++) {
                if (i < copie.size()) {
                    locuri[i].setText(String.valueOf(copie.get(i)));
                    locuri[i].setBackground(new Color(255, 236, 179));
                } else {
                    locuri[i].setText("");
                    locuri[i].setBackground(Color.WHITE);
                }
            }
            String stare = copie.size() == D ? "PLIN" : (copie.isEmpty() ? "GOL" : "");
            stareDepozit.setText("Depozit: " + copie.size() + " / " + D + "   " + stare);
            stareDepozit.setForeground(stare.equals("PLIN") ? new Color(198, 40, 40)
                    : stare.equals("GOL") ? new Color(21, 101, 192) : Color.BLACK);
        });
    }

    static void producator(int nr, String text) {
        SwingUtilities.invokeLater(() -> producatori[nr - 1].setText("Producator " + nr + ": " + text));
    }

    static void consumator(int nr, int primite, String text) {
        SwingUtilities.invokeLater(() -> {
            consumatori[nr - 1].setText("Consumator " + nr + ": " + text);
            progres[nr - 1].setValue(primite);
            progres[nr - 1].setString(primite + " / " + Z);
        });
    }
}
