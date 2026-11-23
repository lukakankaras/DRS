package test;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.*;

public class Receiver implements Runnable {
	private final Connection connection;

    Receiver(Connection connection) { this.connection = connection; }

    @Override
    public void run() {
        try {
            Channel channel = connection.createChannel();
            channel.basicConsume(Main.QUEUE, true, (tag, message) -> {
                String text = new String(message.getBody(), StandardCharsets.UTF_8);
                System.out.println("[receiver] primio: " + text);
            }, tag -> { });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
