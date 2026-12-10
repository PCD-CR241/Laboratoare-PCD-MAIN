
public class Consumator extends Thread {

    private final Depozit depozit;
    private final int[] primite;   

    public Consumator(Depozit depozit, String nume, int z) {
        super(nume);
        this.depozit = depozit;
        this.primite = new int[z];
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < primite.length; i++) {
                primite[i] = depozit.ia(getName());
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
        System.out.println(">> " + getName() + " este indestulat: a primit " + primite.length + " numere pare (" + lista + ")");
    }
}