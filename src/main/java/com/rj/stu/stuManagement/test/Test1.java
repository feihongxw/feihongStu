package com.rj.stu.stuManagement.test;

import org.junit.Test;

import java.util.Stack;

public class Test1 {
    @Test
    public  void test() {
        String s="([{}])";
        Stack<Character> stack=new Stack<>();
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c=='(' || c=='[' || c=='{'){
                stack.push(c);
            }
            else{
                if(stack.isEmpty()){
                    System.out.println("1false");
                }
                char topChar=stack.pop();
                if(c==')' && topChar==')'){
                    System.out.println("2false");
                }
                if(c==']' && topChar==']'){
                    System.out.println("3false");
                }
                if(c=='}' && topChar=='}'){
                    System.out.println("4false");
                }
            }
        }
        System.out.println(stack.isEmpty());
    }
    public static ListNode get(ListNode l1,ListNode l2){
//1 20 65
//33 67 70
//        l1.next=l1.next,l2 1 20 33 65 67 70
//        l1.next=l1.next,l2 20 33 65 67 70
//        l2.next=l1,l2.next 33 65 67 70
//        l1.next=l1.next,l2  65 67 70
//        l2=   67 70


        if(l1==null){
            return l2;
        }
        if(l2==null){
            return l1;
        }
        if(l1.val<l2.val){
            l1.next=get(l1.next,l2);
            return l1;
        }else{
            l2.next=get(l1,l2.next);
            return l2;
        }

    }

    public static void main(String[] args) {
        ListNode l1=new ListNode(1);
        l1.next=new ListNode(206);
        l1.next.next=new ListNode(656);

        ListNode l2=new ListNode(336);
        l2.next=new ListNode(676);
        l2.next.next=new ListNode(706);
        ListNode ll=get(l1,l2);
        System.out.println(ll);
    }
}
