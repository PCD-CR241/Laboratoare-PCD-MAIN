import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    static final int PRODUCATORI = 3;   
    static final int CONSUMATORI = 3;   
    static final int OBIECTE = 5;       
    static final int CAPACITATE = 2;    
    static final int F = 2;             

    static final int TOTAL_OBIECTE = OBIECTE * CONSUMATORI; 

    
    static final BlockingQueue<Integer> depozit = new ArrayBlockingQueue<>(CAPACITATE);

    
    static final AtomicInteger produse = new AtomicInteger(0);
    static final AtomicInteger consumate = new AtomicInteger(0);

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(PRODUCATORI + CONSUMATORI);

        for (int i = 1; i <= PRODUCATORI; i++) {
            executor.execute(new Rihter(i));
        }

        for (int i = 1; i <= CONSUMATORI; i++) {
            executor.execute(new Taran(i));
        }

        executor.shutdown();

        try {
            executor.awaitTermination(60, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n========== RAPORT FINAL ==========");
        System.out.println("Total produse: " + produse.get());
        System.out.println("Total consumate: " + consumate.get());
        System.out.println("Ramase in depozit: " + depozit.size());
        System.out.println("==================================");
    }
}
