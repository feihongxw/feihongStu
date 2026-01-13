package com.rj.stu.stuManagement.socket.udp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.Scanner;

public class UdpSender {
    private static final String SERVER_HOST="localhost";
    private static final int  SERVER_PORT=999;

    public static void main(String[] args) {
        try (
                DatagramSocket datagramSocket=new DatagramSocket()

        ){
            //解析目标服务器的IP地址
            InetAddress address=InetAddress.getByName(SERVER_HOST);
            Scanner scanner=new Scanner(System.in);
            System.out.println("UDP发送器启动，输入消息发送到:"+SERVER_HOST+":"+SERVER_PORT);
            String userInput;
            while (true){
                System.out.println("请输入:");
                userInput=scanner.nextLine();
                //将用户输入转换成字节数组
                byte[] data=userInput.getBytes();
                //创建UDP数据包：包含数据，目标地址和端口
                DatagramPacket datagramPacket=new DatagramPacket(data,data.length,address,SERVER_PORT);
                //发送数据包
                datagramSocket.send(datagramPacket);

                //结束通信
                if("bye".equalsIgnoreCase(userInput.trim())){
                    break;
                }

            }

        }catch (IOException e){
            System.err.println("发送数据异常:"+e.getMessage());
            e.printStackTrace();

        }
    }
}
