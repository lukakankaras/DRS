package zad15;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {
        Agent agent = new Agent();
        Smoker[] smokers = {
                new Smoker(0, agent),
                new Smoker(1, agent),
                new Smoker(2, agent)
        };

        agent.smokers = smokers;


        try(ExecutorService pool = Executors.newFixedThreadPool(4)) {
            pool.execute(agent);
            pool.execute(smokers[0]);
            pool.execute(smokers[1]);
            pool.execute(smokers[2]);
        }
    }
}
