import java.util.concurrent.ThreadLocalRandom;

public class Producator implements Runnable {
    private final String nume;
    private final Depozit depozit;

    public Producator(int numarProducator, Depozit depozit) {
        if (numarProducator <= 0) {
            throw new IllegalArgumentException("Numarul producatorului trebuie sa fie pozitiv.");
        }
        if (depozit == null) {
            throw new IllegalArgumentException("Depozitul nu poate fi null.");
        }

        this.nume = "Producator-" + numarProducator;
        this.depozit = depozit;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(nume);
        try {
            while (true) {
                int obiect = ThreadLocalRandom.current().nextInt(1, 51) * 2;
                if (!depozit.produce(obiect)) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            depozit.afiseaza(nume + " a fost intrerupt.");
        }
    }
}
