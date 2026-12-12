package cas10.zad2;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;

import com.rabbitmq.client.*;

public class Moderator implements Runnable {
	private final Connection connection;
	private final CountDownLatch waitForQueues;
	private final Map<String, Integer> userMessageCount = new ConcurrentHashMap<>();
	private Channel channel;

	public Moderator(Connection connection, CountDownLatch waitForQueues) {
		this.connection = connection;
		this.waitForQueues = waitForQueues;
	}

	private void handleMessage(String consumerTag, Delivery message) {
		String senderName = message.getProperties().getHeaders().get("from").toString();
		String messageBody = new String(message.getBody(), StandardCharsets.UTF_8);

		userMessageCount.merge(senderName, 1, Integer::sum);
		System.out.println("[moderator] " + senderName + ": " + messageBody);
	}

	public void printStatistics() {
		System.out.println("[moderator] poruka u sobi: " + userMessageCount);
	}

	@Override
	public void run() {
		try {
			channel = connection.createChannel();

			// privatni red, vezan SAMO za javni exchange
			String queueName = channel.queueDeclare().getQueue();
			channel.queueBind(queueName, Main.PUBLIC_EXCHANGE_NAME, "");
			channel.basicConsume(queueName, true, this::handleMessage, consumerTag -> {});

			waitForQueues.countDown();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}