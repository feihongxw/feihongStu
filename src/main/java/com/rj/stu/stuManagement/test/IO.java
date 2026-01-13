package com.rj.stu.stuManagement.test;

import com.rj.stu.stuManagement.entity.Student;
import org.junit.Test;

import java.io.*;

public class IO {
    @Test
    public void test1() throws IOException {
        BufferedReader br=new BufferedReader(new FileReader("D:\\work\\test\\debug.log"));
        BufferedWriter bw=new BufferedWriter(new FileWriter("D:\\work\\test\\test1.txt"));

        int len;
//        while ((len=br.read())!=-1){
//            bw.write(len);
//        }
//        char[] chs=new char[1024];
//        while ((len=br.read(chs))!=-1){
//            bw.write(chs,0,len);
//        }
        String str;
        while ((str=br.readLine())!=null){
            bw.write(str);
            bw.newLine();
            bw.flush();
        }
        bw.close();
        br.close();
    }
    @Test
    public  void test2() throws IOException {
        FileReader fr=new FileReader("D:\\work\\test\\debug.log");
        FileWriter fw=new FileWriter("D:\\work\\test\\test2.txt");
        char[] chs=new char[1024];
        int len;
        while ((len=fr.read(chs))!=-1){
            fw.write(chs,0,len);
        }
        fw.close();
        fr.close();

    }
    @Test
    public  void test3() throws IOException {
        Reader fr=new FileReader("D:\\work\\test\\debug.log");
        Writer fw=new FileWriter("D:\\work\\test\\test2.txt");
        char[] chs=new char[1024];
        int len;
        while ((len=fr.read(chs))!=-1){
            fw.write(chs,0,len);
        }
        fw.close();
        fr.close();

    }
    @Test
    public  void test4() throws IOException {
        ObjectOutputStream oos=new ObjectOutputStream(new FileOutputStream("D:\\work\\test\\stu.tt"));
        Student student=new Student();
        student.setSno(1);
        student.setSname("feihong");
        student.setSage(12);
        student.setSaddress("虎踞路81");
        student.setSpwd("123456");
        student.setQx("all");
        oos.writeObject(student);
        oos.close();
    }
    @Test
    public  void test5() throws Exception, ClassNotFoundException {
        ObjectInputStream ois=new ObjectInputStream(new FileInputStream("D:\\work\\test\\stu5.tt"));
        Student student=(Student) ois.readObject();
        System.out.println(student.toString());
        ois.close();
    }

    @Test
    public  void test6() throws Exception, ClassNotFoundException {
        ObjectInputStream ois=new ObjectInputStream(new FileInputStream("D:\\work\\test\\stu8.tt"));
        //将文件转换成byte[]
        ByteArrayOutputStream byteArrayOutputStream=new ByteArrayOutputStream();
        byte[] bytes=new byte[1024];
        int len;
        while ((len=ois.read(bytes))!=-1){
            byteArrayOutputStream.write(bytes,0,len);
        }
        byte[] data=byteArrayOutputStream.toByteArray();
        System.out.println(data);
        //将byte[]转换成文件
        ObjectOutputStream oos=new ObjectOutputStream(new FileOutputStream("D:\\work\\test\\stu.ss"));
        oos.write(data);

//        //验证文件是否还原
//        ObjectInputStream oiss=new ObjectInputStream(new FileInputStream("D:\\work\\test\\stu.ss"));
//        Student student=(Student) oiss.readObject();
//        System.out.println(student.toString());

//        oiss.close();
        oos.close();
        byteArrayOutputStream.close();
        ois.close();
    }

    @Test
    public  void test7() throws Exception, ClassNotFoundException {
        FileInputStream fi=new FileInputStream("D:\\work\\test\\debug.log");
        //将文件转换成byte[]
        ByteArrayOutputStream byteArrayOutputStream=new ByteArrayOutputStream();
        byte[] bytes=new byte[1024];
        int len;
        while ((len=fi.read(bytes))!=-1){
            byteArrayOutputStream.write(bytes,0,len);
        }
        byte[] data=byteArrayOutputStream.toByteArray();
        System.out.println(data);
        //将byte[]转换成文件
        FileOutputStream fo=new FileOutputStream("D:\\work\\test\\test7.txt");
        fo.write(data);


        fo.close();
        byteArrayOutputStream.close();
        fi.close();
    }

}
