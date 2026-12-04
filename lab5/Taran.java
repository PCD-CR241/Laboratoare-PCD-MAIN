import java.util.concurrent.*;

// Consumatorul (partea lui Taran Daniel)
// Ia numere impare din depozitul comun (BlockingQueue) pana primeste Z = 5 obiecte.
public class Taran implements Runnable {
    private final int id;

    public Taran(int id) {
        this.id = id;
    }

    @Override
    public void run() {
        try {
            Main.mesaj("Consumator " + id + " asteapta la bariera.");
            Main.bariera.await();

            // fiecare consumator trebuie sa fie indestulat cu Z obiecte
            for (int i = 1; i <= Main.OBIECTE; i++) {
                if (Main.depozit.isEmpty()) {
                    Main.mesaj("Consumator " + id + ": depozitul este GOL, asteapta...");
                }

                // take() blocheaza firul cat timp depozitul e gol
                int numar = Main.depozit.take();
                int total = Main.consumate.incrementAndGet();

                Main.mesaj("Consumator " + id + " a consumat " + numar +
                        " | Proprii: " + i + "/" + Main.OBIECTE +
                        " | In depozit: " + Main.depozit.size() +
                        " | Total: " + total);

                Thread.sleep(150);
            }

            Main.mesaj("Consumator " + id + " a fost indestulat cu " + Main.OBIECTE + " obiecte.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (BrokenBarrierException e) {
            Main.mesaj("Consumator " + id + ": bariera a fost intrerupta.");
        }
    }
}