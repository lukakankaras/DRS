package cas09.direct;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.rabbitmq.client.*;

public class Main {
	public static final String EXCHANGE_NAME = "exchange";
	public static CountDownLatch loggerReadyHatch;
	
	public static void main(String[] args) {
		ConnectionFactory factory = new ConnectionFactory();
		
		try(Connection connection = factory.newConnection();
			Channel channel = connection.createChannel()) {
			
			channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.TOPIC);
			
			List<Logger> loggers = List.of(
			    new Logger("Errors",           "*.error",      connection),
			    new Logger("Auth",             "auth.#",       connection),
			    new Logger("All errors",       "#.error",      connection),
			    new Logger("Kernel subsystems","kernel.*.*",   connection),
			    new Logger("Everything",       "#",            connection),
			    new Logger("DB warnings",      "db.warning",   connection)
			);

			loggerReadyHatch = new CountDownLatch(loggers.size());

			Producer producer = new Producer(connection, List.of(
			    new LogMessage("User marko logged in",   "auth.info"),
			    new LogMessage("Wrong password",         "auth.error"),
			    new LogMessage("Token expired",          "auth.token.error"),
			    new LogMessage("Slow query",             "db.warning"),
			    new LogMessage("Connection lost",        "db.error"),
			    new LogMessage("Disk is full",           "kernel.disk.error"),
			    new LogMessage("CPU temperature high",   "kernel.cpu.warning"),
			    new LogMessage("Kernel started",         "kernel"),
			    new LogMessage("Auth service started",   "auth"),
			    new LogMessage("Unknown error",          "error")
			));
			
			try(ExecutorService pool = Executors.newFixedThreadPool(loggers.size())) {
				for(Logger l : loggers) {
					pool.execute(l);
				}
				
				loggerReadyHatch.await();
				
				pool.execute(producer);
			}
		} 
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}
