/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laborator6;
/*
 *
 * @author 
 */
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/*
 * Lucrarea de laborator nr. 6 - Varianta 3
 * X = 4 producători, Y = 3 consumatori, Z = 50 obiecte, D = 10 (dimensiunea depozitului),
 * tipul obiectelor: vocale. F = 1 (fiecare producător produce câte 1 obiect o dată).
 *
 * Regula: producătorii umplu depozitul până la D obiecte (faza UMPLERE);
 * consumatorii nu pot consuma până când depozitul nu e plin; apoi consumatorii
 * îl golesc complet (faza GOLIRE); producătorii nu pot produce până când depozitul nu e gol.
 * Ciclul se repetă până se produc și se consumă Z obiecte.
 *
 * Sincronizare: ReentrantLock (excludere mutuală) + două Condition
 * (poateProduce / poateConsuma) pentru așteptarea condiționată,
 * ExecutorService (pool de fire) și CountDownLatch (așteptarea terminării).
 */
public class laborator6 {

    static final int X = 4;   // producători
    static final int Y = 3;   // consumatori
    static final int Z = 50;  // total obiecte
    static final int D = 10;  // capacitatea depozitului
    static final char[] VOCALE = {'A', 'E', 'I', 'O', 'U'};

    enum Faza { UMPLERE, GOLIRE }

    // ===================== Resursa comună =====================
    static class Depozit {
        private final Deque<Character> buffer = new ArrayDeque<>(D);
        private final ReentrantLock lock = new ReentrantLock(true); // lacăt echitabil
        private final Condition poateProduce = lock.newCondition();  // producătorii așteaptă aici
        private final Condition poateConsuma = lock.newCondition();  // consumatorii așteaptă aici

        private Faza faza = Faza.UMPLERE;
        private int totalProduse = 0;
        private int totalConsumate = 0;

        // ---------- Sincronizarea producătorului (membrul 1) ----------
        // Depune o vocală; întoarce false când s-au produs deja Z obiecte. */
        boolean pune(String nume, char vocala) throws InterruptedException {
            lock.lock();
            try {
                while (faza != Faza.UMPLERE && totalProduse < Z) {
                    poateProduce.await();          // depozitul nu e încă gol -> așteaptă
                }
                if (totalProduse >= Z) return false;

                buffer.addLast(vocala);
                totalProduse++;
                System.out.printf("%-13s a produs   '%c' | stoc = %2d/%d | total produse   = %2d%n",
                        nume, vocala, buffer.size(), D, totalProduse);

                if (buffer.size() == D || totalProduse == Z) {
                    if (buffer.size() == D)
                        System.out.printf(">>> Depozitul e PLIN (%d/%d) -> consumatorii pot consuma%n", D, D);
                    faza = Faza.GOLIRE;
                    poateConsuma.signalAll();      // trezește consumatorii
                }
                if (totalProduse == Z) poateProduce.signalAll(); // eliberează producătorii rămași
                return true;
            } finally {
                lock.unlock();
            }
        }

        // ---------- Sincronizarea consumatorului (membrul 2) ----------
        // Extrage o vocală; întoarce null când s-au consumat deja Z obiecte. */
        Character ia(String nume) throws InterruptedException {
            lock.lock();
            try {
                while (faza != Faza.GOLIRE && totalConsumate < Z) {
                    poateConsuma.await();          // depozitul nu e încă plin -> așteaptă
                }
                if (totalConsumate >= Z) return null;
                char vocala = buffer.removeFirst();
                totalConsumate++;
                System.out.printf("%-13s a consumat '%c' | stoc = %2d/%d | total consumate = %2d%n",
                        nume, vocala, buffer.size(), D, totalConsumate);

                if (buffer.isEmpty()) {
                    System.out.printf("<<< Depozitul e GOL (0/%d)%s%n", D,
                            totalConsumate < Z ? " -> producatorii pot produce" : "");
                    if (totalConsumate < Z) {
                        faza = Faza.UMPLERE;
                        poateProduce.signalAll();  // trezește producătorii
                    } else {
                        poateConsuma.signalAll();  // eliberează consumatorii rămași
                        poateProduce.signalAll();
                    }
                }
                return vocala;
            } finally {
                lock.unlock();
            }
        }
    }

    // ===================== Producător =====================
    static class Producator implements Runnable {
        private final Depozit depozit;
        private final String nume;
        private final CountDownLatch gata;
        private final Random rnd = new Random();
        private int produse = 0;

        Producator(Depozit d, String nume, CountDownLatch gata) {
            this.depozit = d; this.nume = nume; this.gata = gata;
        }

        @Override public void run() {
            try {
                while (true) {
                    char v = VOCALE[rnd.nextInt(VOCALE.length)]; // F = 1 obiect aleator
                    if (!depozit.pune(nume, v)) break;
                    produse++;
                    Thread.sleep(20 + rnd.nextInt(60));          // simulează timpul de producere
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                System.out.printf("--- %s si-a terminat lucrul (a produs %d obiecte)%n", nume, produse);
                gata.countDown();
            }
        }
    }

    // ===================== Consumator =====================
    static class Consumator implements Runnable {
        private final Depozit depozit;
        private final String nume;
        private final CountDownLatch gata;
        private final Random rnd = new Random();
        private int consumate = 0;

        Consumator(Depozit d, String nume, CountDownLatch gata) {
            this.depozit = d; this.nume = nume; this.gata = gata;
        }

        @Override public void run() {
            try {
                while (depozit.ia(nume) != null) {
                    consumate++;
                    Thread.sleep(30 + rnd.nextInt(70));          // simulează timpul de consum
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                System.out.printf("--- %s si-a terminat lucrul (a consumat %d obiecte)%n", nume, consumate);
                gata.countDown();
            }
        }
    }

    // ===================== main =====================
    public static void main(String[] args) throws InterruptedException {
        System.out.printf("Varianta 3: X=%d producători, Y=%d consumatori, Z=%d, D=%d, obiecte: vocale%n%n",
                X, Y, Z, D);
        System.out.printf("<<< Depozitul e GOL (0/%d) -> incepe umplerea%n", D);

        Depozit depozit = new Depozit();
        CountDownLatch gata = new CountDownLatch(X + Y);
        ExecutorService pool = Executors.newFixedThreadPool(X + Y);

        for (int i = 1; i <= X; i++) pool.execute(new Producator(depozit, "Producator-" + i, gata));
        for (int i = 1; i <= Y; i++) pool.execute(new Consumator(depozit, "Consumator-" + i, gata));

        gata.await();               // așteaptă terminarea tuturor firelor
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        System.out.printf("%n=== Gata: au fost produse %d si consumate %d vocale in %d cicluri UMPLERE -> GOLIRE ===%n",
                depozit.totalProduse, depozit.totalConsumate, (Z + D - 1) / D);
    }
}
