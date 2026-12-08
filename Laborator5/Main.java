import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final int X = 2;
    private static final int Y = 3;
    private static final int Z = 11;
    private static final int D = 8;
    private static final int F = 2;

    public static void main(String[] args) {
        JFrame fereastra = new JFrame("Laborator 5 - Producatori si Consumatori");
        fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fereastra.setSize(700, 450);
        fereastra.setLayout(new BorderLayout());

        JTextArea zonaTextComuna = new JTextArea();
        zonaTextComuna.setEditable(false);
        zonaTextComuna.setFont(new Font("Monospaced", Font.PLAIN, 12));
        zonaTextComuna.setBackground(Color.BLACK);
        zonaTextComuna.setForeground(Color.GREEN);

        fereastra.add(new JScrollPane(zonaTextComuna), BorderLayout.CENTER);
        fereastra.setVisible(true);

        zonaTextComuna.append("START EXECUTIE PRODUCATORI-CONSUMATORI (Thread Pools)\n\n");

        Depozit depozit = new Depozit(D, zonaTextComuna);

        zonaTextComuna.append("Configuratie: X=" + X + ", Y=" + Y + ", Z=" + Z
                + ", D=" + D + ", F=" + F + "\n");
        zonaTextComuna.append("Fiecare producator genereaza cate " + F
                + " obiecte pare la fiecare operatie. Fiecare consumator va consuma "
                + Z + " obiecte.\n\n");

        ExecutorService poolProducatori = Executors.newFixedThreadPool(X);
        for (int i = 1; i <= X; i++) {
            poolProducatori.submit(new Producator(i, depozit, zonaTextComuna));
        }

        ExecutorService poolConsumatori = Executors.newFixedThreadPool(Y);
        List<Future<?>> consumatori = new ArrayList<>();
        for (int i = 1; i <= Y; i++) {
            consumatori.add(poolConsumatori.submit(
                    new Consumator(i, depozit, zonaTextComuna, Z)));
        }
        poolConsumatori.shutdown();

        Thread coordonator = new Thread(() -> {
            try {
                for (Future<?> consumator : consumatori) {
                    consumator.get();
                }
                poolProducatori.shutdownNow();
                if (!poolProducatori.awaitTermination(5, TimeUnit.SECONDS)) {
                    afiseaza(zonaTextComuna, "Producatorii nu s-au oprit in timpul asteptat.");
                    return;
                }
                afiseaza(zonaTextComuna, "\nExecutia s-a incheiat: toti consumatorii au primit "
                        + Z + " obiecte.");
            } catch (InterruptedException e) {
                poolConsumatori.shutdownNow();
                poolProducatori.shutdownNow();
                Thread.currentThread().interrupt();
                afiseaza(zonaTextComuna, "Coordonarea executiei a fost intrerupta.");
            } catch (ExecutionException e) {
                poolConsumatori.shutdownNow();
                poolProducatori.shutdownNow();
                afiseaza(zonaTextComuna, "Eroare la executarea unui consumator: "
                        + e.getCause());
            }
        }, "Coordonator");
        coordonator.start();
    }

    private static void afiseaza(JTextArea consola, String mesaj) {
        SwingUtilities.invokeLater(() -> consola.append(mesaj + "\n"));
    }
}