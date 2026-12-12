package cas10.zad3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class FireService implements Runnable {
	private final Connection connection;
	private Channel channel;

	public FireService(Connection connection) {
		this.connection = connection;
	}

	private void handleMessage(String consumerTag, Delivery message) throws IOException {
		String value = new String(message.getBody(), StandardCharsets.UTF_8);

		if(value.equals("da")) {
			String sensor = message.getEnvelope().getRoutingKey();
			String room = sensor.substring(0, sensor.lastIndexOf('.'));
			String alarm = "POZAR: " + room + " u " + LocalTime.now().truncatedTo(ChronoUnit.SECONDS);

			channel.basicPublish(Main.ALARM_EXCHANGE_NAME, "", null, alarm.getBytes(StandardCharsets.UTF_8));
		}
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();

			String queueName = channel.queueDeclare().getQueue();
			channel.queueBind(queueName, Main.SENSOR_EXCHANGE_NAME, "*.*.dim");
			channel.basicConsume(queueName, true, this::handleMessage, consumerTag -> {});

			Main.ready.countDown();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}