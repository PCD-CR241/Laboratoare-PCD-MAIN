import java.util.ArrayDeque;
import java.util.Queue;

public class Depozit {
    private final int capacitate;
    private final Queue<Integer> obiecte = new ArrayDeque<>();
    private final javax.swing.JTextArea afisaj;

    public Depozit(int capacitate, javax.swing.JTextArea afisaj) {
        this.capacitate = capacitate;
        this.afisaj = afisaj;
        afiseaza("Depozitul este gol (0/" + capacitate + ").");
    }

    public synchronized void puneDoua(int obiect1, int obiect2) throws InterruptedException {
        while (obiecte.size() + 2 > capacitate) {
            afiseaza("Depozitul este plin (" + obiecte.size() + "/" + capacitate + "). "
                    + Thread.currentThread().getName() + " asteapta.");
            wait();
        }

        obiecte.add(obiect1);
        obiecte.add(obiect2);
        afiseaza(Thread.currentThread().getName() + " a produs obiectele "
                + obiect1 + " si " + obiect2 + ". Depozit: "
                + obiecte.size() + "/" + capacitate);

        notifyAll();
    }

    private void afiseaza(String mesaj) {
        javax.swing.SwingUtilities.invokeLater(() -> afisaj.append(mesaj + "\n"));
    }

    public synchronized int dimensiune() {
        return obiecte.size();
    }

    public int capacitate() {
        return capacitate;
    }
}
