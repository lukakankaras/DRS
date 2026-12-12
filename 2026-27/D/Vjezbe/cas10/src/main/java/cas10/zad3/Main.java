package cas10.zad3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import com.rabbitmq.client.*;

public class Main {
	public static final String SENSOR_EXCHANGE_NAME = "sensor_exchange";
	public static final String ALARM_EXCHANGE_NAME = "alarm_exchange";
	public static final String STATS_QUEUE_NAME = "temperature_stats";

	public static final AtomicInteger temperaturesSent = new AtomicInteger();
	public static CountDownLatch ready;

	public static void main(String[] args) {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");

		try(Connection connection = factory.newConnection();
			Channel channel = connection.createChannel()) {

			channel.exchangeDeclare(SENSOR_EXCHANGE_NAME, BuiltinExchangeType.TOPIC);
			channel.exchangeDeclare(ALARM_EXCHANGE_NAME, BuiltinExchangeType.FANOUT);

			channel.queueDeclare(STATS_QUEUE_NAME, true, false, true, null);
			channel.queueBind(STATS_QUEUE_NAME, SENSOR_EXCHANGE_NAME, "#.temp");

			StatsWorker statsWorker1 = new StatsWorker(connection, "S1");
			StatsWorker statsWorker2 = new StatsWorker(connection, "S2");

			List<Runnable> services = List.of(
				new Subscriber(connection, "tabla", "#"),
				new Subscriber(connection, "prizemlje", "prizemlje.#"),
				new ServerRoomMonitor(connection),
				new FireService(connection),
				new Notifier(connection, "SMS", ""),
				new Notifier(connection, "EMAIL", "Hitno! "),
				statsWorker1,
				statsWorker2
			);

			ready = new CountDownLatch(services.size());
			services.forEach(service -> new Thread(service).start());
			ready.await();

			List<Thread> simulators = new ArrayList<>();
			simulators.add(new Thread(new SensorSimulator(connection, List.of(
					"prizemlje.ulaz.vrata", "prizemlje.kuhinja.temp", "prizemlje.kuhinja.dim"))));
			simulators.add(new Thread(new SensorSimulator(connection, List.of(
					"sprat1.kancelarija.temp", "sprat1.kancelarija.vlaga",
					"sprat1.server-soba.temp", "sprat1.server-soba.dim"))));
			simulators.add(new Thread(new SensorSimulator(connection, List.of(
					"sprat2.sala.temp", "sprat2.sala.vlaga"))));

			simulators.forEach(Thread::start);
			for(Thread simulator : simulators) {
				simulator.join();
			}

			while(StatsWorker.totalProcessed() < temperaturesSent.get()) {
				Thread.sleep(100);
			}
			Thread.sleep(500);

			StatsWorker.printAverages();
			System.out.println("[statistika] " + statsWorker1 + ", " + statsWorker2);
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}