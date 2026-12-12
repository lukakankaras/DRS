package cas10.zad3;

import java.nio.charset.StandardCharsets;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class ServerRoomMonitor implements Runnable {
	private static final double MAX_TEMPERATURE = 27;

	private final Connection connection;
	private Channel channel;

	public ServerRoomMonitor(Connection connection) {
		this.connection = connection;
	}

	private void handleMessage(String consumerTag, Delivery message) {
		double temperature = Double.parseDouble(new String(message.getBody(), StandardCharsets.UTF_8));

		if(temperature > MAX_TEMPERATURE) {
			System.out.println("[server-soba] UPOZORENJE: " + temperature + " C");
		}
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();

			String queueName = channel.queueDeclare().getQueue();
			channel.queueBind(queueName, Main.SENSOR_EXCHANGE_NAME, "*.server-soba.temp");
			channel.basicConsume(queueName, true, this::handleMessage, consumerTag -> {});

			Main.ready.countDown();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}