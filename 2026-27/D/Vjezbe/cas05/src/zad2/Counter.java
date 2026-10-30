package zad2;

import java.util.Random;

public class Counter implements Runnable {
    private int value = 0;
    public volatile boolean flag = false;
    private Random random = new Random();

    @Override
    public void run() {
        while(!flag) {
            value += 1;
            try {
                Thread.sleep(random.nextInt(10, 101));
            } catch(InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        System.out.println("Value: " + value);
    }
}
