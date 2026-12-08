import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Depozit {
    private final int capacitate;
    private final int[] obiecte;
    private int dimensiune;
    private int inceput;
    private int sfarsit;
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

    public void put(int obiect) throws InterruptedException {
        lacat.lock();
        try {
            while (dimensiune >= capacitate) {
                afiseaza("Depozitul este plin (" + dimensiune + "/" + capacitate + "). "
                        + Thread.currentThread().getName() + " asteapta.");
                nuEstePlin.await();
            }

            obiecte[sfarsit] = obiect;
            sfarsit = (sfarsit + 1) % capacitate;
            dimensiune++;

            afiseaza(Thread.currentThread().getName() + " a produs obiectul par: "
                    + obiect + ". Depozit: " + dimensiune + "/" + capacitate);

            nuEsteGol.signal();
        } finally {
            lacat.unlock();
        }
    }

    public void put(int obiect1, int obiect2) throws InterruptedException {
        put(obiect1);
        put(obiect2);
    }

    public int take() throws InterruptedException {
        lacat.lock();
        try {
            while (dimensiune == 0) {
                afiseaza("Depozitul este gol (0/" + capacitate + "). "
                        + Thread.currentThread().getName() + " asteapta.");
                nuEsteGol.await();
            }

            int obiect = obiecte[inceput];
            inceput = (inceput + 1) % capacitate;
            dimensiune--;
            afiseaza(Thread.currentThread().getName() + " a consumat obiectul par: "
                    + obiect + ". Depozit: " + dimensiune + "/" + capacitate);

            nuEstePlin.signal();
            return obiect;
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