package zad14;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        int N = 50;
        MyBarrier barrier = new MyBarrier(N);
        CyclicBarrier cyclicBarrier = new CyclicBarrier(N);

        MyThread[] threads = new MyThread[N];
        for(int i = 0; i < N; i++) {
            threads[i] = new MyThread(i, cyclicBarrier);
        }

        try(ExecutorService pool = Executors.newFixedThreadPool(N)) {
            for(int i = 0; i < N; i++) {
                pool.execute(threads[i]);
            }
        }
    }
}
