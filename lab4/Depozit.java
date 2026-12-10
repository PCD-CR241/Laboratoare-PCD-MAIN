public class Depozit {

    private final int[] numere;
    private int ocupate = 0;
    private int ramaseDeConsumat;
    private boolean gata = false;

    public Depozit(int capacitate, int totalDeConsumat) {
        numere = new int[capacitate];
        ramaseDeConsumat = totalDeConsumat;
    }

    public synchronized String continut() {
        String s = "[ ";
        for (int i = 0; i < ocupate; i++) {
            s += numere[i] + " ";
        }
        return s + "] " + ocupate + "/" + numere.length;
    }

    public synchronized boolean pune(String producator, int a, int b) throws InterruptedException {
        if (!gata && numere.length - ocupate < 2) {
            System.out.println("      Depozitul e PLIN " + continut() + " -> " + producator + " asteapta");
        }
        while (!gata && numere.length - ocupate < 2) {
            wait();
        }
        if (gata) {
            return false;
        }

        numere[ocupate] = a;
        ocupate++;
        numere[ocupate] = b;
        ocupate++;

        System.out.println(producator + " a pus " + a + " si " + b + "   -> depozit " + continut());
        notifyAll();
        return true;
    }

    public synchronized int ia(String consumator) throws InterruptedException {
        if (ocupate == 0) {
            System.out.println("      Depozitul e GOL -> " + consumator + " asteapta");
        }
        while (ocupate == 0) {
            wait();
        }

        ocupate--;
        int numar = numere[ocupate];
        ramaseDeConsumat--;
        if (ramaseDeConsumat == 0) {
            gata = true;
        }

        System.out.println(consumator + " a luat " + numar + "        -> depozit " + continut());
        notifyAll();
        return numar;
    }
}