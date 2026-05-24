package com.sbeam.gameserver.repository;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class test {

    public static void main(String[] args) {
    // 自分の得意な言語で
    // Let's チャレンジ！！
    Scanner sc = new Scanner(System.in);
    List<Integer> list = new ArrayList<>();
    List<List<Integer>> allList = new ArrayList<>();

    //　目標list
    for (int i = 0;i < 3; i++) {
        list.add(sc.nextInt()); // 直接 add，不经过任何中间变量
    }
    //  絵の具入力
    int n = sc.nextInt();
    for (int i=0;i<n;i++){
        List<Integer> listN = new ArrayList<>();
        for (int j = 0; j < 3; j++) {
            listN.add(sc.nextInt());
        }
        allList.add(listN);
    }


    int[] sum=new int[n];
    for (int i = 0; i < n; i++) {
        // 通过 allRows.get(i) 就能精确拿到第 i 行的那个独立集合！
        List<Integer> currentRow = allList.get(i);
        // 集合直接计算总和
        sum[i] = (currentRow.stream().mapToInt(Integer::intValue).sum())/3;
    }
    List<Integer> sumList = Arrays.stream(sum).boxed().toList();

    boolean isSame = list.equals(sumList);
            System.out.println(isSame);
    }
}
