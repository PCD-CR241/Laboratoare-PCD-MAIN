import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class Main {
    private static final int X = 2;
    private static final int Y = 3;
    private static final int Z = 11;
    private static final int D = 8;
    private static final int F = 2;

    public static void main(String[] args) {
        JFrame fereastra = new JFrame("Laborator 4 - Producatori");
        fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fereastra.setSize(700, 450);
        fereastra.setLayout(new BorderLayout());

        JTextArea zonaTextComuna = new JTextArea();
        zonaTextComuna.setEditable(false);
        zonaTextComuna.setFont(new Font("Monospaced", Font.PLAIN, 12));
        zonaTextComuna.setBackground(Color.BLACK);
        zonaTextComuna.setForeground(Color.GREEN);

        JScrollPane scroll = new JScrollPane(zonaTextComuna);
        fereastra.add(scroll, BorderLayout.CENTER);
        fereastra.setVisible(true);

        zonaTextComuna.append("START EXECUTIE PRODUCATORI\n\n");

        Depozit depozit = new Depozit(D, zonaTextComuna);

        zonaTextComuna.append("Configuratie: X=" + X + ", Y=" + Y + ", Z=" + Z
                + ", D=" + D + ", F=" + F + "\n");
        zonaTextComuna.append("Fiecare producator adauga cate " + F
                + " obiecte pare la fiecare operatie.\n\n");

        Thread[] producatori = new Thread[X];
        for (int i = 0; i < X; i++) {
            producatori[i] = new Producator("Producator-" + (i + 1),
                    depozit, zonaTextComuna);
            producatori[i].start();
        }
        Thread[] consumatori = new Thread[Y];
        for (int j = 0; j < Y; j++) {
            consumatori[j] = new Consumator(j + 1, depozit, Z, zonaTextComuna);
            consumatori[j].start();
        }

        boolean mainIntreruptat = false;
        try {
            for (Thread consumator : consumatori) {
                consumator.join();
            }
            SwingUtilities.invokeLater(() ->
                    zonaTextComuna.append("Toti consumatorii au primit cate "
                            + Z + " obiecte. Oprire producatori.\n"));
        } catch (InterruptedException e) {
            mainIntreruptat = true;
            for (Thread consumator : consumatori) {
                consumator.interrupt();
            }
            SwingUtilities.invokeLater(() ->
                    zonaTextComuna.append("Main a fost intrerupt; consumatorii au fost opriti.\n"));
        } finally {
            for (Thread producator : producatori) {
                producator.interrupt();
            }
        }

        for (Thread producator : producatori) {
            try {
                producator.join();
            } catch (InterruptedException e) {
                mainIntreruptat = true;
                for (Thread firProducator : producatori) {
                    firProducator.interrupt();
                }
            }
        }

        if (mainIntreruptat) {
            Thread.currentThread().interrupt();
        } else {
            SwingUtilities.invokeLater(() ->
                    zonaTextComuna.append("Toti producatorii s-au oprit.\n"));
        }
    }
}
