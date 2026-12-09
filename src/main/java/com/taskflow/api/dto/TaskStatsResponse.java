package com.taskflow.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TaskStatsResponse {
    private final int totalTasks;
    private final int completedTasks;
    private final int pendingTasks;
    private final String environment;
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int total, int completed, int pendingTasks,String environment){
        this.totalTasks = total;
        this.completedTasks = completed;
        this.pendingTasks = pendingTasks;
        this.environment = environment;
        this.generatedAt = LocalDateTime.now();
    }
}
