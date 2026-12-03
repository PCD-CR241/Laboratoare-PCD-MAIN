import java.util.*;

//4 producatori
public class ProducatorConsumator {
    public static void main(String[] args){
        Depozit depozit = new Depozit();
        Consumator c1 = new Consumator(depozit,"Cons1");
        Consumator c2 = new Consumator(depozit,"Cons2");
        Producator p1 = new Producator(depozit,"Prod1");
        Producator p2 = new Producator(depozit,"Prod2");
        Producator p3 = new Producator(depozit,"Prod3");
        Producator p4 = new Producator(depozit,"Prod4");
        c1.start();
        c2.start();
        p1.start();
        p2.start();
        p3.start();
        p4.start();

    }
}

class Depozit{
    private final int SIZE=5;
    Queue<Character> data;

    public Depozit(){
        data = new ArrayDeque<>(SIZE);
    }

    public boolean isFull(){
        return data.size()==SIZE-1;
    }
    public boolean isEmpty(){ return data.size()==0;}
    public synchronized Character get(String name){
        while(isEmpty()){
            System.out.println("Depozitul e gol!");
            try{
                wait();
            }catch(InterruptedException e) {
                e.printStackTrace();
            }
        }

        Character c = data.poll();
        System.out.println(name + " a consumat caracterul " + c);
        notifyAll();
        return c;
    }
    public synchronized void store(String name, char caracter1, char caracter2){
        while(isFull()){
            System.out.println("Depozitul e full!");
            try{
                wait();

            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }
        data.offer(caracter1);
        data.offer(caracter2);
        System.out.println(name + " a produs caracterele "+ caracter1 + " " + caracter2);

        notifyAll();
    }
}

class Consumator extends Thread{
    private Depozit depozit;
    private int counter=0;

    public Consumator(Depozit d,String nume){
        super(nume);
        depozit = d;
    }
    public void run(){
        while(counter < 4){
            Character c = depozit.get(this.getName());
            counter++;
//            System.out.println(this.getName() + " a consumat " + c);
        }
        System.out.println(this.getName() + " a consumat " + counter + " consoane");
    }
}
class Producator extends Thread{
    private Depozit depozit;
    private String consoane = "bcdfghjklmnpqrstvwxz";
    Producator(Depozit d, String nume){
        super(nume);
        depozit = d;
        setDaemon(true);
    }

    public void run(){
        while(true){
            for(int i =0;i<2;i++){
                char c1 = consoane.charAt((int)(Math.random() * consoane.length()));
                char c2 = consoane.charAt((int)(Math.random() * consoane.length()));
                depozit.store(this.getName(), c1,c2);
//                System.out.println(this.getName()+ " a produs caracterul " + c);
            }
        }
    }
}
