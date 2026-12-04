package cl.vicente.tasks.dto;

import cl.vicente.tasks.model.Task;
import cl.vicente.tasks.model.TaskStatus;
import java.time.LocalDate;

public record TaskResponse(Long id, String title, String description, TaskStatus status, LocalDate dueDate) {

    public static TaskResponse from(Task t) {
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getDueDate());
    }
}
