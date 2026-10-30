package zad12;

public class A implements Runnable {
    public B refB = null;
    public volatile boolean wait = true;

    @Override
    public void run() {
        System.out.println("A prva poruka");

        synchronized(refB) {
            refB.wait = false;
            refB.notify();
        }

        synchronized(this) {
            while(wait) {
                try {
                    this.wait();
                } catch(InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        System.out.println("A druga poruka");
    }
}
