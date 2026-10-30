package zad12;

public class B implements Runnable {
    public A refA = null;
    public volatile boolean wait = true;

    @Override
    public void run() {
        synchronized(this) {
            while(wait) {
                try {
                    this.wait();
                } catch(InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        System.out.println("B prva poruka");
        System.out.println("B druga poruka");

        synchronized(refA) {
            refA.wait = false;
            refA.notify();
        }

    }
}
