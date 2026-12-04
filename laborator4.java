/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laborator4;  

import java.util.*;

/**
 *
 * @author 
 */
//Sunt dati 4 producatori care genereaza aleatoriu 2 obiecte (vocale) care sunt consumate de 3
//consumatori. De afisat informatia despre producerea si consumarea obiectelor, mesajele despre
//cazurile cand "depozitul e gol sau plin". Toate operatiile se efectueaza pana cand fiecare
//consumator este indestulat cu 3 obiecte.
//Dimensiunea depozitului este 10

public class laborator4 {
    public static void main(String[] args){
        // Un singur obiect Depozit, comun pentru toate firele.
        // Monitorul (lacatul) acestui obiect este folosit pentru sincronizare.
        Depozit depozit = new Depozit();

        // Cream 3 consumatori (Y = 3); fiecare primeste referinta la acelasi depozit
        Consumator c1 = new Consumator(depozit,"Cons1");
        Consumator c2 = new Consumator(depozit,"Cons2");
        Consumator c3 = new Consumator(depozit,"Cons3");

        // Cream 4 producatori (X = 4), tot cu acelasi depozit
        Producator p1 = new Producator(depozit,"Prod1");
        Producator p2 = new Producator(depozit,"Prod2");
        Producator p3 = new Producator(depozit,"Prod3");
        Producator p4 = new Producator(depozit,"Prod4");

        // Pornim firele de executie: start() apeleaza run() intr-un fir nou.
        // main doar creeaza si porneste firele, nu le opreste.
        c1.start();
        c2.start();
        c3.start();
        p1.start();
        p2.start();
        p3.start();
        p4.start();
    }
}

// Resursa comuna (resursa critica). Toata sincronizarea se face aici.
class Depozit{
    private final int SIZE=10;      // dimensiunea depozitului (D = 10)
    Queue<Character> data;          // depozitul: colectie (coada), nu tablou, nesincronizata

    public Depozit(){
        data = new ArrayDeque<>(SIZE);
    }

    // Depozitul e "plin" cand nu mai e loc pentru 2 obiecte (producatorul pune cate 2)
    public boolean isFull(){
        return data.size() + 2 > SIZE;   // nu mai e loc pentru 2 obiecte
    }

    // Depozitul e gol cand nu are niciun obiect
    public boolean isEmpty(){ return data.size()==0;}

    // Metoda apelata de CONSUMATORI.
    // synchronized: firul trebuie sa ia lacatul obiectului depozit inainte sa intre;
    // astfel un singur fir (producator sau consumator) lucreaza cu depozitul la un moment dat.
    public synchronized Character get(String name){
        // while, nu if: dupa trezire conditia se verifica din nou,
        // pentru ca alt consumator poate sa fi luat deja obiectul
        while(isEmpty()){
            System.out.println("Depozitul e gol! " + name + " asteapta");
            try{
                wait();     // elibereaza lacatul si asteapta pana e trezit de notifyAll()
            }catch(InterruptedException e) {
                e.printStackTrace();
            }
        }

        // Aici sigur exista cel putin un obiect: il scoatem din coada
        Character c = data.poll();
        System.out.println(name + " a consumat vocala " + c + "   depozit: " + data);

        // Trezim toate firele care asteapta (producatorii au acum loc)
        notifyAll();
        return c;
    }

    // Metoda apelata de PRODUCATORI: pune 2 obiecte in depozit.
    // Tot synchronized, pe acelasi lacat ca get(), deci nu se executa in paralel cu ea.
    public synchronized void store(String name, char caracter1, char caracter2){
        // Cat timp nu e loc pentru 2 obiecte, producatorul asteapta
        while(isFull()){
            System.out.println("Depozitul e plin! " + name + " asteapta");
            try{
                wait();     // elibereaza lacatul ca sa poata intra un consumator
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
        // Aici sigur e loc pentru 2 obiecte: le adaugam
        data.offer(caracter1);
        data.offer(caracter2);
        System.out.println(name + " a produs vocalele " + caracter1 + " " + caracter2 + "   depozit: " + data);

        // Trezim toate firele care asteapta (consumatorii au acum ce lua)
        notifyAll();
    }
}

// Firul CONSUMATOR: ia obiecte din depozit pana e indestulat (Z = 3 obiecte)
class Consumator extends Thread{
    private Depozit depozit;   // referinta la depozitul comun
    private int counter=0;     // cate obiecte a luat pana acum

    public Consumator(Depozit d,String nume){
        super(nume);           // numele firului (getName())
        depozit = d;
    }

    @Override
    public void run(){
        // Consumatorul ia obiecte pana ajunge la 3
        while(counter < 3){
            Character c = depozit.get(this.getName());   // metoda sincronizata a depozitului
            counter++;
            try{
                sleep((int)(Math.random() * 100));       // pauza aleatoare intre consumari
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
        // Consumatorul e indestulat, firul se termina
        System.out.println(this.getName() + " a consumat " + counter + " vocale");
    }
}

// Firul PRODUCATOR: genereaza cate 2 vocale aleatorii si le pune in depozit
class Producator extends Thread{
    private Depozit depozit;            // referinta la depozitul comun
    private String vocale = "aeiou";    // vocalele din care se alege aleatoriu

    Producator(Depozit d, String nume){
        super(nume);
        depozit = d;
        // Fir daemon: JVM-ul se opreste cand se termina toate firele ne-daemon
        // (consumatorii si main), iar producatorii sunt opriti automat.
        setDaemon(true);
    }

    @Override
    public void run(){
        // Producatorul lucreaza continuu; se opreste odata cu programul (fir daemon)
        while(true){
            // Generam 2 vocale aleatorii (F = 2)
            char c1 = vocale.charAt((int)(Math.random() * vocale.length()));
            char c2 = vocale.charAt((int)(Math.random() * vocale.length()));

            // Le punem in depozit; daca e plin, producatorul asteapta in store()
            depozit.store(this.getName(), c1, c2);
            try{
                sleep((int)(Math.random() * 100));   // pauza aleatoare intre produceri
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
    }
}