package com.rj.stu.stuManagement.test;

import org.junit.Test;

import java.util.Optional;

public class OptionalTest {

    @Test
    public void test1(){
        Optional<String> optional=Optional.of("tom");
        //Optional<String> opnull=Optional.of(null);
        Optional empty=Optional.ofNullable(null);
        if (optional.isPresent()){
            System.out.println(optional.get());
        }
            System.out.println(empty);

    }
}
