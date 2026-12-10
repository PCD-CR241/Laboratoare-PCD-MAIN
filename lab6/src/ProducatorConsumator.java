import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

// Sunt dati X producatori care genereaza aleatoriu F obiecte care sunt consumate de Y consumatori.
// De afisat informatia despre producerea si consumarea obiectelor, mesajele despre cazurile cand
// "depozitul e gol sau plin". Dimensiunea depozitului este D. Producatorii completeaza depozitul
// cu D obiecte. Consumatorii nu pot consuma pana cand depozitul nu va fi plin. Dupa care consumatorii
// consuma. Producatorii nu pot produce pana cand depozitul nu va fi gol. Toate operatiile se
// efectueaza pana cand nu vor fi produse si consumate Z obiecte.
//
// Varianta 8: X = 4, Y = 2, Z = 45, D = 5, obiecte = consoane, F = 1 (cate un obiect o data)
//
// Firele de executie: un pool de thread-uri (ExecutorService) cu X + Y fire.
// Sincronizare - numai clase din java.util.concurrent (fara wait/notify, join, synchronized):
//   - BlockingQueue (ArrayBlockingQueue de capacitate D) -> depozitul propriu-zis; put/take sunt
//                                   thread-safe, deci nu mai e nevoie de mutex
//   - Phaser (X + Y parti)       -> schimbarea fazelor: toate firele se intalnesc la phaser
//                                   cand depozitul s-a umplut (faza para) si cand s-a golit
//                                   (faza impara); onAdvance() pregateste faza urmatoare si
//                                   termina phaser-ul dupa ce s-au consumat toate cele Z obiecte
//   - AtomicInteger              -> rezervarea locurilor / obiectelor din faza curenta si contoarele

public class ProducatorConsumator {

    private static final int X = 4;   // producatori
    private static final int Y = 2;   // consumatori
    private static final int Z = 45;  // total obiecte de produs si consumat
    private static final int D = 5;   // capacitatea depozitului

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Varianta 8: X = " + X + " producatori | Y = " + Y + " consumatori | Z = " + Z
                + " obiecte | D = " + D + " | tip obiecte: consoane | F = 1\n");

        Depozit depozit = new Depozit(D, Z, X + Y);

        // pool fix cu X + Y fire: toate firele trebuie sa ajunga la phaser,
        // deci fiecare producator/consumator are nevoie de firul lui
        ExecutorService pool = Executors.newFixedThreadPool(X + Y);
        for (int i = 1; i <= X; i++) {
            pool.execute(new Producator(depozit, "Prod" + i));
        }
        for (int i = 1; i <= Y; i++) {
            pool.execute(new Consumator(depozit, "Cons" + i));
        }

        pool.shutdown();                                 // nu mai acceptam sarcini noi
        pool.awaitTermination(1, TimeUnit.MINUTES);      // asteptam terminarea tuturor firelor

        System.out.println("\nRezultat final: produse " + depozit.getProduse()
                + ", consumate " + depozit.getConsumate());
    }
}

/**
 * Depozitul comun cu capacitatea D, implementat printr-un BlockingQueue. Functioneaza pe faze:
 *   - Faza PRODUCTIE (numarul fazei phaser-ului e par): doar producatorii depun, pana cand
 *     depozitul e plin (D obiecte). Consumatorii asteapta la phaser.
 *   - Faza CONSUM (numarul fazei e impar): doar consumatorii extrag, pana cand depozitul e gol.
 *     Producatorii asteapta la phaser.
 *
 * Toate cele X + Y fire ajung la phaser de doua ori pe ciclu (dupa umplere si dupa golire).
 * onAdvance() ruleaza o singura data, cand a sosit ultimul fir, si pregateste faza urmatoare.
 * Cand intoarce true, phaser-ul se termina si toate firele ies din bucla.
 */
class Depozit {

    private final int capacitate;
    private final int totalDeProdus;

    private final BlockingQueue<Character> stoc;
    private final Phaser phaser;

    // cate locuri / obiecte mai pot fi rezervate in faza curenta
    private final AtomicInteger locuriLibere = new AtomicInteger();
    private final AtomicInteger obiecteDisponibile = new AtomicInteger();

    private final AtomicInteger produse = new AtomicInteger();
    private final AtomicInteger consumate = new AtomicInteger();

    Depozit(int capacitate, int totalDeProdus, int nrFire) {
        this.capacitate = capacitate;
        this.totalDeProdus = totalDeProdus;
        this.stoc = new ArrayBlockingQueue<>(capacitate, true);
        this.phaser = new Phaser(nrFire) {
            @Override
            protected boolean onAdvance(int faza, int partiInregistrate) {
                return schimbaFaza(faza, partiInregistrate);
            }
        };
        // la inceput depozitul e gol: producatorii pot umple primul lot
        locuriLibere.set(Math.min(capacitate, totalDeProdus));
        System.out.println("--- Ciclul 1: producatorii umplu depozitul ---");
    }

    // ---------------- producator ----------------

    /** Rezerva un loc in depozit pentru faza curenta. false = depozitul va fi plin, nu mai e loc. */
    boolean rezervaLoc() {
        return decrementeazaDacaPozitiv(locuriLibere);
    }

    /** Depune UN obiect (F = 1) pe un loc rezervat anterior. */
    void depune(String nume, char obiect) throws InterruptedException {
        stoc.put(obiect);
        int p = produse.incrementAndGet();
        // in faza de productie nu se consuma, deci stocul = produse - consumate e exact pentru acest obiect
        // (stoc.size() poate fi deja modificat de alt producator intre put si afisare)
        System.out.printf("%s a produs '%c'    | stoc %d/%d | total produse %d/%d%n",
                nume, obiect, p - consumate.get(), capacitate, p, totalDeProdus);
    }

    // ---------------- consumator ----------------

    /** Rezerva un obiect din depozit pentru faza curenta. false = depozitul va fi gol. */
    boolean rezervaObiect() {
        return decrementeazaDacaPozitiv(obiecteDisponibile);
    }

    /** Extrage UN obiect rezervat anterior. */
    char extrage(String nume) throws InterruptedException {
        char obiect = stoc.take();
        int c = consumate.incrementAndGet();
        // in faza de consum nu se produce, deci stocul = produse - consumate
        System.out.printf("%s a consumat '%c'  | stoc %d/%d | total consumate %d/%d%n",
                nume, obiect, produse.get() - c, capacitate, c, totalDeProdus);
        return obiect;
    }

    // ---------------- schimbarea fazelor ----------------

    /** Firul a terminat faza curenta si asteapta ca toate celelalte fire sa o termine. */
    void sfarsitFaza() {
        phaser.arriveAndAwaitAdvance();
    }

    /** true dupa ce onAdvance() a intors true (s-au produs si consumat toate cele Z obiecte). */
    boolean esteTerminat() {
        return phaser.isTerminated();
    }

    /** Un fir intrerupt se retrage din phaser, ca celelalte sa nu-l astepte la nesfarsit. */
    void paraseste() {
        phaser.arriveAndDeregister();
    }

    /**
     * Ruleaza in ultimul fir sosit, inainte ca firele sa fie eliberate.
     * faza para   = s-a terminat productia (depozitul e plin)
     * faza impara = s-a terminat consumul (depozitul e gol)
     *
     * @return true pentru a termina phaser-ul
     */
    private boolean schimbaFaza(int faza, int partiInregistrate) {
        if (partiInregistrate == 0) {
            return true;   // toate firele s-au retras
        }
        if (faza % 2 == 0) {
            if (stoc.size() == capacitate) {
                System.out.printf(">>> Depozitul e PLIN (%d/%d) - consumatorii pot consuma%n",
                        stoc.size(), capacitate);
            } else {
                // caz general: Z nu se imparte exact la D, ultimul lot e incomplet
                System.out.printf(">>> S-au produs toate cele %d obiecte (stoc %d/%d) - consumatorii golesc depozitul%n",
                        totalDeProdus, stoc.size(), capacitate);
            }
            obiecteDisponibile.set(stoc.size());
            return false;
        }

        System.out.printf("<<< Depozitul e GOL (0/%d)%n", capacitate);
        if (consumate.get() == totalDeProdus) {
            System.out.println("=== Au fost produse si consumate toate cele " + totalDeProdus + " obiecte ===");
            return true;   // phaser-ul se termina
        }
        int ciclu = faza / 2 + 2;   // fazele 0,1 = ciclul 1; fazele 2,3 = ciclul 2; ...
        System.out.println("--- Ciclul " + ciclu + ": producatorii umplu depozitul ---");
        locuriLibere.set(Math.min(capacitate, totalDeProdus - produse.get()));
        return false;
    }

    private static boolean decrementeazaDacaPozitiv(AtomicInteger contor) {
        return contor.getAndUpdate(n -> n > 0 ? n - 1 : 0) > 0;
    }

    int getProduse() {
        return produse.get();
    }

    int getConsumate() {
        return consumate.get();
    }
}

/**
 * Producatorul: in faza de productie genereaza aleatoriu cate o consoana (F = 1) si o depune,
 * cat timp mai sunt locuri libere. Apoi asteapta la phaser umplerea si golirea depozitului.
 */
class Producator implements Runnable {

    private static final String CONSOANE = "BCDFGHJKLMNPQRSTVWXZ";
    private static final int PAUZA_MIN_MS = 200;
    private static final int PAUZA_MAX_MS = 600;

    private final Depozit depozit;
    private final String nume;
    private int produse = 0;

    Producator(Depozit depozit, String nume) {
        this.depozit = depozit;
        this.nume = nume;
    }

    @Override
    public void run() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        try {
            do {
                // faza PRODUCTIE
                while (depozit.rezervaLoc()) {
//                    TimeUnit.MILLISECONDS.sleep(rnd.nextInt(PAUZA_MIN_MS, PAUZA_MAX_MS)); // timpul de productie
                    depozit.depune(nume, CONSOANE.charAt(rnd.nextInt(CONSOANE.length())));
                    produse++;
                }
                depozit.sfarsitFaza();   // depozitul s-a umplut
                // faza CONSUM: producatorul nu poate produce pana cand depozitul nu e gol
                depozit.sfarsitFaza();   // depozitul s-a golit
            } while (!depozit.esteTerminat());
            System.out.printf("%s a terminat (a produs %d obiecte)%n", nume, produse);
        } catch (InterruptedException e) {
            System.out.println(nume + " a fost intrerupt");
            depozit.paraseste();
        }
    }
}

/**
 * Consumatorul: asteapta la phaser pana cand depozitul e plin, apoi extrage cate o consoana
 * cat timp mai sunt obiecte in depozit.
 */
class Consumator implements Runnable {

    private static final int PAUZA_MIN_MS = 300;
    private static final int PAUZA_MAX_MS = 700;

    private final Depozit depozit;
    private final String nume;
    private int consumate = 0;

    Consumator(Depozit depozit, String nume) {
        this.depozit = depozit;
        this.nume = nume;
    }

    @Override
    public void run() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        try {
            do {
                // faza PRODUCTIE: consumatorul nu poate consuma pana cand depozitul nu e plin
                depozit.sfarsitFaza();   // depozitul s-a umplut
                // faza CONSUM
                while (depozit.rezervaObiect()) {
                    depozit.extrage(nume);
                    consumate++;
//                    TimeUnit.MILLISECONDS.sleep(rnd.nextInt(PAUZA_MIN_MS, PAUZA_MAX_MS)); // timpul de consum
                }
                depozit.sfarsitFaza();   // depozitul s-a golit
            } while (!depozit.esteTerminat());
            System.out.printf("%s a terminat (a consumat %d obiecte)%n", nume, consumate);
        } catch (InterruptedException e) {
            System.out.println(nume + " a fost intrerupt");
            depozit.paraseste();
        }
    }
}
