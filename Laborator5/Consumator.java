import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Consumator implements Runnable {
    private final String nume;
    private final Depozit depozit;
    private final JTextArea consola;
    private final int numarObiecte;
    private final int pauzaMs;

    public Consumator(int numarConsumator, Depozit depozit, JTextArea consola,
                       int numarObiecte) {
        this.nume = "Consumator-" + numarConsumator;
        this.depozit = depozit;
        this.consola = consola;
        this.numarObiecte = numarObiecte;
        this.pauzaMs = 500;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(nume);
        try {
            for (int i = 1; i <= numarObiecte; i++) {
                depozit.take();
                if (i < numarObiecte) {
                    Thread.sleep(pauzaMs);
                }
            }
            afiseaza(nume + " a fost indestulat cu " + numarObiecte + " obiecte.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            afiseaza(nume + " a fost oprit inainte de a consuma toate obiectele.");
            throw new IllegalStateException(nume + " nu a consumat toate obiectele.", e);
        }
    }

    private void afiseaza(String mesaj) {
        SwingUtilities.invokeLater(() -> consola.append(mesaj + "\n"));
    }
}
