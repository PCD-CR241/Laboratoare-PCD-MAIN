import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class Depozit {

    private final int[] numere;
    private int ocupate = 0;
    private int dePus = 0;
    private int deLuat = 0;

    private final ReentrantLock lacat = new ReentrantLock();
    private final Semaphore locuriLibere;
    private final Semaphore obiecte = new Semaphore(0, true);
    private final AtomicInteger produceriRamase;

    public Depozit(int capacitate, int totalDeConsumat) {
        numere = new int[capacitate];
        locuriLibere = new Semaphore(capacitate, true);
        produceriRamase = new AtomicInteger(totalDeConsumat / 2);
    }

    public boolean maiTrebuieProdus() {
        return produceriRamase.getAndDecrement() > 0;
    }

    public String continut() {
        String s = "[ ";
        for (int i = 0; i < ocupate; i++) {
            s += numere[(deLuat + i) % numere.length] + " ";
        }
        return s + "] " + ocupate + "/" + numere.length;
    }

    public void pune(String producator, int a, int b) throws InterruptedException {
        if (!locuriLibere.tryAcquire(2)) {
            System.out.println("      Depozitul e PLIN -> " + producator + " asteapta");
            locuriLibere.acquire(2);
        }

        lacat.lock();
        try {
            numere[dePus] = a;
            dePus = (dePus + 1) % numere.length;
            numere[dePus] = b;
            dePus = (dePus + 1) % numere.length;
            ocupate += 2;
            System.out.println(producator + " a pus " + a + " si " + b + "   -> depozit " + continut());
        } finally {
            lacat.unlock();
        }

        obiecte.release(2);
    }

    public int ia(String consumator) throws InterruptedException {
        if (!obiecte.tryAcquire()) {
            System.out.println("      Depozitul e GOL -> " + consumator + " asteapta");
            obiecte.acquire();
        }

        int numar;
        lacat.lock();
        try {
            numar = numere[deLuat];
            deLuat = (deLuat + 1) % numere.length;
            ocupate--;
            System.out.println(consumator + " a luat " + numar + "        -> depozit " + continut());
        } finally {
            lacat.unlock();
        }

        locuriLibere.release();
        return numar;
    }

    public String continutFinal() {
        lacat.lock();
        try {
            return continut();
        } finally {
            lacat.unlock();
        }
    }
}