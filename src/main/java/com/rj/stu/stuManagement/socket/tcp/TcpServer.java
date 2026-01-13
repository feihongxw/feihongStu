package com.rj.stu.stuManagement.socket.tcp;

import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * tcp服务端
 * 1、设置要监听的端口，用于和客户端通信（端口要和客户端一致，客户端连接的ip是服务端的）
 * 2、使用ServerSocket并等待客户端连接accep
 * 3、处理客户端发来的数据
 */
public class TcpServer {
    //服务器监听端口
    private static final int PORT=8888;

    public static void main(String[] args) {
        try(ServerSocket serverSocket=new ServerSocket(PORT)) {
            System.out.println("服务器启动，监听端口："+PORT);
            while (true){
                //阻塞方法，等待客户端连接，
                Socket clientSocket=serverSocket.accept();
                System.out.println("新客户端连接："+clientSocket.getInetAddress());
                //
                new ClientHander(clientSocket).start();
            }

        }catch (IOException e){
            System.err.println("服务器异常："+e.getMessage());
            e.printStackTrace();
        }

    }
    public static class ClientHander extends Thread{
        private final Socket clientSocket;
        public ClientHander(Socket socket){
            this.clientSocket=socket;
        }
        @Override
        public void run(){
            try (
                    //数据输入流；用于读取客户端发送的消息
                    DataInputStream dataInputStream=new DataInputStream(clientSocket.getInputStream());
                    //数据输出流，用于向客户端发送相应
                    DataOutputStream dataOutputStream=new DataOutputStream(clientSocket.getOutputStream());
                    ){
                //存储从客户端读取的消息
                String clientMsg;
                //循环读取客户端消息，readUTF()返回null表示连接关闭
                while ((clientMsg=dataInputStream.readUTF())!=null){
                    System.out.println("客户端{"+clientSocket.getInetAddress()+"}:"+clientMsg);
                    String response ="服务器已收到消息:"+clientMsg;
                    //向客户端发送消息
                    dataOutputStream.writeUTF(response);
                    //结束通信
                    if("bye".equalsIgnoreCase(clientMsg.trim())){
                        break;
                    }
                }


            }catch (IOException e){
                System.err.println("客户端通信异常:"+e.getMessage());
            }finally {
                try {
                    clientSocket.close();
                    System.out.println("客户端连接已关闭："+clientSocket.getInetAddress());
                }catch (IOException e){
                    System.err.println("处理套接字异常"+e.getMessage());
                    e.printStackTrace();
                }
            }
        }

    }
}
