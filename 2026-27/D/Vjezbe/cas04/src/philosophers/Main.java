package philosophers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {
        Table table = new Table(5);

        // Try with resources
        try(ExecutorService pool = Executors.newFixedThreadPool(5)) {
            for(Philosopher p : table.philosophers) {
                pool.execute(p);
            }
        }

    }
}
