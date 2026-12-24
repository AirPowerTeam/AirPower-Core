package cn.hamm.airpower.core;

import cn.hamm.airpower.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * <h2>异步任务工具类</h2>
 *
 * @author Hamm.cn
 * @apiNote 内部线程池全进程共享，任务内的 TraceID 会自动从提交线程继承并在结束后清理
 */
@Slf4j
public final class TaskUtil {

    /**
     * 队列容量
     */
    private static final int QUEUE_CAPACITY = 1000;
    /**
     * 核心线程数（根据 CPU 核心数动态计算）
     */
    private static final int CORE_POOL_SIZE = Math.max(2, Runtime.getRuntime().availableProcessors());
    /**
     * 最大线程数
     */
    private static final int MAX_POOL_SIZE = CORE_POOL_SIZE * 2;
    /**
     * 共享线程池
     *
     * @apiNote 队列满时<b>立即拒绝</b>而不是回退到调用方线程执行
     */
    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
            CORE_POOL_SIZE,
            MAX_POOL_SIZE,
            60L,
            SECONDS,
            new LinkedBlockingQueue<>(QUEUE_CAPACITY),
            new ThreadFactory() {
                private final AtomicInteger counter = new AtomicInteger(0);

                @Override
                public Thread newThread(@NotNull Runnable r) {
                    Thread thread = new Thread(r, "airpower-task-" + counter.incrementAndGet());
                    thread.setDaemon(true);
                    return thread;
                }
            },
            new ThreadPoolExecutor.AbortPolicy()
    );

    @Contract(pure = true)
    private TaskUtil() {
    }

    /**
     * 异步执行任务
     *
     * @param runnable     任务
     * @param moreRunnable 更多任务
     * @apiNote 任务<b>内部</b>的异常只记录日志、不向调用方抛出；
     * 但线程池与队列都满时任务<b>根本不会执行</b>，此时抛
     * {@link ServiceException} 让调用方明确感知「系统繁忙」，
     * 而不是让它以为任务已提交
     */
    public static void run(Runnable runnable, Runnable... moreRunnable) {
        String traceId = TraceUtil.getTraceId();
        for (Runnable run : getRunnableList(runnable, moreRunnable)) {
            try {
                EXECUTOR.execute(() -> {
                    try {
                        TraceUtil.setTraceId(traceId);
                        run.run();
                    } catch (VirtualMachineError | LinkageError e) {
                        throw e;
                    } catch (Throwable e) {
                        // 必须传异常对象本身，只打印 getMessage() 会丢掉堆栈，线上问题无从定位
                        log.error("异步执行任务失败", e);
                    } finally {
                        // 池线程会被复用，清理 MDC 避免 TraceID 残留到下一个任务
                        TraceUtil.clearTraceId();
                    }
                });
            } catch (RejectedExecutionException e) {
                // 队列已满。不回退到调用方线程执行，否则会占住 Web 请求线程
                log.warn("异步任务队列已满（容量 {}），任务被拒绝", QUEUE_CAPACITY);
                throw new ServiceException("任务系统繁忙，请稍后重试");
            }
        }
    }

    /**
     * 线程池是否空闲（无运行中任务且队列为空）
     *
     * @return 是否空闲
     * @apiNote 供测试判定饱和与排空用。仅凭「提交一次成功」判断排空不可靠：
     * 那一刻队列里可能还压着任务
     */
    public static boolean isIdle() {
        return EXECUTOR.getActiveCount() == 0 && EXECUTOR.getQueue().isEmpty();
    }

    /**
     * 关闭线程池并等待在途任务排空
     *
     * @param timeout 最长等待时间
     * @param unit    时间单位
     * @return true 表示已优雅排空；false 表示超时或被中断
     */
    public static boolean shutdownAndAwait(long timeout, @NotNull TimeUnit unit) {
        EXECUTOR.shutdown();
        try {
            return EXECUTOR.awaitTermination(timeout, unit);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("等待异步任务池排空时被中断");
            EXECUTOR.shutdownNow();
            return false;
        }
    }

    /**
     * 获取任务列表
     *
     * @param runnable     任务
     * @param moreRunnable 更多任务
     * @return 任务列表
     */
    private static @NotNull List<Runnable> getRunnableList(Runnable runnable, Runnable[] moreRunnable) {
        List<Runnable> runnableList = new ArrayList<>();
        if (Objects.nonNull(runnable)) {
            runnableList.add(runnable);
        }
        if (Objects.nonNull(moreRunnable)) {
            runnableList.addAll(Arrays.asList(moreRunnable));
        }
        return runnableList;
    }
}
