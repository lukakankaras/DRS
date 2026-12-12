package cas10.zad2;

import java.util.List;
import java.util.concurrent.CountDownLatch;

import com.rabbitmq.client.*;

public class Main {
	public static final String PUBLIC_EXCHANGE_NAME = "public_exchange";
	public static final String PRIVATE_EXCHANGE_NAME = "private_exchange";

	public static void main(String[] args) {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");

		try(Connection connection = factory.newConnection();
			Channel channel = connection.createChannel()) {

			channel.exchangeDeclare(PUBLIC_EXCHANGE_NAME, BuiltinExchangeType.FANOUT);
			channel.exchangeDeclare(PRIVATE_EXCHANGE_NAME, BuiltinExchangeType.DIRECT);

			// 3 korisnika + moderator moraju vezati svoje redove prije prvog slanja
			CountDownLatch waitForQueues = new CountDownLatch(4);

			List<User> users = List.of(
				new User(connection, "ana", List.of(
						"Zdravo svima!",
						"@marko Jesi li zavrsio zadatak?",
						"Vidimo se sjutra"), waitForQueues),
				new User(connection, "marko", List.of(
						"Cao!",
						"@ana Skoro, fali mi jos fanout",
						"@jovana Posalji mi kod"), waitForQueues),
				new User(connection, "jovana", List.of(
						"Ko je za pauzu?",
						"@marko Evo saljem"), waitForQueues)
			);

			Moderator moderator = new Moderator(connection, waitForQueues);
			new Thread(moderator).start();

			List<Thread> userThreads = users.stream().map(Thread::new).toList();
			userThreads.forEach(Thread::start);

			for(Thread t : userThreads) {
				t.join();                 // cekamo da svi posalju sve poruke
			}
			Thread.sleep(1000);           // da posljednje poruke stignu do primalaca

			moderator.printStatistics();
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}