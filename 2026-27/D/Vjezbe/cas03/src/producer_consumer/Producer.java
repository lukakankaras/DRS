package producer_consumer;

import java.util.Random;

public class Producer implements Runnable {
    private final int id;
    private final SharedMemory sharedMemory;
    private final Random random = new Random();

    public Producer(int id, SharedMemory sharedMemory) {
        this.id = id;
        this.sharedMemory = sharedMemory;
    }

    @Override
    public void run() {
        for(int x = 0; x < 100; x++) {
            try {
                Thread.sleep(random.nextInt(3000, 4000));
                sharedMemory.produce(id);
            } catch(InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}
