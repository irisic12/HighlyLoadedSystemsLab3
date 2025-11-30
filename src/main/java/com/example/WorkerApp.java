package com.example;

import com.rabbitmq.client.*;
import java.util.concurrent.TimeUnit;

public class WorkerApp {
    public static void main(String[] argv) throws Exception {
        String WORKER_ID = System.getenv().getOrDefault("WORKER_ID", "unknown");
        System.out.println("Worker " + WORKER_ID + " started! Connecting to RabbitMQ at: rabbitmq");

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("rabbitmq");
        factory.setUsername("guest");
        factory.setPassword("guest");

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        String QUEUE_NAME = "task_queue";
        channel.queueDeclare(QUEUE_NAME, true, false, false, null);
        channel.basicQos(1);

        System.out.println("Worker " + WORKER_ID + " waiting for tasks...");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), "UTF-8");
            System.out.println("Worker " + WORKER_ID + " started: " + message);

            try {
                int processingTime = 2 + (int)(Math.random() * 3);
                TimeUnit.SECONDS.sleep(processingTime);
                System.out.println("Worker " + WORKER_ID + " completed: " + message + " (took " + processingTime + "s)");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
            }
        };

        channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {});
    }
}