import java.util.Random;

/*
 * Lab 5, varianta 7 - PRODUCATORUL (Manoli Bogdan)
 * Este o sarcina (Runnable) executata de un fir din pool.
 * Produce cate 2 vocale deodata si le pune in depozit (BlockingQueue).
 * Daca depozitul e plin, put() il face sa astepte, deci niciun obiect nu se pierde.
 */
public class Producator5 implements Runnable {

    static final char[] VOCALE = {'a', 'e', 'i', 'o', 'u'};

    private final int nr;
    private final Random rnd = new Random();

    public Producator5(int nr) {
        this.nr = nr;
    }

    private char vocala() {
        return VOCALE[rnd.nextInt(VOCALE.length)];
    }

    @Override
    public void run() {
        String fir = Thread.currentThread().getName();   // firul din pool care ne executa
        try {
            // fiecare producator "rezerva" o pereche; ne oprim cand s-au produs destule pentru toti
            while (Lab5.perechiProduse.getAndIncrement() < Lab5.TOTAL_PERECHI) {
                Lab5.producator(nr, "produce...");
                Thread.sleep(250 + rnd.nextInt(400));     // timpul necesar pentru a produce
                char a = vocala();
                char b = vocala();
                Lab5.producator(nr, "a produs " + a + ", " + b);
                aduce(fir, a, b);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Lab5.producator(nr, "s-a oprit (s-a produs destul pentru toti consumatorii)");
        Lab5.log("Producator " + nr + " (" + fir + ") s-a finalizat");
    }

    // pune cele 2 obiecte in depozit
    private void aduce(String fir, char a, char b) throws InterruptedException {
        for (char c : new char[]{a, b}) {
            if (Lab5.depozit.remainingCapacity() == 0) {
                Lab5.log("Producator " + nr + " (" + fir + "): depozitul e PLIN, astept");
                Lab5.producator(nr, "asteapta (depozit plin)");
            }
            Lab5.depozit.put(c);                      // asteapta singur cat timp depozitul e plin
            int produse = Lab5.totalProduse.incrementAndGet();
            Lab5.log("Producator " + nr + " (" + fir + ") a pus: " + c
                    + "   | in depozit: " + Lab5.depozit.size() + "/" + Lab5.D
                    + "   | total produse: " + produse);
            Lab5.arataDepozit();
        }
        Lab5.producator(nr, "a pus " + a + ", " + b + " in depozit");
    }
}
