package cl.vicente.tasks.service;

import cl.vicente.tasks.dto.TaskRequest;
import cl.vicente.tasks.dto.TaskResponse;
import cl.vicente.tasks.exception.ResourceNotFoundException;
import cl.vicente.tasks.model.Task;
import cl.vicente.tasks.model.TaskStatus;
import cl.vicente.tasks.model.User;
import cl.vicente.tasks.repository.TaskRepository;
import cl.vicente.tasks.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Task business logic. Each user can only see and change THEIR own tasks. */
@Service
@Transactional
public class TaskService {

    private final TaskRepository tasks;
    private final UserRepository users;

    public TaskService(TaskRepository tasks, UserRepository users) {
        this.tasks = tasks;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> list(String email, TaskStatus status) {
        List<Task> result = status == null
                ? tasks.findByUserEmail(email)
                : tasks.findByUserEmailAndStatus(email, status);
        return result.stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse get(String email, Long id) {
        return TaskResponse.from(find(email, id));
    }

    public TaskResponse create(String email, TaskRequest request) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Task task = new Task(request.title(), request.description(), request.status(),
                request.dueDate(), user);
        return TaskResponse.from(tasks.save(task));
    }

    public TaskResponse update(String email, Long id, TaskRequest request) {
        Task task = find(email, id);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status() == null ? TaskStatus.PENDING : request.status());
        task.setDueDate(request.dueDate());
        return TaskResponse.from(task);
    }

    public void delete(String email, Long id) {
        tasks.delete(find(email, id));
    }

    private Task find(String email, Long id) {
        // If the task exists but belongs to another user, also respond "not found".
        return tasks.findByIdAndUserEmail(id, email)
                .orElseThrow(() -> new ResourceNotFoundException("Task " + id + " not found"));
    }
}
