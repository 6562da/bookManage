package com.bookmanage.test;

import com.bookmanage.dao.BookDao;
import com.bookmanage.dao.UserDao;
import com.bookmanage.util.DBUtil;
import com.bookmanage.util.ThreadPoolManager;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 并发测试程序
 * 测试系统是否能支持500并发用户
 */
public class ConcurrencyTest {

    // 测试配置
    private static final int CONCURRENT_USERS = 500; // 并发用户数
    private static final int OPERATIONS_PER_USER = 5; // 每用户操作数

    // 统计计数器
    private static final AtomicInteger successCount = new AtomicInteger(0);
    private static final AtomicInteger failCount = new AtomicInteger(0);

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("      图书管理系统 - 并发测试程序");
        System.out.println("==========================================");
        System.out.println("并发用户数: " + CONCURRENT_USERS);
        System.out.println("每用户操作数: " + OPERATIONS_PER_USER);
        System.out.println("总任务数: " + (CONCURRENT_USERS * OPERATIONS_PER_USER));
        System.out.println("------------------------------------------\n");

        ThreadPoolManager threadPool = ThreadPoolManager.getInstance();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch endLatch = new CountDownLatch(CONCURRENT_USERS);

        long startTime = System.currentTimeMillis();

        // 创建并发任务
        for (int i = 0; i < CONCURRENT_USERS; i++) {
            final int userId = i;
            threadPool.execute(() -> {
                try {
                    // 等待所有线程准备好
                    startLatch.await();

                    // 执行多次操作
                    for (int j = 0; j < OPERATIONS_PER_USER; j++) {
                        executeRandomOperation(userId, j);
                    }
                } catch (Exception e) {
                    System.err.println("用户 " + userId + " 执行失败: " + e.getMessage());
                    failCount.incrementAndGet();
                } finally {
                    endLatch.countDown();
                }
            });
        }

        // 所有线程同时开始
        System.out.println("所有线程准备就绪，开始并发测试...\n");
        startLatch.countDown();

        // 等待所有任务完成
        try {
            endLatch.await();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;

        // 输出结果
        System.out.println("\n------------------------------------------");
        System.out.println("           测试结果统计");
        System.out.println("------------------------------------------");
        System.out.println("总耗时: " + totalTime + " ms");
        System.out.println("成功操作: " + successCount.get());
        System.out.println("失败操作: " + failCount.get());
        System.out.println("平均响应时间: " + (totalTime / (double) (CONCURRENT_USERS * OPERATIONS_PER_USER)) + " ms/操作");
        System.out.println();
        System.out.println(threadPool.getStatus());
        System.out.println(DBUtil.getPoolStatus());
        System.out.println("==========================================");

        // 验证结果
        if (failCount.get() == 0) {
            System.out.println("\n✓ 测试通过! 系统成功支持 " + CONCURRENT_USERS + " 并发用户");
        } else {
            System.out.println("\n✗ 测试失败! 存在 " + failCount.get() + " 个失败操作");
        }

        // 关闭资源
        threadPool.shutdown();
        DBUtil.shutdown();
    }

    /**
     * 执行随机操作
     */
    private static void executeRandomOperation(int userId, int opIndex) {
        int operation = (userId + opIndex) % 4;

        try {
            switch (operation) {
                case 0:
                    // 查询所有图书
                    new BookDao().findAll();
                    successCount.incrementAndGet();
                    break;
                case 1:
                    // 搜索图书
                    new BookDao().search("Java");
                    successCount.incrementAndGet();
                    break;
                case 2:
                    // 查询所有用户
                    new UserDao().findAll();
                    successCount.incrementAndGet();
                    break;
                case 3:
                    // 搜索用户
                    new UserDao().search("admin");
                    successCount.incrementAndGet();
                    break;
                default:
                    new BookDao().findAll();
                    successCount.incrementAndGet();
            }
        } catch (Exception e) {
            failCount.incrementAndGet();
            System.err.println("操作失败 [用户:" + userId + " 操作:" + opIndex + "]: " + e.getMessage());
        }
    }
}
