import javax.swing.*;
import java.awt.*;
import java.util.Random;

/*
 * Laboratorul 3, varianta 7 - firele Th3 si Th4 (Lavreca Artiom)
 *
 * Th3 - Sarcina 2: sumele produselor numerelor pare doua cate doua,
 *       incepand cautarea si sumarea cu ultimul element. La final afiseaza disciplina.
 * Th4 - Sarcina 4: parcurge de la sfarsit intervalul [456, 1234]. La final afiseaza grupa.
 * Literele textului final apar cu un interval de 100 ms.
 *
 * Sincronizarea Th3 - Th4 (numai metode ale clasei Thread):
 *  1) yield(): Th4, dupa interval, cedeaza procesorul cu Thread.yield() pana cand
 *     Th3 isi termina calculul, apoi afiseaza grupa;
 *  2) sleep(): Th3, dupa calcul, doarme cate 50 ms cu Thread.sleep() pana cand
 *     Th4 a afisat grupa, apoi afiseaza denumirea disciplinei.
 *  (plus isAlive(): niciun fir nu asteapta la infinit dupa un fir care a murit)
 *
 * Rulare: Artiom.main si Bogdan.main pornesc acelasi program comun, cu toate 4 firele
 * (Th3 si Th4 scriu in fereastra lui Bogdan).
 */
public class Artiom {

    static final String GRUPA = "CR-241";
    static final String DISCIPLINA = "Programarea concurenta si distribuita";
    static final int TH4_DE_LA = 1234;
    static final int TH4_PANA_LA = 456;

    // true doar cand programul e pornit din Artiom.main (fereastra proprie)
    static boolean modSeparat = false;

    // tabloul si fereastra proprii (folosite doar in modul separat)
    static int[] a = new int[100];
    static JLabel[] celule = new JLabel[100];
    static JTextArea[] jurnale = new JTextArea[2];   // 0 = Th3, 1 = Th4
    static JLabel[] stari = new JLabel[2];
    static JLabel[] texte = new JLabel[2];
    static JButton butonStart;
    static Thread[] fire = new Thread[2];

    // ---------------- functii ajutatoare (aleg fereastra potrivita) ----------------

    static int[] tablou() {
        return modSeparat ? a : Bogdan.a;
    }

    static int index(String numeFir) {
        return numeFir.equals("Th3") ? 0 : 1;
    }

    // scrie un rand in casuta firului (si in consola)
    static void scrie(String numeFir, String text) {
        if (!modSeparat) {
            Bogdan.scrie(numeFir, text);
            return;
        }
        System.out.println(numeFir + ": " + text);
        SwingUtilities.invokeLater(() -> {
            JTextArea j = jurnale[index(numeFir)];
            j.append(text + "\n");
            j.setCaretPosition(j.getDocument().getLength());
        });
    }

    // afiseaza textul litera cu litera, cate o litera la 100 ms
    static void literaCuLitera(String numeFir, String text) {
        if (!modSeparat) {
            Bogdan.literaCuLitera(numeFir, text);
            return;
        }
        System.out.print(numeFir + ": ");
        for (int i = 0; i < text.length(); i++) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return;
            }
            System.out.print(text.charAt(i));
            String bucata = text.substring(0, i + 1);
            SwingUtilities.invokeLater(() -> texte[index(numeFir)].setText(bucata));
        }
        System.out.println();
    }

    // ---------------- Th3: Sarcina 2, produse pare de la ultimul element ----------------
    static class Th3 extends Thread {

        // devine true cand Th3 a terminat calculul (verificat de Th4 in bucla cu yield())
        private volatile boolean calculTerminat = false;
        private Th4 th4;

        Th3() {
            super("Th3");
        }

        void setTh4(Th4 th4) {
            this.th4 = th4;
        }

        boolean isCalculTerminat() {
            return calculTerminat;
        }

        @Override
        public void run() {
            scrie(getName(), "a pornit (de la ultimul element)");
            int[] a = tablou();

            // 1) alegem numerele pare, de la ultimul element spre primul
            int[] pare = new int[a.length];
            int n = 0;
            for (int i = a.length - 1; i >= 0; i--) {
                if (a[i] % 2 == 0) {
                    pare[n++] = a[i];
                }
            }
            scrie(getName(), n + " numere pare in tablou");

            // 2) le luam cate doua consecutive, le inmultim si adunam produsele
            long sumaProduselor = 0;
            for (int k = 0; k + 1 < n; k += 2) {
                int produs = pare[k] * pare[k + 1];
                sumaProduselor += produs;
                scrie(getName(), pare[k] + " * " + pare[k + 1] + " = " + produs
                        + "   (suma: " + sumaProduselor + ")");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    return;
                }
            }
            if (n % 2 == 1) {
                scrie(getName(), "numarul " + pare[n - 1] + " ramane fara pereche");
            }
            scrie(getName(), "suma finala a produselor: " + sumaProduselor);

            calculTerminat = true;

            // sincronizarea 2: sleep() - Th3 doarme cate 50 ms pana cand Th4 a afisat grupa
            if (th4 != null) {
                scrie(getName(), "a terminat calculul, asteapta cu sleep() ca Th4 sa afiseze grupa");
                while (!th4.isGrupaAfisata() && th4.isAlive()) {
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
                scrie(getName(), "Th4 a afisat grupa, afisez disciplina");
            }

            literaCuLitera(getName(), DISCIPLINA);
            scrie(getName(), "s-a terminat");
        }
    }

    // ---------------- Th4: Sarcina 4, intervalul [456, 1234] de la sfarsit ----------------
    static class Th4 extends Thread {

        // devine true cand Th4 a afisat grupa (verificat de Th3 in bucla cu sleep())
        private volatile boolean grupaAfisata = false;
        private final Th3 th3;

        Th4(Th3 th3) {
            super("Th4");
            this.th3 = th3;
        }

        boolean isGrupaAfisata() {
            return grupaAfisata;
        }

        @Override
        public void run() {
            scrie(getName(), "a pornit (intervalul [" + TH4_PANA_LA + ", " + TH4_DE_LA + "] de la sfarsit)");

            // cate 10 numere pe un rand, cu o pauza de 40 ms dupa fiecare rand
            StringBuilder rand = new StringBuilder();
            int contor = 0;
            for (int i = TH4_DE_LA; i >= TH4_PANA_LA; i--) {
                rand.append(i).append(' ');
                contor++;
                if (contor == 10 || i == TH4_PANA_LA) {
                    scrie(getName(), rand.toString().trim());
                    rand.setLength(0);
                    contor = 0;
                    try {
                        Thread.sleep(40);
                    } catch (InterruptedException e) {
                        return;
                    }
                }
            }

            // sincronizarea 1: yield() - Th4 cedeaza procesorul pana cand Th3 termina calculul
            if (!th3.isCalculTerminat()) {
                scrie(getName(), "a terminat intervalul, asteapta cu yield() calculul lui Th3");
                while (!th3.isCalculTerminat() && th3.isAlive()) {
                    Thread.yield();
                }
            }

            scrie(getName(), "Th3 a terminat calculul, afisez grupa");
            literaCuLitera(getName(), GRUPA);
            grupaAfisata = true;
            scrie(getName(), "s-a terminat");
        }
    }

    // ---------------- pornirea firelor (modul separat) ----------------

    static void genereazaTablou() {
        Random rnd = new Random();
        for (int i = 0; i < a.length; i++) {
            a[i] = rnd.nextInt(100) + 1;
            celule[i].setText(String.valueOf(a[i]));
            celule[i].setBackground(a[i] % 2 == 0 ? new Color(200, 230, 201) : Color.WHITE);
        }
    }

    static void pornesteFirele() {
        genereazaTablou();
        for (int i = 0; i < 2; i++) {
            jurnale[i].setText("");
            texte[i].setText(" ");
        }

        Th3 th3 = new Th3();
        Th4 th4 = new Th4(th3);
        th3.setTh4(th4);           // legatura trebuie facuta inainte de start()

        fire = new Thread[]{th3, th4};
        for (Thread t : fire) {
            t.setDaemon(true);
            t.start();
        }
    }

    // ---------------- fereastra proprie ----------------

    static JPanel panouFir(int i, String titlu, Color culoare) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(culoare, 2),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        JLabel lbTitlu = new JLabel(titlu);
        lbTitlu.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbTitlu.setForeground(culoare);
        stari[i] = new JLabel(" ");
        stari[i].setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel sus = new JPanel(new GridLayout(2, 1));
        sus.add(lbTitlu);
        sus.add(stari[i]);
        p.add(sus, BorderLayout.NORTH);

        jurnale[i] = new JTextArea();
        jurnale[i].setEditable(false);
        jurnale[i].setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        p.add(new JScrollPane(jurnale[i]), BorderLayout.CENTER);

        texte[i] = new JLabel(" ");
        texte[i].setFont(new Font("Segoe UI", Font.BOLD, 20));
        texte[i].setForeground(culoare);
        p.add(texte[i], BorderLayout.SOUTH);
        return p;
    }

    // la rulare, Artiom porneste programul comun (fereastra lui Bogdan cu toate cele 4 fire)
    public static void main(String[] args) {
        Bogdan.main(args);
    }
}
