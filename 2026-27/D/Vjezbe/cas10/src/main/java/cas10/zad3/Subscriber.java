package cas10.zad3;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class Subscriber implements Runnable {
	private final Connection connection;
	private final String name;
	private final String bindingKey;
	private Channel channel;

	public Subscriber(Connection connection, String name, String bindingKey) {
		this.connection = connection;
		this.name = name;
		this.bindingKey = bindingKey;
	}

	private void handleMessage(String consumerTag, Delivery message) {
		String value = new String(message.getBody(), StandardCharsets.UTF_8);
		System.out.println("[" + name + "] " + message.getEnvelope().getRoutingKey() + " = " + value);
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();

			String queueName = channel.queueDeclare().getQueue();
			channel.queueBind(queueName, Main.SENSOR_EXCHANGE_NAME, bindingKey);
			channel.basicConsume(queueName, true, this::handleMessage, consumerTag -> {});

			Main.ready.countDown();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}