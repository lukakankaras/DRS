package test;

import com.rabbitmq.client.*;
import java.nio.charset.StandardCharsets;

public class Sender implements Runnable {
	private final Connection connection;

    Sender(Connection connection) { this.connection = connection; }

    @Override
    public void run() {
        try (Channel channel = connection.createChannel()) {
            for (int i = 1; i <= 5; i++) {
                String text = "Hello World #" + i;
                channel.basicPublish(Main.EXCHANGE, Main.ROUTING_KEY, null,
                        text.getBytes(StandardCharsets.UTF_8));
                System.out.println("[sender] poslao: " + text);
                Thread.sleep(500);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
