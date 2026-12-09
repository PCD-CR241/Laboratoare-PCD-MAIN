import java.util.Random;

public class Rihter implements Runnable {
    private final int id;
    private final Random random = new Random();

    public Rihter(int id) {
        this.id = id;
    }

    @Override
    public void run() {
        try {
            boolean gata = false;

            while (!gata) {
                for (int i = 0; i < Main.F; i++) {
                    int total = Main.produse.incrementAndGet();
                    if (total > Main.TOTAL_OBIECTE) {
                        Main.produse.decrementAndGet(); 
                        gata = true;
                        break;
                    }

                    int numar = random.nextInt(50) * 2 + 1; 

                    if (Main.depozit.remainingCapacity() == 0) {
                        System.out.println("[Producator " + id + "] Depozitul e PLIN, asteapta...");
                    }

                    
                    Main.depozit.put(numar);

                    System.out.println("[Producator " + id + "] a produs: " + numar +
                            " | Total produse: " + total +
                            " | In depozit: " + Main.depozit.size() + "/" + Main.CAPACITATE);
                }

                Thread.sleep(100);
            }

            System.out.println("Producatorul " + id + " s-a finalizat");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
