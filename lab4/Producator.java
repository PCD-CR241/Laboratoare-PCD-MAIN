
public class Producator extends Thread {

    private final Depozit depozit;

    public Producator(Depozit depozit, String nume) {
        super(nume);
        this.depozit = depozit;
    }

    private int numarPar() {
        return 2 * (1 + (int) (Math.random() * 50));
    }

    @Override
    public void run() {
        try {
            while (true) {
                int a = numarPar();
                int b = numarPar();
                boolean pus = depozit.pune(getName(), a, b);
                if (!pus) {
                    break;  
                }
                Thread.sleep((int) (Math.random() * 100));  
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(getName() + " s-a oprit");
    }
}
