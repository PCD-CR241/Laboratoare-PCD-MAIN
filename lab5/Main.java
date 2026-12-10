import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Lucrarea de laborator nr. 5 - Pool-uri de fire de executie si clase de sincronizare
 * Varianta 9: X = 5 producatori, Y = 2 consumatori, Z = 3 obiecte pentru fiecare consumator,
 *             D = 4 locuri in depozit, obiecte: numere pare, F = 2 (fiecare producator pune cate 2).
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        final int X = 5;
        final int Y = 2;
        final int Z = 3;
        final int D = 4;

        Depozit depozit = new Depozit(D, Y * Z);

        System.out.println("Varianta 9: " + X + " producatori, " + Y + " consumatori, Z = " + Z
                + ", depozit cu " + D + " locuri, numere pare\n");

        ExecutorService pool = Executors.newFixedThreadPool(X + Y);   // pool cu 7 fire

        for (int i = 1; i <= Y; i++) {
            pool.execute(new Consumator(depozit, "Consumatorul " + i, Z));
        }
        for (int i = 1; i <= X; i++) {
            pool.execute(new Producator(depozit, "Producatorul " + i));
        }

        pool.shutdown();                              // nu mai primeste sarcini noi
        pool.awaitTermination(1, TimeUnit.MINUTES);   // asteapta sa termine toate

        System.out.println("\nToti consumatorii au primit cate " + Z + " numere pare.");
        System.out.println("Au ramas in depozit: " + depozit.continutFinal());
        System.out.println("Programul s-a terminat.");
    }
}