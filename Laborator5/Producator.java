import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.util.concurrent.ThreadLocalRandom;

public class Producator implements Runnable {
    private final String nume;
    private final Depozit depozit;
    private final JTextArea consola;
    private final int pauzaMs;

    public Producator(int numarProducator, Depozit depozit, JTextArea consola) {
        this.nume = "Producator-" + numarProducator;
        this.depozit = depozit;
        this.consola = consola;
        this.pauzaMs = 300;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(nume);
        while (!Thread.currentThread().isInterrupted()) {
            try {
                int numarPar1 = ThreadLocalRandom.current().nextInt(1, 51) * 2;
                int numarPar2 = ThreadLocalRandom.current().nextInt(1, 51) * 2;

                depozit.put(numarPar1, numarPar2);
                Thread.sleep(pauzaMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() ->
                        consola.append(nume + " a fost oprit.\n")
                );
                break;
            }
        }
    }
}