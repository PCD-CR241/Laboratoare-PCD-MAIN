import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Consumator extends Thread {
    private final Depozit depozit;
    private final JTextArea consola;
    private final int tintaConsum;

    public Consumator(int index, Depozit depozit, int tintaConsum, JTextArea consola) {
        super("Consumator-" + index);
        this.depozit = depozit;
        this.tintaConsum = tintaConsum;
        this.consola = consola;
    }

    @Override
    public void run() {
        try {
            for (int pas = 1; pas <= tintaConsum; pas++) {
                int valoare = depozit.get();
                Thread.sleep(450);
            }
            SwingUtilities.invokeLater(() ->
                    consola.append(">>> " + getName() + " este indestulat (" + tintaConsum + " obiecte) si a incheiat.\n")
            );
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            SwingUtilities.invokeLater(() ->
                    consola.append("!!! " + getName() + " a fost intrerupt.\n")
            );
        }
    }
}