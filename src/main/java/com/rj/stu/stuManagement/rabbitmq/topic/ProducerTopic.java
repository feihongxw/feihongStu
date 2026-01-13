package com.rj.stu.stuManagement.rabbitmq.topic;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.ArrayList;

public class ProducerTopic {
    public static void main(String[] args) throws Exception {
        String exchangeName="exchangetopic";
        String queueName5="qtopic5";
        String queueName6="qtopic6";
        String queueName7="qtopic7";
        String queueName8="qtopic8";
        String key_1="key.w";
        String key_2="key.z";
        String key_3="key.y";
        String key_4="key.a";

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
        channel.exchangeDeclare(exchangeName,BuiltinExchangeType.TOPIC,true,false,null);
        /**
         * 创建队列
         * 队列名称
         * 是否需要持久化
         * 队列是否是私有的
         * 队列没有消费者订阅时是否自动删除
         * 一些结构化信息，
         *
         */
        channel.queueDeclare(queueName5,true,false,false,null);
        channel.queueDeclare(queueName6,true,false,false,null);
        channel.queueDeclare(queueName7,true,false,false,null);
        channel.queueDeclare(queueName8,true,false,false,null);
        //简单队列模式，不绑定交换机
        channel.queueDeclare("zqueue",true,false,false,null);
        /**
         * 交换机和队列绑定
         * 队列名称
         * 交换机名称
         * 路由键,直连模式下为队列名称
         */
        channel.queueBind(queueName5,exchangeName,"wang.#");
        channel.queueBind(queueName6,exchangeName,"zi.#");
        channel.queueBind(queueName7,exchangeName,"yang.#");
        channel.queueBind(queueName8,exchangeName,"huang.#");
        String msg="hello rabbitmq";
        String[] su={"wang.zi.t","zi.yy","yang.33","huang.111","fei.oi"};
        for (int i = 0; i < su.length; i++) {
            channel.basicPublish(exchangeName,su[i], null, "key topic".getBytes());
        }

        channel.basicPublish("","zqueue",null,"key topic".getBytes());
        channel.close();
        connection.close();
        System.out.println("发送消息success");
    }

}
