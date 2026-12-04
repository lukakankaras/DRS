package cas09.direct;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.*;

public class Logger implements Runnable {
	private final String name;
	private final String routingKey;
	private final Connection connection;
	private Channel channel = null;
	
	
	public Logger(String name, String routingKey, Connection connection) {
		this.name = name;
		this.routingKey = routingKey;
		this.connection = connection;
	}
	
	private void processMessage(String consumerTag, Delivery message) {
		System.out.println(
				"[" + name + "]: " + new String(message.getBody(), StandardCharsets.UTF_8)
		);
	}
	
	@Override
	public void run() {
		try {
			channel = connection.createChannel();
			
			final String QUEUE_NAME = channel.queueDeclare().getQueue();
			
			channel.queueBind(QUEUE_NAME, Main.EXCHANGE_NAME, routingKey);
			
			channel.basicConsume(QUEUE_NAME, true, this::processMessage, tag -> {
				System.out.println("Ja sam se unsubscribovao");		
			});
			
			Main.loggerReadyHatch.countDown();
		} 
		catch (IOException e) {
			e.printStackTrace();
		}
	}
}
