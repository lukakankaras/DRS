package philosophers;

import java.util.concurrent.atomic.AtomicBoolean;

public class Philosopher implements Runnable {
    private final int id;
    private final AtomicBoolean leftFork;
    private final AtomicBoolean rightFork;

    public Philosopher(int id, AtomicBoolean leftFork, AtomicBoolean rightFork) {
        this.id = id;
        this.leftFork = leftFork;
        this.rightFork = rightFork;
    }

    @Override
    public void run() {
        while(true) {
            try {
                synchronized(leftFork) {
                    while(!leftFork.get()) {
                        System.out.println(id + " is waiting for left fork...");
                        leftFork.wait();
                    }

                    leftFork.set(false);
                }

                synchronized(rightFork) {
                    while(!rightFork.get()) {
                        System.out.println(id + " is waiting for right fork...");
                        rightFork.wait();
                    }

                    rightFork.set(false);
                }

                System.out.println(id + " is eating...");
                Thread.sleep(3000);

                synchronized(leftFork) {
                    leftFork.set(true);
                    leftFork.notify();
                }
                synchronized(rightFork) {
                    rightFork.set(true);
                    rightFork.notify();
                }

                System.out.println(id + " is thinking...");
                Thread.sleep(3000);

                System.out.println(id + " is sleeping...");
                Thread.sleep(5000);
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
