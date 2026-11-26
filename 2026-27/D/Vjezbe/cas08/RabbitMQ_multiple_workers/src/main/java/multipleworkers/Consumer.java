package multipleworkers;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class Consumer implements Runnable {
	private final int id;
	private Connection connection;
	private Channel channel;
	private final CountDownLatch countDownLatch;
	
	public Consumer(int id, Connection connection, CountDownLatch countDownLatch) {
		this.id = id;
		this.connection = connection;
		this.countDownLatch = countDownLatch;
	}
	
	private void handleConsume(String tag, Delivery message) throws IOException {
		String text = new String(message.getBody(), StandardCharsets.UTF_8);
		System.out.println("[" + id + "]: Message received: " + text);
		
		String[] tokens = text.split(" ");
		int payload = Integer.parseInt(tokens[tokens.length - 1]);
		
		try {
			Thread.sleep(payload * 100);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		System.out.println("[" + id + "]: Work done: " + payload);
		
		channel.basicAck(message.getEnvelope().getDeliveryTag(), false);
		countDownLatch.countDown();
	}
	
	@Override
	public void run() {
		try {
			channel = connection.createChannel();
			channel.basicQos(1);
			
			channel.basicConsume(Main.QUEUE_NAME, false, this::handleConsume, tag -> {});
		} 
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}
