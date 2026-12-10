/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package LAB5;

import java.util.concurrent.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/*
 * Lucrarea de laborator nr. 5 - Varianta 3
 * X = 4 producători, Y = 3 consumatori, Z = 3 obiecte, D = 10, obiecte: vocale
 * F = fiecare producător produce câte 2 obiecte de fiecare dată
 */
public class LAB5 {

    private static final int BUFFER_CAPACITY = 10;  // D
    private static final BlockingQueue<Character> buffer = new ArrayBlockingQueue<>(BUFFER_CAPACITY);

    private static final int CONSUMER_GOAL = 3;     // Z
    private static final int PRODUCER_COUNT = 4;    // X
    private static final int CONSUMER_COUNT = 3;    // Y
    private static final int PRODUCE_AT_ONCE = 2;   // F

    private static final int TOTAL_OBJECTS = CONSUMER_GOAL * CONSUMER_COUNT; // 9

    // Contoare atomice
    private static final AtomicInteger reserved = new AtomicInteger(0);      // obiecte luate "în lucru" de producători
    private static final AtomicInteger totalProduced = new AtomicInteger(0);
    private static final AtomicInteger totalConsumed = new AtomicInteger(0);
    private static final Map<Integer, AtomicInteger> consumerCounters = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(PRODUCER_COUNT + CONSUMER_COUNT);

        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            consumerCounters.put(i, new AtomicInteger(0));
        }

        // Pornim producătorii
        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            executor.execute(new Producer(i));
        }

        // Pornim consumatorii
        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            executor.execute(new Consumer(i));
        }

        executor.shutdown();

        try {
            // Așteptăm ca toate thread-urile să se termine
            if (!executor.awaitTermination(60, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("\n========== RAPORT FINAL ==========");
        System.out.println("Total produse: " + totalProduced.get());
        System.out.println("Total consumate: " + totalConsumed.get());
        consumerCounters.forEach((id, count) ->
                System.out.println("Consumator " + id + ": " + count.get() + " obiecte consumate"));
        System.out.println("==================================");
    }

    // ================================
    // CLASA PRODUCĂTOR
    // ================================
    static class Producer implements Runnable {
        private final int id;
        private final Random random = new Random();
        private final char[] vowels = "AEIOU".toCharArray();

        Producer(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    // Rezervăm atomic câte 2 obiecte, ca să nu se producă mai mult decât e nevoie
                    int start = reserved.getAndAdd(PRODUCE_AT_ONCE);
                    if (start >= TOTAL_OBJECTS) {
                        break;
                    }
                    int count = Math.min(PRODUCE_AT_ONCE, TOTAL_OBJECTS - start);

                    if (buffer.remainingCapacity() < count) {
                        System.out.println("⚠️ [Producator " + id + "] Depozitul e plin, așteapta...");
                    }
                    StringBuilder items = new StringBuilder();
                    for (int i = 0; i < count; i++) {
                        char item = vowels[random.nextInt(vowels.length)];
                        buffer.put(item);  // 
                        //introduce vocala în depozit și blochează producătorul dacă depozitul este plin.
                        items.append(item).append(i < count - 1 ? ", " : "");
                    }
                    int produced = totalProduced.addAndGet(count); //actualizează în siguranță numărul total de obiecte produse.

                    System.out.println("🧱 [Producator " + id + "] a produs: " + items +
                            " | Total produse: " + produced +
                            " | Capacitate curenta: " + buffer.size() + "/" + BUFFER_CAPACITY);

                    Thread.sleep(200);
                }
                System.out.println("Producatorul " + id + " s-a finalizat");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // ================================
    // CLASA CONSUMATOR
    // ================================
    static class Consumer implements Runnable {
        private final int id;

        Consumer(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            try {
                while (consumerCounters.get(id).get() < CONSUMER_GOAL) {
                    if (buffer.isEmpty()) {
                        System.out.println("⚠️ [Consumator " + id + "] Depozitul e gol, așteapta...");
                    }

                    char item = buffer.take();  // se blochează dacă depozitul e gol
                    consumerCounters.get(id).incrementAndGet();
                    int consumed = totalConsumed.incrementAndGet();

                    System.out.println("   🍽 [Consumator " + id + "] a consumat: " + item +
                            " | Total consumate: " + consumerCounters.get(id).get() +
                            " | in depozit: " + buffer.size() +
                            " | Total global: " + consumed);

                    Thread.sleep(300);
                }
                System.out.println("   ✅ [Consumator " + id + "] a fost indestulat cu " + CONSUMER_GOAL + " obiecte!");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
