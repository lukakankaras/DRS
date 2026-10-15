package producer_consumer;

import java.util.Random;

public class SharedMemory {
    private final int[] memory;
    private final Random random = new Random();
    private int index = 0;

    public SharedMemory(int capacity) {
        memory = new int[capacity];
    }

    public void produce(int id) {
        synchronized(memory) {
            while(index == memory.length) {
                try {
                    System.out.println("Producer " + id + " waits...");
                    memory.wait();
                } catch(InterruptedException e) {
                    e.printStackTrace();
                }
            }

            memory[index] = random.nextInt(1, 50);
            memory.notifyAll();

            System.out.println("Producer " + id + " produced " + memory[index++]);
        }
    }

    public void consume(int id) {
        synchronized(memory) {
            while(index == 0) {
                try {
                    System.out.println("Consumer " + id + " waits...");
                    memory.wait();
                } catch(InterruptedException e) {
                    e.printStackTrace();
                }
            }

            index -= 1;
            memory.notifyAll();
            System.out.println("Consumer " + id + " consumed " + memory[index]);
        }
    }
}
