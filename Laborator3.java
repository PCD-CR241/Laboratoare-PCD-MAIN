/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Laborator3;
/**
 *
 * Scrieţi un program care creează patru fire de execuţie. Toate firele vor citi datele din diapazonul indicat
 * în sarcină. Perechile de thread-uri 1-2 și 3-4 au sarcini commune. Primul fir Th1 va realiza: Sarcina 1 din
 * tabelul 3, al doilea fir Th2 va afișa Sarcina 2 din tabelul 3,al treilea fir Th3 va afișa Sarcina 3 din 
 * tabelul 3, al patrulea fir Th4 va afișa Sarcina 4 din tabelul 3. După finalizarea realizării sarcinilor
 * firelor de execuţie thread-ul Th2 va afişa Numele studentului care a efectuat lucrarea dată de laborator,
 * Th4 va afișa grupa, Th1 va afișa Prenumele studentului, Th3 va afișa denumirea disciplinei (pe lung).
 * Literele textului vor apărea pe ecran cu un interval de 100 milisecunde. Un membru a echipei efectuează
 * realizarea și sincronizarea firelor 1 - 2. Al doilea membru a echipei efectuează realizarea și sincronizarea
 * firelor 3 – 4. Fiecare membru a echipei folosește câte 2 metode de sincronizare diferite. Se utilizează numai
 * metodele clasei Thread.
 * Sarcina 1. Sumele numerelor impare două câte două începând căutarea şi sumarea de la primul element.
 * Sarcina 2. Sumele numerelor impare două câte două începând căutarea şi sumarea de la ultimul element.
 * Sarcina 3. De parcurs de la început intervalul [0, 798].
 * Sarcina 4. De parcurs de la sfârșit intervalul [1456, 2111].
 *
 * Lucrarea de laborator nr. 3 - Varianta 3
 * Sincronizarea firelor de execuție utilizând NUMAI metodele clasei Thread.
 *
 * Fir1: sumele numerelor impare două câte două, de la primul element
 * Fir2: sumele numerelor impare două câte două, de la ultimul element
 * Fir3: parcurgerea de la început a intervalului [0, 798]
 * Fir4: parcurgerea de la sfârșit a intervalului [1456, 2111]
 *
 * Perechea 1-2 (membrul 1): setPriority()/getPriority() + join()
 * Perechea 3-4 (membrul 2): interrupt() + join()
 *
 * Ordinea afișării finale (ca în exemplu, fără amestecarea literelor):
 * Fir2 (Nume) -> Fir4 (Grupa) -> Fir1 (Prenume) -> Fir3 (Disciplina)
 */
public class Laborator3 {

    // ====== DE COMPLETAT CU DATELE STUDENTULUI ======
    static final String NUME = "2: Vozian,Birca";
    static final String PRENUME = "1: Stefan,Maxim";
    static final String GRUPA = "4: Cr-241";
    static final String DISCIPLINA = "3: Programare Concurenta si Distribuita";
    // ================================================

    static int dimensiune = 100;
    static int contor = 0; // numărul de elemente impare
    static int[] tablouInitial = new int[dimensiune];
    static int[] numereImpare; // numerele impare extrase

    static ParcurgereDirecta primulFir = new ParcurgereDirecta();
    static ParcurgereInversa alDoileaFir = new ParcurgereInversa();
    static IntervalInceput alTreileaFir = new IntervalInceput();
    static IntervalSfarsit alPatruleaFir = new IntervalSfarsit();

    // Afișează textul literă cu literă, la interval de 100 ms, apoi trece la rând nou
    static void afiseazaText(String text) {
        for (int i = 0; i < text.length(); i++) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                // ignorat: întreruperea nu trebuie să oprească afișarea
            }
            System.out.print(text.charAt(i));
        }
        System.out.println();
    }

    // ---------- Fir1: sume de numere impare, de la primul element ----------
    static class ParcurgereDirecta extends Thread {

        int rezultat = 0;

        @Override
        public void run() {
            System.out.println("Pornire Fir 1");
            for (int i = 0; i + 1 < contor; i += 2) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                rezultat = numereImpare[i] + numereImpare[i + 1];
                System.out.println("Valoarea curenta pentru Firul 1 este: " + numereImpare[i] + " + " + numereImpare[i + 1] + " = " + rezultat);
            }
            
            // Semnal pentru Fir2: sarcina Fir1 este terminată (prioritate 9)
            primulFir.setPriority(9);
            
            try {
                alDoileaFir.join();   // așteaptă terminarea completă a lui Fir2
                alPatruleaFir.join(); // și a lui Fir4 (ordinea 2 -> 4 -> 1 -> 3)
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            afiseazaText(PRENUME);
            primulFir.setName("Fir1-gata"); // semnal pentru Fir3
        }
    }

    // ---------- Fir2: sume de numere impare, de la ultimul element ----------
    static class ParcurgereInversa extends Thread {

        int rezultat = 0;
        @Override
        public void run() {
            System.out.println("Pornire Fir 2");
            for (int i = contor - 1; i - 1 >= 0; i -= 2) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                rezultat = numereImpare[i] + numereImpare[i - 1];
                System.out.println("Valoarea curenta pentru Firul 2 este: " + numereImpare[i] + " + " + numereImpare[i - 1] + " = " + rezultat);
            }
            
            
            
            // Așteaptă semnalul de la Fir1 (prioritate 9)
            while (primulFir.getPriority() != 9) {
                try {
                    Thread.sleep(20);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            afiseazaText(NUME);
            alDoileaFir.setName("Fir2-gata"); // semnal pentru Fir4
        }
    }

    // ---------- Fir3: parcurgere de la început [0, 798] ----------
    static class IntervalInceput extends Thread {

        @Override
        public void run() {
            System.out.println("Pornire Fir 3 ");
            for (int i = 0; i <= 798; i++) {
                System.out.print(i + " ");
            }
            System.out.println(" ");
            
            
            alTreileaFir.setPriority(9);
            // Metoda 1: transmite semnalul către Fir4
            alPatruleaFir.interrupt();
            
            // Metoda 2: așteaptă terminarea lui Fir1
            try {
                 primulFir.join();
                } catch (InterruptedException e) {
                 e.printStackTrace();
                }

            afiseazaText(DISCIPLINA);
        }
    }

    // ---------- Fir4: parcurgere de la sfârșit [1456, 2111] ----------
    static class IntervalSfarsit extends Thread {

        @Override
        public void run() {
            System.out.println("Pornire Fir 4 ");
            for (int i = 2111; i >= 1456; i--) {
                System.out.print(i + " ");
            }
            System.out.println(" ");
            
            
            alPatruleaFir.setPriority(9);
            
            // Metoda 1: așteaptă semnalul de la Fir3
            try {
                Thread.sleep(Long.MAX_VALUE);
                } catch (InterruptedException e) {
                // semnal primit de la Fir3
                }
            
            // Metoda 2: așteaptă terminarea lui Fir2
            try {
            alDoileaFir.join();
            } catch (InterruptedException e) {
            e.printStackTrace();
}
            afiseazaText(GRUPA);
        }
    }

    public static void main(String[] args) {
        System.out.println("Afisarea tabloului: ");
        for (int i = 0; i < dimensiune; i++) {
            tablouInitial[i] = (int) Math.round((Math.random() * 100) + 15);
            System.out.print(tablouInitial[i] + " ");
            if (i == 50) {
                System.out.println();
            }
            if (i == 99) {
                System.out.println();
            }
            if (tablouInitial[i] % 2 != 0) {
                contor++;
            }
        }

        numereImpare = new int[contor];
        int k = 0;
        for (int i = 0; i < dimensiune; i++) {
            if (tablouInitial[i] % 2 != 0) {
                numereImpare[k] = tablouInitial[i];
                k++;
            }
        }

        primulFir.setName("Fir1");
        alDoileaFir.setName("Fir2");
        alTreileaFir.setName("Fir3");
        alPatruleaFir.setName("Fir4");

        primulFir.start();
        alDoileaFir.start();
        alTreileaFir.start();
        alPatruleaFir.start();
        try {
            primulFir.join();
            alDoileaFir.join();
            alTreileaFir.join();
            alPatruleaFir.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
