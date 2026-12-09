import java.util.OptionalInt;

public class Consumator implements Runnable {
    private final String nume;
    private final Depozit depozit;

    public Consumator(int numarConsumator, Depozit depozit) {
        if (numarConsumator <= 0) {
            throw new IllegalArgumentException("Numarul consumatorului trebuie sa fie pozitiv.");
        }
        if (depozit == null) {
            throw new IllegalArgumentException("Depozitul nu poate fi null.");
        }

        this.nume = "Consumator-" + numarConsumator;
        this.depozit = depozit;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(nume);
        try {
            while (!Thread.currentThread().isInterrupted()) {
                OptionalInt obiect = depozit.consuma();
                if (obiect.isEmpty()) {
                    break;
                }
                Thread.sleep(200);
            }
            depozit.afiseaza(nume + " a incheiat consumul.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            depozit.afiseaza(nume + " a fost intrerupt.");
        }
    }
}
