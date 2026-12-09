import java.util.Random;

/*
 * Lab 4, varianta 7 - CONSUMATORUL (Lavreca Artiom)
 * Ia cate un obiect din depozit pana primeste Z = 5 obiecte.
 * Sincronizare: blocul synchronized (depozit) + depozit.wait() / depozit.notifyAll().
 */
public class Consumator extends Thread {

    private final Depozit depozit;
    private final int nr;
    private int primite = 0;
    private final Random rnd = new Random();

    public Consumator(Depozit depozit, int nr) {
        super("Consumator " + nr);
        this.depozit = depozit;
        this.nr = nr;
    }

    @Override
    public void run() {
        while (primite < Lab4.Z) {
            char c = ia();
            primite++;
            Lab4.consumator(nr, primite, "a luat " + c);
            try {
                sleep(400 + rnd.nextInt(600));
            } catch (InterruptedException e) {
                return;
            }
        }
        Lab4.consumator(nr, primite, "indestulat (" + Lab4.Z + " obiecte)");
        Lab4.log(getName() + " este indestulat: a primit " + Lab4.Z + " obiecte");
    }

    // ia un obiect din depozit
    private char ia() {
        synchronized (depozit) {
            // depozitul e gol -> astept sa aduca un producator
            while (depozit.gol) {
                Lab4.log(getName() + ": depozitul e GOL, astept");
                Lab4.consumator(nr, primite, "asteapta (depozit gol)");
                try {
                    depozit.wait();
                } catch (InterruptedException e) { }
            }

            char c = depozit.obiecte.remove(0);
            depozit.consumate++;
            if (depozit.consumate == depozit.totalDeConsumat) {
                depozit.terminat = true;                // conditia Z: toti sunt indestulati
            }
            depozit.actualizeazaStarea();

            Lab4.log(getName() + " a luat: " + c + "   ->  depozit: " + depozit.obiecte);
            Lab4.arataDepozit(depozit);
            if (depozit.terminat) {
                Lab4.log("Toti consumatorii au primit cate " + Lab4.Z + " obiecte. Producatorii se opresc.");
            }

            depozit.notifyAll();                        // anunt producatorii ca s-a eliberat loc
            return c;
        }
    }
}
