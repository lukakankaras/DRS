package producer_consumer;

public class Main {
    public static void main(String[] args) {
        SharedMemory sharedMemory = new SharedMemory(10);
        Producer[] producers = { new Producer(1, sharedMemory) };
        Consumer[] consumers = { new Consumer(1, sharedMemory) };

        Thread[] threads = new Thread[producers.length + consumers.length];
        for(int i = 0; i < producers.length; i++) {
            threads[i] = new Thread(producers[i]);
        }
        for(int i = 0; i < consumers.length; i++) {
            threads[producers.length + i] = new Thread(consumers[i]);
        }

        for(Thread t: threads) {
            t.start();
        }

        try {
            for(Thread t: threads) {
                t.join();
            }
        } catch(InterruptedException e) {
            e.printStackTrace();
        }
    }
}
