package cas10.zad1;

import java.nio.charset.StandardCharsets;
import java.util.Random;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

public class Uploader {
	public static final int MESSAGE_COUNT = 15;
	
	private final Connection connection;
	private final Random random;

	public Uploader(Connection connection) {
		this.connection = connection;
		random = new Random();

		try(Channel channel = connection.createChannel()) {
			for(int i = 0; i < MESSAGE_COUNT; i++) {
				channel.basicPublish(Main.EXCHANGE_NAME, Main.UPLOAD_QUEUE_BINDING_KEY, null, 
						("picture_" + random.nextInt(0, 101) + ".jpg;" + random.nextInt(1, 5)).getBytes(StandardCharsets.UTF_16));
			}
			System.out.println("[uploader] poslato " + MESSAGE_COUNT + " fotografija");
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
}
