import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    private static final int X = 2;
    private static final int Y = 3;
    private static final int Z = 11;
    private static final int D = 8;
    private static final int F = 2;

    public static void main(String[] args) {
        JFrame fereastra = new JFrame("Laborator 5 - Thread Pools (Producatori)");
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

        zonaTextComuna.append("START EXECUTIE PRODUCATORI (Varianta 1 - Thread Pools)\n\n");

        Depozit depozit = new Depozit(D, zonaTextComuna);

        zonaTextComuna.append("Configuratie: X=" + X + ", Y=" + Y + ", Z=" + Z
                + ", D=" + D + ", F=" + F + "\n");
        zonaTextComuna.append("Fiecare producator adauga cate " + F
                + " obiecte pare la fiecare operatie.\n\n");

        ExecutorService poolProducatori = Executors.newFixedThreadPool(X);
        for (int i = 1; i <= X; i++) {
            poolProducatori.submit(new Producator(i, depozit, zonaTextComuna));
        }

    }
}