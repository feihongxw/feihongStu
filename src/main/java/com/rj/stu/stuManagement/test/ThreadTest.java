package com.rj.stu.stuManagement.test;

import static java.lang.Thread.sleep;

public class ThreadTest implements Runnable{
    static int tick=40;
    static Object object="ss";
    @Override
    public void run() {
        while (tick>0){
            synchronized (object){
                if(tick>0){
                    System.out.println(Thread.currentThread().getName()+"卖了第"+tick+"张票");
                    tick--;
                }else {
                    System.out.println("票卖完了");
                }
            }
            try {
                sleep(1000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void main(String[] args) {
        ThreadTest threadTest1=new ThreadTest();
        Thread thread1=new Thread(threadTest1,"liidehua");
        thread1.start();

        ThreadTest threadTest2=new ThreadTest();
        Thread thread2=new Thread(threadTest2,"feihong");
        thread2.start();
    }
}
