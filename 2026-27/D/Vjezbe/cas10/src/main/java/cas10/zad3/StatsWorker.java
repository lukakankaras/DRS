package cas10.zad3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class StatsWorker implements Runnable {
	private static final Map<String, Double> sums = new ConcurrentHashMap<>();
	private static final Map<String, Integer> counts = new ConcurrentHashMap<>();
	private static final AtomicInteger totalProcessed = new AtomicInteger();

	private final Connection connection;
	private final String name;
	private volatile int processed;
	private Channel channel;

	public StatsWorker(Connection connection, String name) {
		this.connection = connection;
		this.name = name;
	}

	private void handleMessage(String consumerTag, Delivery message) throws IOException {
		String sensor = message.getEnvelope().getRoutingKey();
		String room = sensor.split("\\.")[1];
		double temperature = Double.parseDouble(new String(message.getBody(), StandardCharsets.UTF_8));

		try {
			Thread.sleep(200);
		}
		catch(InterruptedException e) {
			Thread.currentThread().interrupt();
		}

		sums.merge(room, temperature, Double::sum);
		counts.merge(room, 1, Integer::sum);
		processed++;
		totalProcessed.incrementAndGet();

		channel.basicAck(message.getEnvelope().getDeliveryTag(), false);
	}

	public static int totalProcessed() {
		return totalProcessed.get();
	}

	public static void printAverages() {
		StringBuilder sb = new StringBuilder("[statistika]");
		for(String room : sums.keySet()) {
			sb.append(String.format(Locale.US, " %s %.1f |", room, sums.get(room) / counts.get(room)));
		}
		System.out.println(sb);
	}

	@Override
	public String toString() {
		return name + " obradio " + processed;
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();
			channel.basicQos(1);
			channel.basicConsume(Main.STATS_QUEUE_NAME, false, this::handleMessage, consumerTag -> {});

			Main.ready.countDown();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}