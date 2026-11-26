package multipleworkers;

import java.util.Random;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

public class Producer implements Runnable {
	private final Connection connection;
	private final Random random;
	private final int MESSAGE_COUNT;
	
	public Producer(int messageCount, Connection connection) {
		MESSAGE_COUNT = messageCount;
		this.connection = connection;
		this.random = new Random();
	}
	
	@Override
	public void run() {
		try(Channel channel = connection.createChannel()) {
			for(int i = 0; i < MESSAGE_COUNT; i++) {
				String message = "Message with payload " + random.nextInt(5, 26);
				
				channel.basicPublish(Main.EXCHANGE_NAME, Main.BINDING_KEY, null, message.getBytes());
			}
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
}
