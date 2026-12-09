import java.util.Random;

// Producatorul (partea lui Rihter Marius-Damian)
// Produce cate 1 numar impar (F = 1) si il pune in depozit.
// Produce doar in faza de umplere, pana cand depozitul e plin (D = 8).
public class Rihter extends Thread {
    private final Random rnd = new Random();

    public Rihter(int id) {
        super("Producator-" + id);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Main.lock.lock();               // intram in sectiunea critica
                try {
                    // asteptam cat timp consumatorii golesc depozitul
                    while (!Main.umplere && Main.produse < Main.Z) {
                        Main.poateProduce.await();
                    }
                    if (Main.produse >= Main.Z) {
                        break;                  // s-a produs tot
                    }

                    int numar = rnd.nextInt(50) * 2 + 1;   // numar impar 1..99
                    Main.depozit.addLast(numar);
                    Main.produse++;
                    System.out.println(getName() + " a produs " + numar
                            + " | stoc=" + Main.depozit.size() + "/" + Main.D
                            + " | totalProd=" + Main.produse);

                    if (Main.depozit.size() == Main.D) {
                        System.out.println(">>> Depozitul e plin (" + Main.D + "/" + Main.D + ")");
                        Main.umplere = false;           // incepe faza de golire
                        Main.poateConsuma.signalAll();  // trezim consumatorii
                    }
                } finally {
                    Main.lock.unlock();         // eliberam lacatul
                }
                Thread.sleep(100);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(getName() + " s-a terminat");
    }
}
