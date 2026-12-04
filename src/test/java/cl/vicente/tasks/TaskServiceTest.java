package cl.vicente.tasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.vicente.tasks.dto.TaskRequest;
import cl.vicente.tasks.dto.TaskResponse;
import cl.vicente.tasks.exception.ResourceNotFoundException;
import cl.vicente.tasks.model.Task;
import cl.vicente.tasks.model.TaskStatus;
import cl.vicente.tasks.model.User;
import cl.vicente.tasks.repository.TaskRepository;
import cl.vicente.tasks.repository.UserRepository;
import cl.vicente.tasks.service.TaskService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    private static final String EMAIL = "vicente@correo.cl";

    @Mock
    private TaskRepository tasks;

    @Mock
    private UserRepository users;

    @InjectMocks
    private TaskService service;

    @Test
    void createSavesTheTaskWithPendingStatusWhenNoneIsGiven() {
        User user = new User(EMAIL, "hash");
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(tasks.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        TaskResponse response = service.create(EMAIL, new TaskRequest("Study", null, null, null));

        assertThat(response.title()).isEqualTo("Study");
        assertThat(response.status()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void listWithoutAFilterReturnsAllOfTheUsersTasks() {
        User user = new User(EMAIL, "hash");
        when(tasks.findByUserEmail(EMAIL)).thenReturn(List.of(
                new Task("A", null, null, null, user),
                new Task("B", null, TaskStatus.COMPLETED, null, user)));

        assertThat(service.list(EMAIL, null)).hasSize(2);
    }

    @Test
    void getThrowsWhenTheTaskDoesNotExistOrBelongsToSomeoneElse() {
        when(tasks.findByIdAndUserEmail(99L, EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(EMAIL, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteRemovesTheMatchingTask() {
        Task task = new Task("A", null, null, null, new User(EMAIL, "hash"));
        when(tasks.findByIdAndUserEmail(1L, EMAIL)).thenReturn(Optional.of(task));

        service.delete(EMAIL, 1L);

        verify(tasks).delete(task);
    }
}
