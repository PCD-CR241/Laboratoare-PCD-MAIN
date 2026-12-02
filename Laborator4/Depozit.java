public class Depozit {
    private final int capacitate;
    private final int[] obiecte;
    private int dimensiune;
    private final javax.swing.JTextArea afisaj;

    public Depozit(int capacitate, javax.swing.JTextArea afisaj) {
        this.capacitate = capacitate;
        this.obiecte = new int[capacitate];
        this.afisaj = afisaj;
        afiseaza("Depozitul este gol (0/" + capacitate + ").");
    }

    public synchronized void put(int obiect1, int obiect2) throws InterruptedException {
        while (dimensiune >= capacitate) {
            afiseaza("Depozitul este plin (" + dimensiune + "/" + capacitate + "). "
                    + Thread.currentThread().getName() + " asteapta.");
            wait();
        }

        obiecte[dimensiune] = obiect1;
        dimensiune++;

        if (dimensiune < capacitate) {
            obiecte[dimensiune] = obiect2;
            dimensiune++;
            afiseaza(Thread.currentThread().getName() + " a produs obiectele "
                    + obiect1 + " si " + obiect2 + ". Depozit: "
                    + dimensiune + "/" + capacitate);
        } else {
            afiseaza(Thread.currentThread().getName()
                    + " a produs obiectul " + obiect1
                    + "; al doilea obiect nu a fost adaugat (depozit complet). Depozit: "
                    + dimensiune + "/" + capacitate);
        }

        notifyAll();
    }

    public synchronized int get() throws InterruptedException {
        while (dimensiune == 0) {
            afiseaza("Depozitul este gol (0/" + capacitate + "). "
                    + Thread.currentThread().getName() + " asteapta.");
            wait();
        }

        dimensiune--;
        int valoareExtrasa = obiecte[dimensiune];

        if (dimensiune == 0) {
            afiseaza(Thread.currentThread().getName() + " a consumat: " + valoareExtrasa
                    + ". Depozitul este gol (0/" + capacitate + ").");
        } else {
            afiseaza(Thread.currentThread().getName() + " a consumat: " + valoareExtrasa
                    + ". Depozit: " + dimensiune + "/" + capacitate);
        }

        notifyAll();
        return valoareExtrasa;
    }

    private void afiseaza(String mesaj) {
        javax.swing.SwingUtilities.invokeLater(() -> afisaj.append(mesaj + "\n"));
    }

    public int dimensiune() {
        return dimensiune;
    }

    public int capacitate() {
        return capacitate;
    }
}
