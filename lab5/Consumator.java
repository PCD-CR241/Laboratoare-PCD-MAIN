public class Consumator implements Runnable {

    private final Depozit depozit;
    private final String nume;
    private final int[] primite;

    public Consumator(Depozit depozit, String nume, int z) {
        this.depozit = depozit;
        this.nume = nume;
        this.primite = new int[z];
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < primite.length; i++) {
                primite[i] = depozit.ia(nume);
                Thread.sleep((int) (Math.random() * 100));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        String lista = "";
        for (int i = 0; i < primite.length; i++) {
            lista += primite[i];
            if (i < primite.length - 1) {
                lista += ", ";
            }
        }
        System.out.println(">> " + nume + " este indestulat: a primit " + primite.length + " numere pare (" + lista + ")");
    }
}