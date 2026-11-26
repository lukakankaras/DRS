package multipleworkers;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.rabbitmq.client.*;

public class Main {
	public static final String EXCHANGE_NAME = "exchange";
	public static final String QUEUE_NAME = "tasks";
	public static final String BINDING_KEY = "task";

	public static void main(String[] args) {
		ConnectionFactory connectionFactory = new ConnectionFactory();
		connectionFactory.setHost("localhost");
		
		final int MESSAGE_COUNT = 20;
		final int WORKER_COUNT = 5;
		
		CountDownLatch counter = new CountDownLatch(MESSAGE_COUNT);
		
		try(Connection connection = connectionFactory.newConnection()) {
			try(Channel channel = connection.createChannel()) {
				channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.DIRECT);
				channel.queueDeclare(QUEUE_NAME, false, true, false, null);
				channel.queueBind(QUEUE_NAME, EXCHANGE_NAME, BINDING_KEY);
			}
			
			Consumer[] consumers = new Consumer[WORKER_COUNT];
			for(int i = 0; i < consumers.length; i++) {
				consumers[i] = new Consumer(i, connection, counter);
			}
			
			Producer producer = new Producer(MESSAGE_COUNT, connection);
			
			try(ExecutorService threadPool = Executors.newFixedThreadPool(WORKER_COUNT + 1)) {
				threadPool.execute(producer);
				for(int i = 0; i < WORKER_COUNT; i++) {
					threadPool.execute(consumers[i]);
				}
			}
			
			counter.await();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
}
