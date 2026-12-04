package cl.vicente.tasks.controller;

import cl.vicente.tasks.dto.TaskRequest;
import cl.vicente.tasks.dto.TaskResponse;
import cl.vicente.tasks.model.TaskStatus;
import cl.vicente.tasks.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@Tag(name = "Tasks", description = "CRUD for the authenticated user's tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lists my tasks (optionally filtered by status)")
    public List<TaskResponse> list(Principal principal,
                                   @RequestParam(required = false) TaskStatus status) {
        return service.list(principal.getName(), status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Gets a task by id")
    public TaskResponse get(Principal principal, @PathVariable Long id) {
        return service.get(principal.getName(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creates a task")
    public TaskResponse create(Principal principal, @Valid @RequestBody TaskRequest request) {
        return service.create(principal.getName(), request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Updates a task")
    public TaskResponse update(Principal principal, @PathVariable Long id,
                               @Valid @RequestBody TaskRequest request) {
        return service.update(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deletes a task")
    public void delete(Principal principal, @PathVariable Long id) {
        service.delete(principal.getName(), id);
    }
}
