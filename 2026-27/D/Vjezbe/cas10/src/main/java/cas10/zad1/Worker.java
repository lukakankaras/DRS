package cas10.zad1;

import java.nio.charset.StandardCharsets;
import com.rabbitmq.client.*;

public class Worker {
	private final int id;
	private final Connection connection;
	private Channel channel = null;
	
	private void processImage(String consumerTag, Delivery message) {
		String body = new String(message.getBody(), StandardCharsets.UTF_16);
		String words[] = body.split(";");
		
		String name = words[0];
		int size = Integer.parseInt(words[1]);
		
		try {
			System.out.println("[W" + id + "] pocinje " + name + " (" + size + " s)");
			
			Thread.sleep(size * 1000);
		
			if(channel.isOpen()) {
				channel.basicAck(message.getEnvelope().getDeliveryTag(), false);
				
				channel.basicPublish(Main.EXCHANGE_NAME, Main.GALLERY_QUEUE_BINDING_KEY, null, 
						(name + ";" + id + ";" + size).getBytes(StandardCharsets.UTF_16));	
			}
		} 
		catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public Worker(int id, Connection connection) {
		this.id = id;
		this.connection = connection;
		
		try {
			channel = connection.createChannel();
		
			channel.basicQos(1);
			channel.basicConsume(Main.UPLOAD_QUEUE_NAME, false, this::processImage, consumerTag -> {});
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
