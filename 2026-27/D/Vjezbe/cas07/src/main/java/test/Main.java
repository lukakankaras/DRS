package test;

import com.rabbitmq.client.*;

public class Main {
	static final String EXCHANGE = "hello-exchange";
    static final String QUEUE = "hello";
    static final String ROUTING_KEY = "pozdrav";

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        try (Connection connection = factory.newConnection()) {

            try (Channel channel = connection.createChannel()) {
                channel.exchangeDeclare(EXCHANGE, BuiltinExchangeType.DIRECT);
                channel.queueDeclare(QUEUE, true, false, false, null);
                channel.queueBind(QUEUE, EXCHANGE, ROUTING_KEY);
            }

            Thread receiver = new Thread(new Receiver(connection));
            Thread sender = new Thread(new Sender(connection));
            receiver.start();
            sender.start();
            sender.join();
            Thread.sleep(5000);   // da receiver stigne da primi posljednju poruku
        }
    }
}
