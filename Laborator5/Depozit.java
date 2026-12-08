import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Depozit {
    private final int capacitate;
    private final int[] obiecte;
    private int dimensiune;
    private final JTextArea afisaj;

    private final ReentrantLock lacat = new ReentrantLock(true);
    private final Condition nuEstePlin = lacat.newCondition();
    private final Condition nuEsteGol = lacat.newCondition();

    public Depozit(int capacitate, JTextArea afisaj) {
        this.capacitate = capacitate;
        this.obiecte = new int[capacitate];
        this.afisaj = afisaj;
        afiseaza("Depozitul este gol (0/" + capacitate + ").");
    }

    public void put(int obiect1, int obiect2) throws InterruptedException {
        lacat.lock();
        try {
            while (dimensiune >= capacitate) {
                afiseaza("Depozitul este plin (" + dimensiune + "/" + capacitate + "). "
                        + Thread.currentThread().getName() + " asteapta.");
                nuEstePlin.await();
            }

            obiecte[dimensiune] = obiect1;
            dimensiune++;

            if (dimensiune < capacitate) {
                obiecte[dimensiune] = obiect2;
                dimensiune++;
                afiseaza(Thread.currentThread().getName() + " a produs obiectele pare: "
                        + obiect1 + " si " + obiect2 + ". Depozit: "
                        + dimensiune + "/" + capacitate);
            } else {
                afiseaza(Thread.currentThread().getName() + " a produs obiectul par: "
                        + obiect1 + "; al doilea obiect (" + obiect2
                        + ") s-a pierdut (depozit complet: " + dimensiune + "/" + capacitate + ").");
            }

            nuEsteGol.signalAll();
        } finally {
            lacat.unlock();
        }
    }

    private void afiseaza(String mesaj) {
        SwingUtilities.invokeLater(() -> afisaj.append(mesaj + "\n"));
    }

    public int dimensiune() {
        lacat.lock();
        try {
            return dimensiune;
        } finally {
            lacat.unlock();
        }
    }

    public int capacitate() {
        return capacitate;
    }
}