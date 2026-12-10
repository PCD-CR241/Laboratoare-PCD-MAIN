public class Producator implements Runnable {

    private final Depozit depozit;
    private final String nume;

    public Producator(Depozit depozit, String nume) {
        this.depozit = depozit;
        this.nume = nume;
    }

    private int numarPar() {
        return 2 * (1 + (int) (Math.random() * 50));
    }

    @Override
    public void run() {
        try {
            while (depozit.maiTrebuieProdus()) {
                depozit.pune(nume, numarPar(), numarPar());
                Thread.sleep((int) (Math.random() * 100));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(nume + " s-a oprit");
    }
}