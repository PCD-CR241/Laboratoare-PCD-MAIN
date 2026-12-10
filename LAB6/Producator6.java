import java.util.Random;

/*
 * Lab 6, varianta 7 - PRODUCATORUL (Manoli Bogdan)
 * Produce cate 1 vocala si o pune in depozit, doar in faza de UMPLERE.
 * Cand depozitul devine PLIN, trece depozitul in faza de GOLIRE si ii trezeste pe consumatori.
 * Sincronizare: ReentrantLock (lock / unlock) + Condition (await / signalAll).
 */
public class Producator6 extends Thread {

    static final char[] VOCALE = {'a', 'e', 'i', 'o', 'u'};

    private final Depozit6 depozit;
    private final int nr;
    private final Random rnd = new Random();

    public Producator6(Depozit6 depozit, int nr) {
        super("Producator " + nr);
        this.depozit = depozit;
        this.nr = nr;
    }

    @Override
    public void run() {
        try {
            while (aduce()) {
                sleep(150 + rnd.nextInt(250));     // timpul pana la urmatoarea productie
            }
        } catch (InterruptedException e) {
            return;
        }
        Lab6.producator(nr, "s-a oprit (s-au produs toate " + Lab6.Z + " obiecte)");
    }

    // pune 1 obiect in depozit; intoarce false cand nu mai e nimic de produs
    private boolean aduce() throws InterruptedException {
        depozit.lacat.lock();                                   // intru in sectiunea critica
        try {
            // nu am voie sa produc in faza de golire -> astept in sala "poateProduce"
            while (!depozit.umplere && !depozit.gata) {
                Lab6.producator(nr, "asteapta (consumatorii golesc depozitul)");
                depozit.poateProduce.await();                   // elibereaza lacatul si asteapta
            }
            if (depozit.gata || depozit.produse >= Lab6.Z) {
                return false;                                   // s-a produs tot
            }

            char c = VOCALE[rnd.nextInt(VOCALE.length)];
            depozit.obiecte.addLast(c);
            depozit.produse++;
            Lab6.log(getName() + " a produs: " + c + "   | depozit " + depozit.obiecte.size() + "/"
                    + Lab6.D + "   | total produse: " + depozit.produse);
            Lab6.producator(nr, "a produs " + c);

            if (depozit.obiecte.size() == Lab6.D) {             // depozitul s-a umplut
                depozit.umplere = false;                        // incepe faza de golire
                Lab6.log(">>> Depozitul e PLIN (" + Lab6.D + "/" + Lab6.D + ") - incep consumatorii");
                depozit.poateConsuma.signalAll();               // ii trezesc pe consumatori
            }
            Lab6.arataDepozit(depozit);
            return true;
        } finally {
            depozit.lacat.unlock();                             // ies din sectiunea critica
        }
    }
}
