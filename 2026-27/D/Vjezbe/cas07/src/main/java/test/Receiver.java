package test;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.*;

public class Receiver implements Runnable {
	private final Connection connection;

    Receiver(Connection connection) { this.connection = connection; }

    private void receiveMessage(String tag, Delivery message) {
    	String text = new String(message.getBody(), StandardCharsets.UTF_8);
        System.out.println("[receiver] primio: " + text);
    }
    
    @Override
    public void run() {
        try {
            Channel channel = connection.createChannel();
            channel.basicConsume(Main.QUEUE, true, this::receiveMessage, tag -> { });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
