// Consumatorul (partea lui Taran Daniel)
// Consuma cate 1 numar impar din depozit.
// Consuma doar dupa ce depozitul a fost umplut (D = 8), pana cand ramane gol.
public class Taran extends Thread {

    public Taran(int id) {
        super("Consumator-" + id);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Main.lock.lock();               // intram in sectiunea critica
                try {
                    // asteptam cat timp producatorii umplu depozitul
                    while (Main.umplere && Main.consumate < Main.Z) {
                        Main.poateConsuma.await();
                    }
                    if (Main.consumate >= Main.Z) {
                        break;                  // s-a consumat tot
                    }

                    int numar = Main.depozit.removeFirst();
                    Main.consumate++;
                    System.out.println("    " + getName() + " a consumat " + numar
                            + " | stoc=" + Main.depozit.size() + "/" + Main.D
                            + " | totalCons=" + Main.consumate);

                    if (Main.depozit.isEmpty()) {
                        System.out.println("<<< Depozitul e gol (0/" + Main.D + ")");
                        Main.umplere = true;            // incepe faza de umplere
                        Main.poateProduce.signalAll();  // trezim producatorii
                    }
                    if (Main.consumate >= Main.Z) {
                        Main.poateConsuma.signalAll();  // trezim ceilalti consumatori ca sa se opreasca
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
