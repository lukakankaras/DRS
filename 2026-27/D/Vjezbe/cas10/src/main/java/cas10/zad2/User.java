package cas10.zad2;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;

public class User implements Runnable {
	private final String name;
	private final List<String> messages;
	private final Connection connection;
	private Channel channel;
	private final Random random;
	private final CountDownLatch waitForQueues;

	public User(Connection connection, String name, List<String> messages, CountDownLatch waitForQueues) {
		this.name = name;
		this.messages = messages;
		this.connection = connection;
		this.random = new Random();
		this.waitForQueues = waitForQueues;
	}

	private void handleMessage(String consumerTag, Delivery message) {
		String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);
		String senderName = message.getProperties().getHeaders().get("from").toString();
		boolean isPublic = message.getEnvelope().getExchange().equals(Main.PUBLIC_EXCHANGE_NAME);

		if(isPublic && senderName.equals(name)) {
			return;     // sopstvena poruka iz sobe
		}

		String type = isPublic ? "soba" : "privatno";
		System.out.println("[" + name + "] (" + type + ") " + senderName + ": " + messageBody);
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();

			channel.queueDeclare(name, false, true, false, null);
			channel.queueBind(name, Main.PUBLIC_EXCHANGE_NAME, "");
			channel.queueBind(name, Main.PRIVATE_EXCHANGE_NAME, name);

			channel.basicConsume(name, true, this::handleMessage, consumerTag -> {});

			waitForQueues.countDown();
			waitForQueues.await();

			// ime posiljaoca ide u header "from"
			AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
					.headers(Map.of("from", name))
					.build();

			for(String message : messages) {
				Thread.sleep(random.nextInt(500, 1501));

				if(message.startsWith("@")) {
					String[] parts = message.split(" ", 2);          // "@marko", "ostatak poruke"
					String recipientName = parts[0].substring(1);
					String messageBody = parts.length > 1 ? parts[1] : "";

					channel.basicPublish(Main.PRIVATE_EXCHANGE_NAME, recipientName, props,
							messageBody.getBytes(StandardCharsets.UTF_8));
				}
				else {
					channel.basicPublish(Main.PUBLIC_EXCHANGE_NAME, "", props,
							message.getBytes(StandardCharsets.UTF_8));
				}
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}