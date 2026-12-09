
public class Taran implements Runnable {
    private final int id;

    public Taran(int id) {
        this.id = id;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= Main.OBIECTE; i++) {
                if (Main.depozit.isEmpty()) {
                    System.out.println("[Consumator " + id + "] Depozitul e GOL, asteapta...");
                }

                int numar = Main.depozit.take();
                int total = Main.consumate.incrementAndGet();

                System.out.println("   [Consumator " + id + "] a consumat: " + numar +
                        " | Proprii: " + i + "/" + Main.OBIECTE +
                        " | In depozit: " + Main.depozit.size() +
                        " | Total global: " + total);

                Thread.sleep(300);
            }

            System.out.println("   [Consumator " + id + "] a fost indestulat cu " + Main.OBIECTE + " obiecte!");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

//ce metode din care clase de sincronizare am folosit pentru consumator 