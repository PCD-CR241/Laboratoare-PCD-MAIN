class FirExecutie extends Thread {
    public FirExecutie(ThreadGroup g, String n) {
        super(g, n);
    }

    public FirExecutie(ThreadGroup g, String n, int p) {
        super(g, n);
        setPriority(p);
    }

    @Override
    public void run() {
        try {
            Thread.sleep(500);
        } catch (Exception e) {}
    }
}
public class GestiuneFire {
    public static void main(String[] args) throws Exception {

        Thread.currentThread().setPriority(3);

        ThreadGroup main = new ThreadGroup(
                Thread.currentThread().getThreadGroup(), "Main");

        new FirExecutie(main, "ThA").start();
        new FirExecutie(main, "Th2", 7).start();
        new FirExecutie(main, "Th1", 7).start();
        main.list();

        ThreadGroup g2 = new ThreadGroup(main, "G2");
        ThreadGroup g1 = new ThreadGroup(main, "G1");
        ThreadGroup g3 = new ThreadGroup(g1, "G3");

        new FirExecutie(g2, "Th1", 4).start();
        new FirExecutie(g2, "Th2", 5).start();
        new FirExecutie(g2, "Th3", 5).start();
        g2.list();

        new FirExecutie(g3, "Thd").start();
        new FirExecutie(g3, "Thc").start();
        new FirExecutie(g3, "Thb").start();
        new FirExecutie(g3, "Tha").start();
        g1.list();

    }
}
