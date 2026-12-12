package cas10.zad1;

import java.util.concurrent.CountDownLatch;

import com.rabbitmq.client.*;

public class Main {
	// U postavci zadatka je navedeno da se koristi default exchange
	// Istrazite sta je default exchange, ali ja cu od vas na kolokvijumu traziti definitivno
	// da napravite exchange pa cu i u ovom primjeru umjesto default napraviti manuelno direct exchange
	public static final String EXCHANGE_NAME = "zad1_exchange";
	public static final String UPLOAD_QUEUE_NAME = "slike_za_obradu";
	public static final String GALLERY_QUEUE_NAME = "obradjene_slike";
	public static final String UPLOAD_QUEUE_BINDING_KEY = "obrada";
	public static final String GALLERY_QUEUE_BINDING_KEY = "galerija";
	
	public static final int WORKER_COUNT = 3;
	
	public static void main(String[] args) {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		
		try(Connection connection = factory.newConnection();
			Channel channel = connection.createChannel()) {
			
			channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.DIRECT);
			
			channel.queueDeclare(UPLOAD_QUEUE_NAME, true, false, false, null);
			channel.queueDeclare(GALLERY_QUEUE_NAME, true, false, false, null);
			
			channel.queueBind(UPLOAD_QUEUE_NAME, EXCHANGE_NAME, UPLOAD_QUEUE_BINDING_KEY);
			channel.queueBind(GALLERY_QUEUE_NAME, EXCHANGE_NAME, GALLERY_QUEUE_BINDING_KEY);
			
			CountDownLatch latch = new CountDownLatch(Uploader.MESSAGE_COUNT);
			Uploader uploader = new Uploader(connection);
			Gallery gallery = new Gallery(connection, latch);
			Worker[] workers = new Worker[WORKER_COUNT];
			
			for(int i = 0; i < WORKER_COUNT; i++) {
				workers[i] = new Worker(i + 1, connection);
			}
			
			Thread.sleep(5000);
			workers[2].closeChannel(); // Sluzi kao metoda crash(), mozete napraviti posebnu metodu sto radi isto
			System.out.println("[main] W3 je pao!");
			
			latch.await();
			
			gallery.closeChannel();
			
			for(int i = 0; i < 2; i++) {
				workers[i].closeChannel();
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}
