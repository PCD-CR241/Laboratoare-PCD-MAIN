import java.util.ArrayDeque;
import java.util.OptionalInt;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Depozit {
    private final int capacitate;
    private final int totalTinta;
    private final JTextArea consola;
    private final Queue<Integer> obiecte = new ArrayDeque<>();

    private final ReentrantLock lacat = new ReentrantLock(true);
    private final Condition producatoriiPotProduce = lacat.newCondition();
    private final Condition depozitulEstePlin = lacat.newCondition();

    private int totalProdus;
    private int totalConsumat;
    private boolean seConsuma;

    public Depozit(int capacitate, int totalTinta) {
        this(capacitate, totalTinta, null);
    }

    public Depozit(int capacitate, int totalTinta, JTextArea consola) {
        if (capacitate <= 0) {
            throw new IllegalArgumentException("Capacitatea trebuie sa fie pozitiva.");
        }
        if (totalTinta <= 0 || totalTinta % capacitate != 0) {
            throw new IllegalArgumentException(
                    "Totalul trebuie sa fie pozitiv si multiplu al capacitatii.");
        }

        this.capacitate = capacitate;
        this.totalTinta = totalTinta;
        this.consola = consola;
        afiseaza("Depozitul este gol (0/" + capacitate + ").");
    }

    public boolean produce(int obiect) throws InterruptedException {
        if (obiect <= 0 || obiect % 2 != 0) {
            throw new IllegalArgumentException("Obiectul produs trebuie sa fie un numar par pozitiv.");
        }

        lacat.lockInterruptibly();
        try {
            while (seConsuma) {
                afiseaza(Thread.currentThread().getName()
                        + " asteapta: depozitul este plin.");
                producatoriiPotProduce.await();
            }
            if (totalProdus == totalTinta) {
                return false;
            }

            obiecte.add(obiect);
            totalProdus++;
            afiseaza(String.format("%s a produs %d | stoc=%d/%d | totalProdus=%d/%d",
                    Thread.currentThread().getName(), obiect, obiecte.size(), capacitate,
                    totalProdus, totalTinta));

            if (obiecte.size() == capacitate) {
                seConsuma = true;
                afiseaza(String.format(">>> Depozitul este plin (%d/%d).",
                        obiecte.size(), capacitate));
                depozitulEstePlin.signalAll();
            }
            return true;
        } finally {
            lacat.unlock();
        }
    }

    public OptionalInt consuma() throws InterruptedException {
        lacat.lockInterruptibly();
        try {
            while (!seConsuma && totalConsumat < totalTinta) {
                depozitulEstePlin.await();
            }
            if (obiecte.isEmpty()) {
                return OptionalInt.empty();
            }

            int obiect = obiecte.remove();
            totalConsumat++;
            afiseaza(String.format("%s a consumat %d | stoc=%d/%d | totalConsumat=%d/%d",
                    Thread.currentThread().getName(), obiect, obiecte.size(), capacitate,
                    totalConsumat, totalTinta));

            if (obiecte.isEmpty()) {
                afiseaza("<<< Depozitul este gol (0/" + capacitate + ").");
                seConsuma = false;
                producatoriiPotProduce.signalAll();
            }
            return OptionalInt.of(obiect);
        } finally {
            lacat.unlock();
        }
    }

    void afiseaza(String mesaj) {
        if (consola == null) {
            System.out.println(mesaj);
        } else {
            SwingUtilities.invokeLater(() -> consola.append(mesaj + "\n"));
        }
    }
}
