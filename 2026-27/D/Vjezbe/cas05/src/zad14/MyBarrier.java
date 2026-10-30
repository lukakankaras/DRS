package zad14;

public class MyBarrier {
    private volatile int counter;
    private volatile int counterWake;
    private final int N;
    private volatile boolean reset = false;

    public MyBarrier(int N) {
        counter = N;
        counterWake = 0;
        this.N = N;
    }

    public synchronized void await() {
        counter -= 1;
        while(counter != 0) {
            try {
                this.wait();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
        if(counterWake == 0) {
            reset = true;
        }
        counterWake += 1;

        this.notifyAll();

        while(reset && counterWake != N) {
            try {
                this.wait();
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
        if(counterWake == N) {
            counterWake = 0;
            counter = N;
            reset = false;
            this.notifyAll();
        }
    }

    public int getCounter() { return counter; }
}
