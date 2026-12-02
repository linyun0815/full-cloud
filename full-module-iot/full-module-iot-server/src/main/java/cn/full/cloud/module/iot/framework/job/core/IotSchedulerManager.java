package cn.full.cloud.module.iot.framework.job.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

/**
 * IoT 模块的 Scheduler 管理类，基于 Spring TaskScheduler 实现
 *
 * 疑问：为什么 IoT 模块不复用全局的 SchedulerManager 呢？
 * 回复：项目使用 XXL-Job 作为调度中心，无法动态添加任务，所以 IoT 场景联动需要自行维护定时触发器。
 *
 * @author 芋道源码
 */
@Slf4j
public class IotSchedulerManager {

    private static final int THREAD_POOL_SIZE = 25;

    private final ThreadPoolTaskScheduler scheduler;

    private final Map<String, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    public IotSchedulerManager() {
        this.scheduler = new ThreadPoolTaskScheduler();
        this.scheduler.setPoolSize(THREAD_POOL_SIZE);
        this.scheduler.setThreadNamePrefix("iot-scheduler-");
        this.scheduler.setWaitForTasksToCompleteOnShutdown(true);
        this.scheduler.setAwaitTerminationSeconds(60);
        this.scheduler.setErrorHandler(throwable ->
                log.error("[execute][IoT 定时任务执行异常]", throwable));
    }

    public void start() {
        log.info("[start][Scheduler 初始化开始]");
        scheduler.initialize();
        log.info("[start][Scheduler 初始化完成]");
    }

    public void stop() {
        log.info("[stop][Scheduler 关闭开始]");
        scheduledTasks.values().forEach(task -> task.cancel(false));
        scheduledTasks.clear();
        scheduler.shutdown();
        log.info("[stop][Scheduler 关闭完成]");
    }

    /**
     * 添加或更新 Job
     *
     * @param jobName        任务名
     * @param job            任务逻辑
     * @param cronExpression CRON 表达式
     */
    public void addOrUpdateJob(String jobName, Runnable job, String cronExpression) {
        // 先删除旧任务，保证更新后不会重复执行
        deleteJob(jobName);
        ScheduledFuture<?> future = scheduler.schedule(job, new CronTrigger(cronExpression));
        if (future != null) {
            scheduledTasks.put(jobName, future);
        }
    }

    /**
     * 删除 Job
     *
     * @param jobName 任务名
     */
    public void deleteJob(String jobName) {
        ScheduledFuture<?> future = scheduledTasks.remove(jobName);
        if (future != null) {
            future.cancel(false);
        }
    }

    /**
     * 暂停 Job
     *
     * @param jobName 任务名
     */
    public void pauseJob(String jobName) {
        deleteJob(jobName);
    }

}
