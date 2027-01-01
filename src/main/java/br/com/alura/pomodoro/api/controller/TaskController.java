package br.com.alura.pomodoro.api.controller;

import br.com.alura.pomodoro.api.dto.TaskRequestDTO;
import br.com.alura.pomodoro.api.dto.TaskResponseDTO;
import br.com.alura.pomodoro.api.model.Task;
import br.com.alura.pomodoro.api.repository.TaskRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    private final List<Task> tasks = new ArrayList<>();


    @GetMapping
    public ResponseEntity<List<Task>> findAll(@RequestParam(required = false) Boolean completed) {

        if (completed == null) {
            return ResponseEntity.ok(taskRepository.findAll());
        }
            /*List<Task> filtered = tasks.stream()
                    .filter(task -> task.getCompleted().equals(completed))
                    .collect(Collectors.toList());*/

        return ResponseEntity.ok(taskRepository.findByCompleted(completed));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> findById(@PathVariable Long id) {
        /*return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());*/
        return taskRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody  TaskRequestDTO dto) {
        Task saved = taskRepository.save(toEntity(dto));
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    private Task toEntity(@Valid TaskRequestDTO dto) {
        Task task = new Task(dto.title(), dto.completed());
        return task;
    }

    private TaskResponseDTO toDTO(Task saved) {
        TaskResponseDTO response = new TaskResponseDTO(saved.getId(), saved.getTitle(), saved.getCompleted());
        return response;
    }


    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(@PathVariable Long id, @Valid @RequestBody  TaskRequestDTO dto) {

        /*return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst()
                .map(task -> {
                    task.setTitle(updated.getTitle());
                    task.setCompleted(updated.getCompleted());
                    return ResponseEntity.ok(task);
                })
                .orElse(ResponseEntity.notFound().build());*/

        return taskRepository.findById(id)
                .map(existing -> {
                    Task updated = toEntity(dto);
                        existing.setTitle(updated.getTitle());
                        existing.setCompleted(updated.getCompleted());
                        return ResponseEntity.ok(toDTO(taskRepository.save(existing)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        /*
        boolean removed = tasks.removeIf(task -> task.getId().equals(id));
        return removed ? ResponseEntity.noContent().build()
                       : ResponseEntity.notFound().build();*/

        if(!taskRepository.existsById(id)){
            return ResponseEntity.notFound().build();
        }
        taskRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }


}
