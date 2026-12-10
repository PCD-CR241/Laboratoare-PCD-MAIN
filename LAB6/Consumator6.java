import java.util.Random;

/*
 * Lab 6, varianta 7 - CONSUMATORUL (Lavreca Artiom)
 * Ia cate 1 obiect din depozit, doar in faza de GOLIRE (dupa ce depozitul a fost umplut).
 * Cand depozitul devine GOL, trece depozitul in faza de UMPLERE si ii trezeste pe producatori.
 * Sincronizare: ReentrantLock (lock / unlock) + Condition (await / signalAll).
 */
public class Consumator6 extends Thread {

    private final Depozit6 depozit;
    private final int nr;
    private int luate = 0;
    private final Random rnd = new Random();

    public Consumator6(Depozit6 depozit, int nr) {
        super("Consumator " + nr);
        this.depozit = depozit;
        this.nr = nr;
    }

    @Override
    public void run() {
        try {
            while (ia()) {
                sleep(150 + rnd.nextInt(250));     // timpul de "consum" al obiectului
            }
        } catch (InterruptedException e) {
            return;
        }
        Lab6.consumator(nr, "s-a oprit (a luat " + luate + " obiecte)");
    }

    // ia 1 obiect din depozit; intoarce false cand s-a consumat tot
    private boolean ia() throws InterruptedException {
        depozit.lacat.lock();                                   // intru in sectiunea critica
        try {
            // nu am voie sa consum pana nu se umple depozitul -> astept in sala "poateConsuma"
            while (depozit.umplere && !depozit.gata) {
                Lab6.consumator(nr, "asteapta (producatorii umplu depozitul)");
                depozit.poateConsuma.await();                   // elibereaza lacatul si asteapta
            }
            if (depozit.gata) {
                return false;                                   // s-a consumat tot
            }

            char c = depozit.obiecte.removeFirst();
            depozit.consumate++;
            luate++;
            Lab6.log(getName() + " a consumat: " + c + "   | depozit " + depozit.obiecte.size() + "/"
                    + Lab6.D + "   | total consumate: " + depozit.consumate);
            Lab6.consumator(nr, "a consumat " + c + " (are " + luate + ")");

            if (depozit.obiecte.isEmpty()) {                    // depozitul s-a golit
                depozit.cicluri++;
                Lab6.log("<<< Depozitul e GOL (0/" + Lab6.D + ") - ciclul " + depozit.cicluri + " terminat");
                if (depozit.consumate >= Lab6.Z) {
                    depozit.gata = true;                        // s-au consumat toate Z obiecte
                    Lab6.log("S-au produs si consumat toate " + Lab6.Z + " obiecte.");
                    depozit.poateConsuma.signalAll();           // trezesc consumatorii care asteapta, ca sa se opreasca
                } else {
                    depozit.umplere = true;                     // incepe iar faza de umplere
                    Lab6.log("--- incep iar producatorii");
                }
                depozit.poateProduce.signalAll();               // ii trezesc pe producatori
            }
            Lab6.arataDepozit(depozit);
            return true;
        } finally {
            depozit.lacat.unlock();                             // ies din sectiunea critica
        }
    }
}
