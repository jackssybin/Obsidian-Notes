package com.example.batch.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch 配置类
 * 
 * 这个类定义了 Job 和 Step 的配置
 * 使用 @Configuration 注解标记为配置类
 * 使用 @Bean 注解定义 Bean
 */
@Configuration
public class BatchConfiguration {

    /**
     * 定义一个简单的 Tasklet Step
     * 
     * Tasklet 是最简单的 Step 实现方式
     * 适合执行简单的、非数据处理的任务
     * 
     * @param jobRepository Job 仓库
     * @param transactionManager 事务管理器
     * @return Step
     */
    @Bean
    public Step helloWorldStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager) {
        return new StepBuilder("helloWorldStep", jobRepository)
                .tasklet(helloWorldTasklet(), transactionManager)
                .build();
    }

    /**
     * 定义 Tasklet
     * 
     * Tasklet 是一个简单的任务执行器
     * 返回 RepeatStatus.FINISHED 表示任务完成
     * 
     * @return Tasklet
     */
    @Bean
    public Tasklet helloWorldTasklet() {
        return (contribution, chunkContext) -> {
            System.out.println("========================================");
            System.out.println("Hello World! 这是我的第一个 Spring Batch 应用");
            System.out.println("========================================");
            System.out.println("Job 名称: " + chunkContext.getStepContext().getJobName());
            System.out.println("Step 名称: " + chunkContext.getStepContext().getStepName());
            System.out.println("执行时间: " + System.currentTimeMillis());
            System.out.println("========================================");
            return RepeatStatus.FINISHED;
        };
    }

    /**
     * 定义 Job
     * 
     * Job 是批处理的最高级别单位
     * 由一个或多个 Step 组成
     * 
     * @param jobRepository Job 仓库
     * @param helloWorldStep Step
     * @return Job
     */
    @Bean
    public Job helloWorldJob(JobRepository jobRepository,
                             Step helloWorldStep) {
        return new JobBuilder("helloWorldJob", jobRepository)
                .start(helloWorldStep)
                .build();
    }

}

