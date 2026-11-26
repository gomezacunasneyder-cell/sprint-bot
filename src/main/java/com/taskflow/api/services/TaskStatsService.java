package com.taskflow.api.services;


import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.dto.TaskStatsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TaskStatsService {
    private final TaskService taskService;
    private final String enviroment;

    public TaskStatsService(
            TaskService taskService,
        @Value("${taskflow.enviroment:Desconocido}") String enviroment)
    {
        this.taskService = taskService;
        this.enviroment = enviroment;
    }

    public TaskStatsResponse calculateStats(){
        // Paso 2 (3.1): el servicio ahora devuelve DTOs y recibe los filtros (null = sin filtro)
        List<TaskResponseDTO> tasks = taskService.getAllTasks(null, null);
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(TaskResponseDTO::completed).count();
        int pending = total - completed;
        return new TaskStatsResponse(total,completed,pending,this.enviroment);
    }
}
