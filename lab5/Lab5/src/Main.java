
import java.util.concurrent.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
class ProducerConsumerExecutorFixed {
    private static final int BUFFER_CAPACITY = 11;
    private static  final Lucky eye = new Lucky("Lab5","#DDDDDD");
    private static final BlockingQueue<Character> buffer = new
            ArrayBlockingQueue<>(BUFFER_CAPACITY);
    private static final int CONSUMER_GOAL = 12;
    private static final int PRODUCER_COUNT = 3;
    private static final int CONSUMER_COUNT = 2;
    private static final int TOTAL_OBJECTS = CONSUMER_GOAL * CONSUMER_COUNT; // 24

    private static final AtomicInteger totalProduced = new AtomicInteger(0);
    private static final AtomicInteger totalConsumed = new AtomicInteger(0);
    private static final Map<Integer, AtomicInteger> consumerCounters = new ConcurrentHashMap<>();
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(PRODUCER_COUNT + CONSUMER_COUNT);

        eye.setVisible(true);
        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            consumerCounters.put(i, new AtomicInteger(0));
        }
//pornim prod
        String masca_prod[]={" ","#FF3a56","#F14060","#DA2067"};
        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            executor.execute(new Producer(i,eye,masca_prod[i]));
        }
//pornim cons
        String masca_cons[]={" ","#435634","#438099","#4050FF","#3770DD" };
        for (int i = 1; i <= CONSUMER_COUNT; i++) {
            executor.execute(new Consumer(i,eye,masca_cons[i]));
        }
        executor.shutdown();
        try {
//asteptam toate thred sa termine
            executor.awaitTermination(60, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        String clr="#000000";
        eye.writeln("\n========== RAPORT FINAL ==========",clr);
        eye.writeln("Total produse: " + totalProduced.get(),clr);
        eye.writeln("Total consumate: " + totalConsumed.get(),clr);
        consumerCounters.forEach((id, count) -> eye.writeln("Consumator " + id + ": " + count.get() + " obiecte consumate",clr));
        eye.writeln("==================================",clr);
    }

    // ================================
// CLASA PRODUCĂTOR
// ================================
    static class Producer implements Runnable {
        private final int id;
        private final Random random = new Random();
        private final char[] consonants = "BCDFGHJKLMNPQRSTVWXYZ".toCharArray();
        Lucky hie;
        String clr;
        Producer(int id, Lucky hie, String clr) {
            this.id = id;
            this.hie=hie;
            this.clr=clr;
        }
        @Override
        public void run() {
            try {
                while (totalProduced.get() < TOTAL_OBJECTS) {
                    int produced;
                    char item = consonants[random.nextInt(consonants.length)];
                    if (buffer.remainingCapacity() ==0) {
                        hie.writeln("⚠️ [Producător " + id + "] Depozitul e plin, așteaptă...",clr);

                    }
                    if(buffer.remainingCapacity()>1){
                        buffer.put(item);
                        char item2 = consonants[random.nextInt(consonants.length)];
                        buffer.put(item2);
                         produced = totalProduced.incrementAndGet();
                        hie.writeln("⚒ [Producător " + id + "] a produs: " + item + " "+item2 +" | Total produse: " + produced + " | Capacitate curentă: " + buffer.size() + "/" + BUFFER_CAPACITY,clr);
                    }else{
                    buffer.put(item);
                     produced = totalProduced.incrementAndGet();
                    hie.writeln("⚒ [Producător " + id + "] a produs: " + item + " | Total produse: " + produced + " | Capacitate curentă: " + buffer.size() + "/" + BUFFER_CAPACITY,clr);};
                    if (produced >= TOTAL_OBJECTS) {
                        hie.writeln("Producatorul" + id + " s-a finalizat",clr);
                        break;}}}
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }}

    // ================================
// CLASA CONSUMATOR
// ================================
    static class Consumer implements Runnable {
        private final int id;
        Lucky cry;
        String clr;
        Consumer(int id,Lucky window,String clr) {
            this.id = id;
            cry=window;
            this.clr=clr;
        }
        @Override
        public void run() {
            try {
                while (consumerCounters.get(id).get() < CONSUMER_GOAL) { //consumer counters pastreaza countere din acest motiv noi get(id)-> counter din care get- valoare
                    if (buffer.isEmpty()) {
                        cry.writeln("⚠️ [Consumator " + id + "] Depozitul e gol,așteaptă...",clr);
                    }
                    char item = buffer.take();
                    consumerCounters.get(id).incrementAndGet();
                    int consumed = totalConsumed.incrementAndGet();
                    cry.writeln(" 🍽️[Consumator " + id + "] a consumat: " +item + " | Total consumate: " + consumerCounters.get(id).get() + " | În depozit: " + buffer.size() + " | Total global: " + consumed,clr);
                    Thread.sleep(300);
                }cry.writeln(" ✅ [Consumator " + id + "] a fost îndestulat cu 12 obiecte!",clr);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
//total:
//consumatori: 2
//producatori: 3
//depozit: 11
//fiecare consumator cate 12 consoane
//total 24



//pentru sincronizare in acest exercitiu de producator/consumator am folosit Atomic Integer si ArrayBlockingQueue, pentru interfata am utilizat java swing, ce se afla in Lucky.java
