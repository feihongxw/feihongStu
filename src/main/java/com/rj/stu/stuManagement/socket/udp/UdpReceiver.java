package com.rj.stu.stuManagement.socket.udp;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.Socket;

public class UdpReceiver {
    //服务器监听端口
    private static final int PORT=999;
    private static final int BUFFER_SIZE=1024;


    public static void main(String[] args) {
        try(DatagramSocket socket=new DatagramSocket(PORT)) {
            System.out.println("UOP接收器启动，监听端口："+PORT);
            //缓冲区
            byte[] buffer =new byte[BUFFER_SIZE];
            //接收数据
            DatagramPacket datagramPacket=new DatagramPacket(buffer,BUFFER_SIZE);

            while (true){
                //接收数据包
                socket.receive(datagramPacket);
                //从数据包接收数据转换成字符串
                String msg=new String(datagramPacket.getData(),0,datagramPacket.getLength());
                System.out.println(""+datagramPacket.getAddress()+":"+datagramPacket.getPort()+"的消息:"+msg);
                if("bye".equalsIgnoreCase(msg.trim())){
                    break;
                }
                //重置数据包，准备接收下一个
                datagramPacket.setLength(BUFFER_SIZE);

            }

        }catch (IOException e){
            //处理网络通信异常
            System.err.println("接收数据异常："+e.getMessage());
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
