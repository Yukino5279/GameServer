package com.sbeam.gameserver.repository;
import java.util.*;

// 1. 宝石类
class Gem {
    int id;
    int color;
    long value;
    public Gem(int id, int color, long value) {
        this.id = id;
        this.color = color;
        this.value = value;
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        int k = sc.nextInt();
        int m = sc.nextInt();

        Gem[] gems = new Gem[n];
        for (int i = 0; i < n; i++) {
            gems[i] = new Gem(i, sc.nextInt(), sc.nextLong());
        }

        // 🌟 核心步骤 1：将所有宝石按价值从大到小排序（贪心）  //正数交换，负数不变。  g1:8 g2:10
        Arrays.sort(gems, (g1, g2) -> Long.compare(g2.value, g1.value));

        // 记账本：记录当前口袋里每种颜色各有几个
        HashMap<Integer, Integer> colorMap = new HashMap<>();
        // 自动盯着口袋里最便宜宝石的监控（小根堆）
        PriorityQueue<Gem> pq = new PriorityQueue<>((g1, g2) -> Long.compare(g1.value, g2.value));

        long currentSum = 0;

        // 🌟 核心步骤 2：先无脑把最值钱的前 K 个塞进口袋
        for (int i = 0; i < k; i++) {
            pq.add(gems[i]);
            //k：v   颜色：数量    .getOrDefault是获取key的值，如果为空就输出设置的值（0）
            colorMap.put(gems[i].color, colorMap.getOrDefault(gems[i].color, 0) + 1);
            currentSum += gems[i].value;
        }

        // 🌟 核心步骤 3：如果一上来颜色就够了，直接收工！
        if (colorMap.size() >= m) {
            System.out.println(currentSum);
            return;
        }

        // 如果一上来颜色不够，我们需要去后面捞那些“没选过的新颜色宝石”
        long ans = -1;

        // 临时存储那些因为颜色富余可以被考虑踢掉的宝石
        PriorityQueue<Gem> removableGems = new PriorityQueue<>((g1, g2) -> Long.compare(g1.value, g2.value));
        for (Gem g : pq) {
                //从保存颜色的KV对中选出可被剔除的（颜色>1）
            if (colorMap.get(g.color) > 1) {
                removableGems.add(g);
            }
        }

        // 用来替换的计划集合
        HashSet<Integer> requiredColors = new HashSet<>();

        for (int i = k; i < n; i++) {
            Gem incoming = gems[i];
            // 如果这个宝石的颜色口袋里已经有了，它救不了我们的颜色数量，直接无视
            if (colorMap.containsKey(incoming.color)) {
                continue;
            }
            // 如果这个新颜色我们已经计划引入了，也跳过
            if (requiredColors.contains(incoming.color)) {
                continue;
            }

            // 找到了一个能拯救颜色危机的新宝石！
            requiredColors.add(incoming.color);

            // 看看口袋里有没有可以被踢掉的（数量大于1的颜色里最便宜的那个）
            while (!removableGems.isEmpty()) {
                Gem candidate = removableGems.peek();
                // 检查它现在在口袋里的数量是否依然大于 1（因为可能中途变了）
                if (colorMap.get(candidate.color) > 1) {
                    break;
                }
                removableGems.poll(); // 如果它已经不能被踢了，扔掉换下一个
            }

            if (removableGems.isEmpty()) {
                break; // 如果口袋里全都是独苗颜色，一个都不能踢，宣告失败
            }

            // 🌟 破局：踢掉便宜的，迎进新颜色的！
            Gem victim = removableGems.poll();
            currentSum = currentSum - victim.value + incoming.value;

            // 更新账本
            colorMap.put(victim.color, colorMap.get(victim.color) - 1);
            colorMap.put(incoming.color, 1);

            // 如果颜色凑够了，这就是当前最棒的答案！
            if (colorMap.size() >= m) {
                ans = currentSum;
                break;
            }
        }

        System.out.println(ans);
        sc.close();
    }
}