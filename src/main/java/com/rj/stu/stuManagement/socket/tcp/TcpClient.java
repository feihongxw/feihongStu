package com.rj.stu.stuManagement.socket.tcp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class TcpClient {
    private static final String SERVER_HOST="localhost";
    private static final int  SERVER_PORT=8888;

    public static void main(String[] args) {
        try (
                //连接到服务器
                Socket socket=new Socket(SERVER_HOST,SERVER_PORT);
                DataInputStream dis=new DataInputStream(socket.getInputStream());
                DataOutputStream dos=new DataOutputStream(socket.getOutputStream());
                Scanner scanner=new Scanner(System.in);

                ){
            System.out.println("已连接到服务器:"+SERVER_HOST+":"+SERVER_PORT);
            String userInput;
            while (true){
                System.out.println("请输入:");
                userInput=scanner.nextLine();
                //发送输入的消息
                dos.writeUTF(userInput);
                //读取服务器响应（阻塞操作，会等待服务器回复）
                String serveResponse=dis.readUTF();
                System.out.println("服务器："+serveResponse);
                //结束通信
                if("bye".equalsIgnoreCase(userInput.trim())){
                    break;
                }

            }

        }catch (IOException e){
            System.err.println("与服务器通信异常:"+e.getMessage());
            e.printStackTrace();

        }
    }
}
