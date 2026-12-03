
public class Main1 {
    public static void main(String[] args) throws InterruptedException {
        Depozit depozit = new Depozit(2);

        for (int i = 1; i <= 3; i++) {
            Producator producator = new Producator(depozit, "Producator " + i);
            producator.setDaemon(true);
            producator.start();
        }

        Consumator[] consumatori = new Consumator[3];
        for (int i = 1; i <= 3; i++) {
            consumatori[i - 1] = new Consumator(depozit, "Consumator " + i);
            consumatori[i - 1].start();
        }

        for (int i = 0; i < 3; i++) {
            consumatori[i].join();
        }
        System.out.println("Toate thread-urile au finalizat");
    }
}
