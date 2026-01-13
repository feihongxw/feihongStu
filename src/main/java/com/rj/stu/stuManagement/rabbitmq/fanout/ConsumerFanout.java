package com.rj.stu.stuManagement.rabbitmq.fanout;

import com.rabbitmq.client.*;

public class ConsumerFanout {
    public static void main(String[] args) throws Exception {
        String queueName = "queueNamefanout4";
        DeliverCallback deliverCallback=(consumerTage,msg)->{
            System.out.println("接收到信息"+msg.getBody());
        };
        CancelCallback cancelCallback=consumerTage->{
            System.out.println("接收被终端");
        };
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost("localhost");
        connectionFactory.setPort(5672);
        connectionFactory.setUsername("guest");
        connectionFactory.setPassword("guest");
        Connection connection = connectionFactory.newConnection();
        Channel channel = connection.createChannel();
        channel.basicConsume(queueName, true,deliverCallback,cancelCallback);
    }
}
