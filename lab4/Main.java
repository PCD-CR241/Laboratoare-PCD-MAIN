/**
 * Lucrarea de laborator nr. 4 - Sincronizarea thread-urilor in Java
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

        Consumator[] consumatori = new Consumator[Y];
        for (int i = 0; i < Y; i++) {
            consumatori[i] = new Consumator(depozit, "Consumatorul " + (i + 1), Z);
        }

        Producator[] producatori = new Producator[X];
        for (int i = 0; i < X; i++) {
            producatori[i] = new Producator(depozit, "Producatorul " + (i + 1));
        }

        System.out.println("Varianta 9: " + X + " producatori, " + Y + " consumatori, Z = " + Z
                + ", depozit cu " + D + " locuri, numere pare\n");

        for (Consumator c : consumatori) {
            c.start();
        }
        for (Producator p : producatori) {
            p.start();
        }

        for (Consumator c : consumatori) {
            c.join();
        }
        for (Producator p : producatori) {
            p.join();  
        }

        System.out.println("\nToti consumatorii au primit cate " + Z + " numere pare.");
        System.out.println("Au ramas in depozit: " + depozit.continut());
        System.out.println("Programul s-a terminat.");
    }
}
