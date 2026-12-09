import java.util.Random;

/*
 * Lab 5, varianta 7 - CONSUMATORUL (Lavreca Artiom)
 * Este o sarcina (Runnable) executata de un fir din pool.
 * Ia cate un obiect din depozit (BlockingQueue) pana primeste Z = 5 obiecte.
 * Daca depozitul e gol, take() il face sa astepte.
 */
public class Consumator5 implements Runnable {

    private final int nr;
    private int primite = 0;
    private final Random rnd = new Random();

    public Consumator5(int nr) {
        this.nr = nr;
    }

    @Override
    public void run() {
        String fir = Thread.currentThread().getName();   // firul din pool care ne executa
        try {
            while (primite < Lab5.Z) {
                if (Lab5.depozit.isEmpty()) {
                    Lab5.log("Consumator " + nr + " (" + fir + "): depozitul e GOL, astept");
                    Lab5.consumator(nr, primite, "asteapta (depozit gol)");
                }
                char c = Lab5.depozit.take();             // asteapta singur cat timp depozitul e gol
                primite++;
                int total = Lab5.totalConsumate.incrementAndGet();
                Lab5.log("Consumator " + nr + " (" + fir + ") a luat: " + c
                        + "   | are: " + primite + "/" + Lab5.Z
                        + "   | in depozit: " + Lab5.depozit.size() + "/" + Lab5.D
                        + "   | total consumate: " + total);
                Lab5.arataDepozit();
                Lab5.consumator(nr, primite, "a luat " + c);
                Thread.sleep(400 + rnd.nextInt(600));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Lab5.consumator(nr, primite, "indestulat (" + Lab5.Z + " obiecte)");
        Lab5.log("Consumator " + nr + " (" + fir + ") este indestulat: a primit " + Lab5.Z + " obiecte");
    }
}
