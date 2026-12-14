package com.dangky;

import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class RabbitConfig {
    public static final String HOST = "localhost";
    public static final int PORT = 5672;
    public static final String USERNAME = "guest";
    public static final String PASSWORD = "guest";

    // Fanout exchange de phat thong bao dong thoi den ca 3 consumer
    public static final String EXCHANGE_NAME = "dangky_mon_exchange";

    // Ten cac queue rieng cho tung dich vu
    public static final String QUEUE_EMAIL = "queue_email";
    public static final String QUEUE_HOC_PHI = "queue_hoc_phi";
    public static final String QUEUE_THOI_KHOA_BIEU = "queue_thoi_khoa_bieu";

    public static Connection createConnection() throws IOException, TimeoutException {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(HOST);
        factory.setPort(PORT);
        factory.setUsername(USERNAME);
        factory.setPassword(PASSWORD);
        return factory.newConnection();
    }
}
