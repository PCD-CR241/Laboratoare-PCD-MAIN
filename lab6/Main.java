import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

// Laboratorul 6 - Sincronizarea firelor prin clase de sincronizare, varianta 10
// X = 3 producatori, Y = 3 consumatori, Z = 48 obiecte, D = 8, numere impare, F = 1
public class Main {
    static final int PRODUCATORI = 3;   // X
    static final int CONSUMATORI = 3;   // Y
    static final int Z = 48;            // cate obiecte se produc si se consuma in total
    static final int D = 8;             // dimensiunea depozitului

    // depozitul comun
    static final Deque<Integer> depozit = new ArrayDeque<>(D);

    // lacatul comun si cele doua conditii
    static final ReentrantLock lock = new ReentrantLock();
    static final Condition poateConsuma = lock.newCondition(); // aici asteapta consumatorii
    static final Condition poateProduce = lock.newCondition(); // aici asteapta producatorii

    // true = faza de umplere (produc producatorii), false = faza de golire (consuma consumatorii)
    static boolean umplere = true;

    static int produse = 0;     // total obiecte produse
    static int consumate = 0;   // total obiecte consumate

    public static void main(String[] args) throws InterruptedException {
        Thread[] producatori = new Thread[PRODUCATORI];
        Thread[] consumatori = new Thread[CONSUMATORI];

        for (int i = 0; i < PRODUCATORI; i++) {
            producatori[i] = new Rihter(i + 1);
        }
        for (int i = 0; i < CONSUMATORI; i++) {
            consumatori[i] = new Taran(i + 1);
        }

        // pornim firele
        for (Thread t : producatori) t.start();
        for (Thread t : consumatori) t.start();

        // asteptam terminarea tuturor firelor
        for (Thread t : producatori) t.join();
        for (Thread t : consumatori) t.join();

        System.out.println("=== Gata: au fost produse " + produse + " si consumate " + consumate + " obiecte ===");
    }
}
