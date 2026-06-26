package com.sbeam.gameserver.repository;
import java.util.*;

public class Main {

    public static void main(String[] args) {
        // 自分の得意な言語で
        // Let's チャレンジ！！
        Scanner sc = new Scanner(System.in);
        int n=sc.nextInt();   //n个地点
        int k=sc.nextInt();   //K次移动
        int s=sc.nextInt();     //初始移动位置
        char[] a=new char[n];   //字母
        int[][] r= new int[2][n];   //两条路
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < n; i++) {
            a[i]=sc.next().charAt(0);
            int r1=sc.nextInt();
            int r2=sc.nextInt();
            r[0][i]=r1;
            r[1][i]=r2;
        }

        int sNow=s-1;

        sb.append(a[sNow]);
        for (int i = 0; i < k; i++) {
            int m = sc.nextInt();
            int nextS= r[m-1][sNow]-1;
            sb.append( a[nextS-1]);        //5 10 5
            sNow=nextS;
        }
        System.out.println(sb);
    }
}