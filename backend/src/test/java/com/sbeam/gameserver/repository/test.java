package com.sbeam.gameserver.repository;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class test {

    public static void main(String[] args) {
// 自分の得意な言語で
        // Let's チャレンジ！！         N：人数（糖果数需要整除），M:套餐数，K：买几个套餐
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int m = sc.nextInt();
        int k = sc.nextInt();
        int[] list=new int[m];
        int sum,size=0;
        for(int i=0; i<m; i++){
            list[i]=sc.nextInt();
        }
        sum=list[0];
        for(int i=0; i<m ; i++){
            for(int j=i+1; j<m; j++){
                sum+=list[j];
                if(sum%n==0){
                    size++;
                }
            }
            sum=list[i];
        }
        System.out.println(size);
    }
}
