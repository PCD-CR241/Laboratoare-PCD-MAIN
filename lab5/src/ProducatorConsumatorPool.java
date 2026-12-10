import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

//Sunt dați 4 producători care generează aleatoriu 2 obiecte care sunt consumate de 2
//consumatori. De afişat informaţia despre producerea şi consumarea obiectelor, mesajele despre
//cazurile când “depozitul e gol sau plin”. Toate operaţiile se efectuează până când fiecare
//consumator este îndestulat cu 4 obiecte.
//Dimensiunea depozitului este 5
//
//Varianta lab5: sincronizare prin clase din java.util.concurrent
//  - ReentrantLock  -> acces exclusiv la coada depozitului
//  - Condition      -> notFull / notEmpty: asteptarea cand depozitul e plin sau gol
//  - ExecutorService -> gestionarea firelor de executie (pool) si asteptarea terminarii lor
//  - Semaphore      -> bilete de productie: limiteaza numarul total de depuneri
//  - AtomicInteger  -> contoarele totale ale obiectelor produse si consumate

public class ProducatorConsumatorPool {
    private static final int NR_PRODUCATORI = 4;
    private static final int NR_CONSUMATORI = 2;
    private static final int OBIECTE_PE_CONSUMATOR = 4;

    static final int TOTAL_DE_PRODUS = NR_CONSUMATORI * OBIECTE_PE_CONSUMATOR;
    static final int CapDepozit = 5;


    static final Semaphore BILETE_PRODUCTIE = new Semaphore(TOTAL_DE_PRODUS / 2);

    // contoare totale, incrementate in paralel de toate firele
    static final AtomicInteger PRODUSE = new AtomicInteger(0);
    static final AtomicInteger CONSUMATE = new AtomicInteger(0);

    public static void main(String[] args) throws InterruptedException {
        if (TOTAL_DE_PRODUS % 2 != 0) {
            throw new IllegalStateException("Producatorii depun cate 2 obiecte, deci totalul trebuie sa fie par");
        }

        Depozit depozit = new Depozit(CapDepozit);
//        ExecutorService pool = Executors.newFixedThreadPool(NR_PRODUCATORI + NR_CONSUMATORI);
        ExecutorService pool = Executors.newCachedThreadPool();
        for (int i = 1; i <= NR_PRODUCATORI; i++) {
            pool.execute(new Producator(depozit, "Prod" + i));
        }
        for (int i = 1; i <= NR_CONSUMATORI; i++) {
            pool.execute(new Consumator(depozit, "Cons" + i, OBIECTE_PE_CONSUMATOR));
        }

        // shutdown() nu intrerupe niciun fir: doar nu mai accepta sarcini noi.
        // Sarcinile deja pornite ruleaza pana la capat: consumatorii pana primesc 4 obiecte,
        // producatorii pana cand se termina biletele de productie.
        pool.shutdown();

        // asteptam terminarea tuturor firelor din pool (producatori si consumatori)
        if (pool.awaitTermination(1, TimeUnit.MINUTES)) {
            System.out.println("Total produse: " + PRODUSE.get() + ", total consumate: " + CONSUMATE.get());
            System.out.println("Toti producatorii si consumatorii au terminat. Programul s-a terminat.");
        } else {
            System.out.println("Pool-ul nu s-a oprit in timp util.");
        }
    }
}

class Depozit {
    private final Queue<Character> data;
    private final int capacitate;
    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition notFull = lock.newCondition();   // s-au eliberat locuri
    private final Condition notEmpty = lock.newCondition();  // au aparut obiecte

    public Depozit(int capacitate) {
        this.capacitate = capacitate;
        this.data = new ArrayDeque<>(capacitate);
    }

    public Character get(String name) throws InterruptedException {
        lock.lock();
        try {
            // verificarea si mesajul se fac sub lock, pe baza continutului real al cozii
            if (data.isEmpty()) {
                System.out.println("Depozitul e gol! " + name + " asteapta...  [depozit: 0/" + capacitate + "]");
            }
            while (data.isEmpty()) {
                notEmpty.await();   // elibereaza lock-ul cat timp asteapta
            }
            Character c = data.poll();
            System.out.println(name + " a consumat caracterul " + c + "  [depozit: " + data.size() + "/" + capacitate + "]");
            notFull.signalAll();    // producatorii care asteptau locuri pot reincerca
            return c;
        } finally {
            lock.unlock();
        }
    }

    public void store(String name, char caracter1, char caracter2) throws InterruptedException {
        lock.lock();
        try {
            // producatorul depune 2 obiecte deodata, deci are nevoie de 2 locuri libere
            if (data.size() + 2 > capacitate) {
                System.out.println("Depozitul e plin! " + name + " asteapta...  [depozit: " + data.size() + "/" + capacitate
                        + ", nu incap 2 obiecte]");
            }
            while (data.size() + 2 > capacitate) {
                notFull.await();
            }
            data.offer(caracter1);
            data.offer(caracter2);
            System.out.println(name + " a produs caracterele " + caracter1 + " " + caracter2 + "  [depozit: " + data.size() + "/" + capacitate + "]");
            notEmpty.signalAll();   // consumatorii care asteptau pot continua
        } finally {
            lock.unlock();
        }
    }
}

class Consumator implements Runnable {
    private final Depozit depozit;
    private final String nume;
    private final int necesar;
    private int counter = 0;   // local: folosit doar de firul acestui consumator

    public Consumator(Depozit d, String nume, int necesar) {
        this.depozit = d;
        this.nume = nume;
        this.necesar = necesar;
    }

    @Override
    public void run() {
        try {
            while (counter < necesar) {
                depozit.get(nume);
                counter++;
                ProducatorConsumatorPool.CONSUMATE.incrementAndGet();
            }
            System.out.println(nume + " a consumat " + counter + " consoane si este indestulat");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

class Producator implements Runnable {
    private static final String CONSOANE = "bcdfghjklmnpqrstvwxz";
    private final Depozit depozit;
    private final String nume;
    private int counter = 0;   // local: cat a produs acest producator (folosit doar de firul lui)

    Producator(Depozit d, String nume) {
        this.depozit = d;
        this.nume = nume;
    }

    private char consoanaAleatoare() {
        return CONSOANE.charAt(ThreadLocalRandom.current().nextInt(CONSOANE.length()));
    }

    @Override
    public void run() {
        try {
            // producatorul se opreste cand nu mai sunt bilete (tryAcquire nu blocheaza)
            while (ProducatorConsumatorPool.BILETE_PRODUCTIE.tryAcquire()) {
                depozit.store(nume, consoanaAleatoare(), consoanaAleatoare());
                counter += 2;   // fiecare depunere adauga 2 obiecte
                ProducatorConsumatorPool.PRODUSE.addAndGet(2);   // numara ce s-a produs efectiv
            }
            System.out.println(nume + " a produs " + counter + " consoane si s-a oprit");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
