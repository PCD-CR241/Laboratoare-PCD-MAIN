import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/*
 * Laboratorul 4, varianta 7 - problema producator / consumator
 * X = 3 producatori, Y = 3 consumatori, Z = 5 obiecte pentru fiecare consumator,
 * D = 6 locuri in depozit, obiectele sunt vocale (char).
 * Fiecare producator produce cate 2 obiecte deodata (F).
 *
 * Fisierul comun (facut impreuna): depozitul, main si fereastra.
 * Producator.java - Manoli Bogdan (aduce in depozit si se sincronizeaza)
 * Consumator.java - Lavreca Artiom (ia din depozit si se sincronizeaza)
 */
public class Lab4 {

    static final int X = 3;   // producatori
    static final int Y = 3;   // consumatori
    static final int Z = 5;   // cate obiecte trebuie sa primeasca fiecare consumator
    static final int D = 6;   // locuri in depozit

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(Lab4::deschideFereastra);

        Depozit depozit = new Depozit(D, Y * Z);
        for (int i = 1; i <= X; i++) {
            new Producator(depozit, i).start();
        }
        for (int i = 1; i <= Y; i++) {
            new Consumator(depozit, i).start();
        }
    }

    // ---------------- fereastra ----------------

    static JLabel[] locuri = new JLabel[D];
    static JLabel stareDepozit;
    static JLabel[] producatori = new JLabel[X];
    static JLabel[] consumatori = new JLabel[Y];
    static JProgressBar[] progres = new JProgressBar[Y];
    static JTextArea jurnal;

    static void deschideFereastra() {
        JFrame f = new JFrame("Laboratorul 4 - varianta 7 - producator / consumator");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setSize(1100, 720);
        f.setLocationRelativeTo(null);

        JPanel radacina = new JPanel(new BorderLayout(10, 10));
        radacina.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        f.setContentPane(radacina);

        JLabel titlu = new JLabel("Lab 4, varianta 7  |  X = " + X + " producatori, Y = " + Y
                + " consumatori, Z = " + Z + ", D = " + D + ", vocale  |  Manoli Bogdan, Lavreca Artiom");
        titlu.setFont(new Font("Segoe UI", Font.BOLD, 15));

        // depozitul: D casute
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
        JPanel depozit = new JPanel(new BorderLayout(10, 0));
        depozit.setBorder(BorderFactory.createTitledBorder("Depozitul (D = " + D + ")"));
        depozit.add(casute, BorderLayout.CENTER);
        depozit.add(stareDepozit, BorderLayout.EAST);

        JPanel sus = new JPanel(new BorderLayout(0, 10));
        sus.add(titlu, BorderLayout.NORTH);
        sus.add(depozit, BorderLayout.CENTER);
        radacina.add(sus, BorderLayout.NORTH);

        // producatori (stanga) si consumatori (dreapta)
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

        // jurnalul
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

    // se apeleaza din interiorul blocului synchronized, deci facem o copie a depozitului
    static void arataDepozit(Depozit d) {
        ArrayList<Character> copie = new ArrayList<>(d.obiecte);
        String stare = d.plin ? "PLIN" : (d.gol ? "GOL" : "");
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

// ---------------- depozitul (resursa comuna) ----------------
class Depozit {

    final int capacitate;        // D
    final int totalDeConsumat;   // Y * Z = conditia de oprire a producatorilor

    // colectie simpla, NEsincronizata; accesul e protejat de blocurile synchronized din fire
    ArrayList<Character> obiecte = new ArrayList<>();

    // variabile binare care descriu starea depozitului
    boolean plin = false;
    boolean gol = true;
    volatile boolean terminat = false;   // true cand toti consumatorii sunt indestulati

    int consumate = 0;

    Depozit(int capacitate, int totalDeConsumat) {
        this.capacitate = capacitate;
        this.totalDeConsumat = totalDeConsumat;
    }

    // se apeleaza dupa fiecare adaugare / scoatere
    void actualizeazaStarea() {
        plin = obiecte.size() >= capacitate;
        gol = obiecte.isEmpty();
    }
}
