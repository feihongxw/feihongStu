package com.rj.stu.stuManagement.rabbitmq.direct;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

public class ProducerDirect {
    public static void main(String[] args) throws Exception {
        String exchangeName="exchangeName1";
        String queueName1="queueName1";
        String queueName2="queueName2";
        String queueName3="queueName3";
        String queueName4="queueName4";
        String key_1="key_1";
        String key_3="key_3";
        String key_4="key_4";

        String route="route1";
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost("localhost");
        connectionFactory.setPort(5672);
        connectionFactory.setUsername("guest");
        connectionFactory.setPassword("guest");
        Connection connection = connectionFactory.newConnection();
        Channel channel = connection.createChannel();
        /**
         * 创建交换机
         * 交换机名称
         * 交换机类型
         * 是否需要持久化
         * 是指定交换机在没有绑定时，是否需要删除
         * map<String,Object>
         */
        channel.exchangeDeclare(exchangeName,BuiltinExchangeType.DIRECT,true,false,null);
        /**
         * 创建队列
         * 队列名称
         * 是否需要持久化
         * 队列是否是私有的
         * 队列没有消费者订阅时是否自动删除
         * 一些结构化信息，
         *
         */
        channel.queueDeclare(queueName1,true,false,false,null);
        channel.queueDeclare(queueName2,true,false,false,null);
        channel.queueDeclare(queueName3,true,false,false,null);
        channel.queueDeclare(queueName4,true,false,false,null);
        /**
         * 交换机和队列绑定
         * 队列名称
         * 交换机名称
         * 路由键,直连模式下为队列名称
         */
        channel.queueBind(queueName1,exchangeName,key_1);
        channel.queueBind(queueName2,exchangeName,key_1);
        channel.queueBind(queueName3,exchangeName,key_3);
        channel.queueBind(queueName4,exchangeName,key_4);
        String msg="hello rabbitmq";
        channel.basicPublish(exchangeName,key_1,null,"key_1".getBytes());
        channel.basicPublish(exchangeName,key_3,null,"key_3".getBytes());
        channel.basicPublish(exchangeName,key_4,null,"key_4".getBytes());
        channel.close();
        connection.close();
    }

}
