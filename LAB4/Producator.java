import java.util.Random;

/*
 * Lab 4, varianta 7 - PRODUCATORUL (Manoli Bogdan)
 * Produce cate 2 vocale deodata si le aduce in depozit.
 * Sincronizare: blocul synchronized (depozit) + depozit.wait() / depozit.notifyAll().
 * Daca in depozit mai e loc doar pentru un obiect, primul intra, iar al doilea
 * NU se pierde: il pastram si il folosim la urmatoarea livrare.
 */
public class Producator extends Thread {

    static final char[] VOCALE = {'a', 'e', 'i', 'o', 'u'};

    private final Depozit depozit;
    private final int nr;
    private Character pastrat = null;     // obiectul care nu a incaput data trecuta
    private final Random rnd = new Random();

    public Producator(Depozit depozit, int nr) {
        super("Producator " + nr);
        this.depozit = depozit;
        this.nr = nr;
    }

    private char vocala() {
        return VOCALE[rnd.nextInt(VOCALE.length)];
    }

    @Override
    public void run() {
        while (!depozit.terminat) {
            // F: produce 2 obiecte; daca a ramas unul de data trecuta, il folosim pe el primul
            char a = (pastrat != null) ? pastrat : vocala();
            char b = vocala();
            pastrat = null;
            Lab4.producator(nr, "a produs " + a + ", " + b);

            aduce(a, b);

            try {
                sleep(300 + rnd.nextInt(500));
            } catch (InterruptedException e) {
                return;
            }
        }
        Lab4.producator(nr, "s-a oprit (toti consumatorii sunt indestulati)");
    }

    // aduce doua obiecte in depozit
    private void aduce(char a, char b) {
        synchronized (depozit) {
            // depozitul e plin -> astept sa ia un consumator
            while (depozit.plin && !depozit.terminat) {
                Lab4.log(getName() + ": depozitul e PLIN, astept");
                Lab4.producator(nr, "asteapta (depozit plin)");
                try {
                    depozit.wait();
                } catch (InterruptedException e) {
                    return;
                }
            }
            if (depozit.terminat) {
                return;
            }

            depozit.obiecte.add(a);                     // primul obiect intra mereu
            String mesaj = getName() + " a pus: " + a;
            if (depozit.obiecte.size() < depozit.capacitate) {
                depozit.obiecte.add(b);
                mesaj += ", " + b;
            } else {
                pastrat = b;                            // al doilea nu incape -> il pastram
                mesaj += "   (" + b + " nu a incaput, il pastrez pentru data viitoare)";
            }
            depozit.actualizeazaStarea();

            Lab4.log(mesaj + "   ->  depozit: " + depozit.obiecte);
            Lab4.arataDepozit(depozit);
            Lab4.producator(nr, "a pus in depozit" + (pastrat != null ? ", pastreaza: " + pastrat : ""));

            depozit.notifyAll();                        // anunt consumatorii ca au ce lua
        }
    }
}
