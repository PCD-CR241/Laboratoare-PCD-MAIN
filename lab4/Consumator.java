
public class Consumator extends Thread {
    private final Depozit depozit;

    private static final Bariera bariera = new Bariera(3);

    public Consumator(Depozit depozit, String nume) {
        super(nume);
        this.depozit = depozit;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 5; i++) {
                depozit.get(getName());              
                sleep((int) (Math.random() * 100));  
            }
        } catch (InterruptedException e) {
            interrupt();
            return;
        }

        System.out.println(getName() + " a luat 5 numere si asteapta la bariera.");
        bariera.reached();                           
        System.out.println(getName() + " a trecut bariera si a terminat.");
    }
}


class Bariera {
    private int participatingThreads;
    private int waitingAtBarrier;

    public Bariera(int num) {
        participatingThreads = num;
        waitingAtBarrier = 0;
    }

    public synchronized void reached() {
        waitingAtBarrier++;
        if (participatingThreads != waitingAtBarrier) {
            try {
                wait();
            } catch (InterruptedException e) { }
        } else {
            System.out.println("Toti consumatorii au ajuns la bariera.");
            notifyAll();
            waitingAtBarrier = 0;
        }
    }
}
