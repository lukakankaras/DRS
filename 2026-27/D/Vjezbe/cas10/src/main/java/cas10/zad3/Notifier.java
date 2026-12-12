package cas10.zad3;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class Notifier implements Runnable {
	private final Connection connection;
	private final String name;
	private final String prefix;
	private Channel channel;

	public Notifier(Connection connection, String name, String prefix) {
		this.connection = connection;
		this.name = name;
		this.prefix = prefix;
	}

	private void handleMessage(String consumerTag, Delivery message) {
		String alarm = new String(message.getBody(), StandardCharsets.UTF_8);
		System.out.println("[" + name + "] " + prefix + alarm);
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();

			String queueName = channel.queueDeclare().getQueue();
			channel.queueBind(queueName, Main.ALARM_EXCHANGE_NAME, "");
			channel.basicConsume(queueName, true, this::handleMessage, consumerTag -> {});

			Main.ready.countDown();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}