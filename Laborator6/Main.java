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
    private static final int Z = 40;
    private static final int D = 8;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::pornesteInterfata);
    }

    private static void pornesteInterfata() {
        JFrame fereastra = new JFrame("Laborator 6 - Producator-Consumator");
        fereastra.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fereastra.setSize(700, 450);
        fereastra.setLayout(new BorderLayout());

        JTextArea zonaTextComuna = new JTextArea();
        zonaTextComuna.setEditable(false);
        zonaTextComuna.setFont(new Font("Monospaced", Font.PLAIN, 12));
        zonaTextComuna.setBackground(Color.BLACK);
        zonaTextComuna.setForeground(Color.GREEN);

        fereastra.add(new JScrollPane(zonaTextComuna), BorderLayout.CENTER);
        fereastra.setLocationRelativeTo(null);
        fereastra.setVisible(true);

        zonaTextComuna.append("START EXECUTIE PRODUCATORI SI CONSUMATORI - LABORATOR 6\n\n");
        zonaTextComuna.append("Configuratie: X=" + X + ", Y=" + Y + ", Z=" + Z + ", D=" + D
                + ", tip obiecte: numere pare.\n");
        zonaTextComuna.append("Sunt porniti producatorii (" + X + ") si consumatorii (" + Y
                + "). Consumatorii asteapta umplerea depozitului.\n\n");

        Depozit depozit = new Depozit(D, Z, zonaTextComuna);
        for (int i = 1; i <= X; i++) {
            new Thread(new Producator(i, depozit)).start();
        }
        for (int j = 1; j <= Y; j++) {
            new Thread(new Consumator(j, depozit)).start();
        }
    }
}
