package cl.vicente.tasks.repository;

import cl.vicente.tasks.model.Task;
import cl.vicente.tasks.model.TaskStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserEmail(String email);

    List<Task> findByUserEmailAndStatus(String email, TaskStatus status);

    Optional<Task> findByIdAndUserEmail(Long id, String email);
}
