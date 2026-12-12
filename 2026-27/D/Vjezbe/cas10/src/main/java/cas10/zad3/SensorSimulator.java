package cas10.zad3;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;

public class SensorSimulator implements Runnable {
	private static final int READINGS = 20;

	private final Connection connection;
	private final List<String> sensors;
	private final Random random;

	public SensorSimulator(Connection connection, List<String> sensors) {
		this.connection = connection;
		this.sensors = sensors;
		this.random = new Random();
	}

	private String randomValue(String type) {
		return switch(type) {
			case "temp" -> String.format(Locale.US, "%.1f", 18 + random.nextDouble() * 14);
			case "vlaga" -> String.valueOf(30 + random.nextInt(51));
			case "dim" -> random.nextDouble() < 0.2 ? "da" : "ne";
			case "vrata" -> random.nextBoolean() ? "otvorena" : "zatvorena";
			default -> "?";
		};
	}

	@Override
	public void run() {
		try(Channel channel = connection.createChannel()) {
			for(int i = 0; i < READINGS; i++) {
				String sensor = sensors.get(random.nextInt(sensors.size()));
				String type = sensor.substring(sensor.lastIndexOf('.') + 1);
				String value = randomValue(type);

				if(type.equals("temp")) {
					Main.temperaturesSent.incrementAndGet();
				}

				channel.basicPublish(Main.SENSOR_EXCHANGE_NAME, sensor, null,
						value.getBytes(StandardCharsets.UTF_8));
				Thread.sleep(300);
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}