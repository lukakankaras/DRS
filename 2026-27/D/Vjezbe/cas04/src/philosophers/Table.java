package philosophers;

import java.util.concurrent.atomic.AtomicBoolean;

public class Table {
    public AtomicBoolean[] forks;
    public Philosopher[] philosophers;

    public Table(int capacity) {
        forks = new AtomicBoolean[capacity];
        philosophers = new Philosopher[capacity];

        for(int i = 0; i < capacity; i++) {
            forks[i] = new AtomicBoolean(true);
        }

        for(int i = 0; i < capacity; i++) {
            philosophers[i] = new Philosopher(i, forks[i], forks[(i + 1) % capacity]);
        }
    }
}
