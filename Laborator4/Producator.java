import java.util.Random;

public class Producator extends Thread {
    private final Depozit depozit;
    private final javax.swing.JTextArea afisaj;
    private final Random random = new Random();
    private final long timpAsteptareMs;

    public Producator(String nume, Depozit depozit,
                      javax.swing.JTextArea afisaj) {
        super(nume);
        this.depozit = depozit;
        this.afisaj = afisaj;
        this.timpAsteptareMs = 300;
    }

    @Override
    public void run() {
        while (!isInterrupted()) {
            try {
                int obiect1 = random.nextInt(100) + 1;
                int obiect2 = random.nextInt(100) + 1;

                depozit.put(obiect1, obiect2);
                Thread.sleep(timpAsteptareMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                afiseaza(getName() + " a fost oprit.");
                return;
            }
        }
    }

    private void afiseaza(String mesaj) {
        javax.swing.SwingUtilities.invokeLater(() -> afisaj.append(mesaj + "\n"));
    }
}
