package cas09.direct;

public class LogMessage {
	private String body;
	private String routingKey;
	
	public LogMessage(String body, String routingKey) {
		this.body = body;
		this.routingKey = routingKey;
	}
	
	public String body() {
		return body;	
	}
	
	public String routingKey() {
		return routingKey;
	}
}
