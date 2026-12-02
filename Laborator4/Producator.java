import java.util.Random;

public class Producator extends Thread {
    private final Depozit depozit;
    private final javax.swing.JTextArea afisaj;
    private final Random random = new Random();
    private final int obiecteProducator;
    private final int marimeLot;
    private final long timpAsteptareMs;

    public Producator(String nume, Depozit depozit,
                      javax.swing.JTextArea afisaj, int obiecteProducator,
                      int marimeLot) {
        super(nume);
        this.depozit = depozit;
        this.afisaj = afisaj;
        this.obiecteProducator = obiecteProducator;
        this.marimeLot = marimeLot;
        this.timpAsteptareMs = 300;
    }

    @Override
    public void run() {
        int obiecteProduse = 0;

        while (obiecteProduse < obiecteProducator) {
            try {
                int obiect1 = random.nextInt(100) + 1;
                int obiect2 = random.nextInt(100) + 1;

                depozit.puneDoua(obiect1, obiect2);
                obiecteProduse += marimeLot;

                Thread.sleep(timpAsteptareMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                afiseaza(getName() + " a fost oprit.");
                return;
            }
        }

        afiseaza(getName() + " a terminat producerea.");
    }

    private void afiseaza(String mesaj) {
        javax.swing.SwingUtilities.invokeLater(() -> afisaj.append(mesaj + "\n"));
    }
}
