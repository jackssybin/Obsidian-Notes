package com.example.batch.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Job 控制器
 * 
 * 通过 HTTP 请求启动 Job
 */
@RestController
@RequestMapping("/api/job")
public class JobController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Job helloWorldJob;

    /**
     * 启动 Hello World Job
     * 
     * 访问 http://localhost:8080/api/job/run
     * 
     * @return 执行结果
     */
    @GetMapping("/run")
    public Map<String, Object> runJob() {
        Map<String, Object> result = new HashMap<>();
        try {
            // 创建 Job 参数
            // 每次运行需要不同的参数，否则会报错（Job 已经运行过）
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("timestamp", System.currentTimeMillis())
                    .toJobParameters();

            // 启动 Job
            JobExecution jobExecution = jobLauncher.run(helloWorldJob, jobParameters);

            // 返回执行结果
            result.put("success", true);
            result.put("jobName", jobExecution.getJobInstance().getJobName());
            result.put("jobExecutionId", jobExecution.getId());
            result.put("status", jobExecution.getStatus().toString());
            result.put("startTime", jobExecution.getStartTime());
            result.put("endTime", jobExecution.getEndTime());
            result.put("message", "Job 启动成功");

        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Job 启动失败: " + e.getMessage());
            result.put("error", e.getClass().getName());
        }
        return result;
    }

    /**
     * 健康检查
     * 
     * @return 健康状态
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "UP");
        result.put("message", "Spring Batch 应用正常运行");
        return result;
    }

}

