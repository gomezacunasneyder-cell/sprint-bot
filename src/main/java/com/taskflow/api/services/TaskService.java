package com.taskflow.api.services;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        List<Task> tasks;
        if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        // La guía dice title.blank(), pero ese método no existe en Java: es isBlank()
        } else if (title != null && !title.isBlank()) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(title);
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {
        return TaskResponseDTO.fromEntity(findTaskOrThrow(id));
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        Task task = new Task(requestDTO.title(), requestDTO.description());
        Task savedTask = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(savedTask);
    }

    @Transactional
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO requestDTO) {
        Task existingTask = findTaskOrThrow(id);
        existingTask.setTitle(requestDTO.title());
        existingTask.setDescription(requestDTO.description());
        Task updatedTask = taskRepository.save(existingTask);
        return TaskResponseDTO.fromEntity(updatedTask);
    }

    @Transactional
    public TaskResponseDTO markAsCompleted(Long id) {
        Task task = findTaskOrThrow(id);
        task.setCompleted(true);
        Task updated = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(updated);
    }

    // Cambia el estado de la tarea: completed = true (completada) o false (pendiente)
    @Transactional
    public TaskResponseDTO updateStatus(Long id, boolean completed) {
        Task task = findTaskOrThrow(id);
        task.setCompleted(completed);
        Task updated = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(updated);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("La tarea con ID " + id + " no existe");
        }
        taskRepository.deleteById(id);
    }

    // Sesión 4.1: el servicio habla el lenguaje del negocio. Si la tarea no existe lanza
    // ResourceNotFoundException y el GlobalExceptionHandler la convierte en 404.
    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La tarea con ID " + id + " no existe"));
    }
}
