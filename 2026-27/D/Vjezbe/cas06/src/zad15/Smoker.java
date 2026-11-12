package zad15;

public class Smoker implements Runnable {
    private final int id;
    private final Agent agent;
    public volatile boolean canSmoke;

    public Smoker(int id, Agent agent) {
        this.id = id;
        this.agent = agent;
        canSmoke = false;
    }

    @Override
    public void run() {
        while(true) {
            while(!canSmoke) {
                synchronized(agent) {
                    try {
                        agent.wait();
                    } catch(InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }

            System.out.println("Smoker " + id + " is smoking...");
            try {
                Thread.sleep(3000);
            } catch(InterruptedException e) {
                e.printStackTrace();
            }

            synchronized(agent) {
                canSmoke = false;
                agent.notifyAll();
            }
        }
    }
}
