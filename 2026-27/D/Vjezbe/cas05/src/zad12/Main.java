package zad12;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        A a = new A();
        B b = new B();
        a.refB = b;
        b.refA = a;

        try(ExecutorService pool = Executors.newFixedThreadPool(2)) {
            pool.execute(a);
            pool.execute(b);
        }
    }
}
