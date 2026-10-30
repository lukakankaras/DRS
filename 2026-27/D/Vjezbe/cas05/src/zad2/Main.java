package zad2;

public class Main {
    public static void main(String[] args) {
        Counter c = new Counter();
        Thread t = new Thread(c);

        t.start();

        try {
            Thread.sleep(5000);

            c.flag = true;
            t.join();
        } catch(InterruptedException e) {
            e.printStackTrace();
        }
    }
}
