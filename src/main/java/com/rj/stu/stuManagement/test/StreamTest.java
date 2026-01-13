package com.rj.stu.stuManagement.test;

import com.rj.stu.stuManagement.entity.Student;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class StreamTest {
    @Test
    public void test1(){
        Integer[] integers=new Integer[]{12,2323,11};
        List<Integer> list= Arrays.stream(integers).collect(Collectors.toList());
        System.out.println(list);
        Object[] integer= list.stream().toArray();
        System.out.println(integer);

    }
    @Test
    public void test2(){
        StuTest stuTest=new StuTest(1,"feihong",2,"ssdasd","123456");

        List<Integer> list=Arrays.asList(1);
        List<StuTest> list1=changeNum(list,StuTest::new);
        list1.forEach(System.out::println);
        System.out.println(stuTest);
    }
    public List<StuTest> changeNum(List<Integer> list, Function<Integer, StuTest> fun){
        List<StuTest> list1=new ArrayList<>();
        for (Integer obj:list){
            list1.add(fun.apply(obj));
        }
        return list1;
    }
    @Test
    public void test3(){
        List<String> list=Arrays.asList("java","python","c","c++","javacc");
//        list.stream().filter(s -> s.startsWith("p")).forEach(System.out::println);
//        Predicate<String> predicate1=s -> s.startsWith("j");
//        Predicate<String> predicate2=s -> s.length()==6;
//        list.stream().filter(predicate1.and(predicate2)).forEach(System.out::println);
//        list.stream().filter(s -> s.startsWith("j")&&s.length()==6).forEach(System.out::println);
       // list.stream().map(s -> s+"1").forEach(System.out::println);

        String ss= String.valueOf(list.stream().reduce((s, s2) -> s+s2));
        System.out.println(ss);
       // list= list.stream().map(s -> s+"1").collect(Collectors.toList());
       // System.out.println(list);



    }
    @Test
    public void test4(){
        List<Integer> list=Arrays.asList(1,2,3,4,5,6);


        Integer integer=list.stream().reduce(2,(s, s2) -> s+s2);

        Optional<Integer> reduce = list.stream().reduce((var1, var2) -> var1 + var2);
        System.out.println(integer);
        System.out.println(reduce);




    }



}
