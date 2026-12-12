package cas10.zad1;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import com.rabbitmq.client.*;

public class Gallery {
	private final Connection connection;
	private Channel channel;
	private final CountDownLatch latch;
	private final AtomicInteger[] workerProcessCount;
	
	private final AtomicInteger imageCount;
	
	private void handleImage(String consumerTag, Delivery message) {
		String[] words = new String(message.getBody(), StandardCharsets.UTF_16).split(";");
		
		String name = words[0];
		int workerId = Integer.parseInt(words[1]);
		int size = Integer.parseInt(words[2]);
		
		workerProcessCount[workerId - 1].incrementAndGet();
		
		System.out.println("[galerija] " + name + "(W" + workerId + ", " + size + " s)	(" + imageCount.get() + "/" + Uploader.MESSAGE_COUNT + ")");
		imageCount.incrementAndGet();
		latch.countDown();
	}
	
	public void printStats() {
		System.out.print("[galerija] ");
		for(int i = 0; i < workerProcessCount.length; i++) {
			System.out.print("W" + (i + 1) + ": " + workerProcessCount[i] + " fotografija");
			if(i != workerProcessCount.length) System.out.print(", ");
		}
	}
	
	public Gallery(Connection connection, CountDownLatch latch) {
		this.connection = connection;
		this.latch = latch;
		workerProcessCount = new AtomicInteger[Main.WORKER_COUNT];
		
		for(int i = 0; i < workerProcessCount.length; i++) {
			workerProcessCount[i] = new AtomicInteger(0);
		}
		
		imageCount = new AtomicInteger(1);
		
		try {
			channel = connection.createChannel();
			
			channel.basicConsume(Main.GALLERY_QUEUE_NAME, true, this::handleImage, consumerTag -> {});
		}
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void closeChannel() {
		try {
			channel.close();	
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
}
