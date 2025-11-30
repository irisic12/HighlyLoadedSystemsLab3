package com.example;

import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Channel;
import java.util.concurrent.TimeUnit;

public class ProducerApp {
    public static void main(String[] argv) throws Exception {
        System.out.println("Producer started! Connecting to RabbitMQ at: rabbitmq");

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("rabbitmq");
        factory.setUsername("guest");
        factory.setPassword("guest");

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            String QUEUE_NAME = "task_queue";
            channel.queueDeclare(QUEUE_NAME, true, false, false, null);

            int taskId = 1;
            while (true) {
                String message = "Task #" + taskId + " at " + java.time.LocalTime.now();
                channel.basicPublish("", QUEUE_NAME, null, message.getBytes());
                System.out.println("Sent: " + message);
                taskId++;
                TimeUnit.SECONDS.sleep(2);
            }
        }
    }
}