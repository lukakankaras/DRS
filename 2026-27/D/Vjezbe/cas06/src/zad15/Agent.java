package zad15;

import java.util.Random;

public class Agent implements Runnable {
    public Smoker[] smokers;
    private final Random random;

    public Agent() {
        random = new Random();
    }

    @Override
    public synchronized void run() {
        while(true) {
            int randomIndex = random.nextInt(0, 3);
            smokers[randomIndex].canSmoke = true;
            this.notifyAll();

            try {
                while(smokers[randomIndex].canSmoke) {
                    this.wait();
                }
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
