package cas09.direct;

import java.nio.charset.StandardCharsets;
import java.util.List;

import com.rabbitmq.client.*;

public class Producer implements Runnable {
	private final Connection connection;
	private final List<LogMessage> messages;
	
	public Producer(Connection connection, List<LogMessage> messages) {
		this.messages = messages;
		this.connection = connection;
	}
	
	@Override
	public void run() {
		try(Channel channel = connection.createChannel()) {
			for(LogMessage m : messages) {
				channel.basicPublish(Main.EXCHANGE_NAME, m.routingKey(), null, m.body().getBytes(StandardCharsets.UTF_8));
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}
