package mate.academy.taskmanagement.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import mate.academy.taskmanagement.model.Task;
import mate.academy.taskmanagement.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {
    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(notificationService, "from", "no-reply@example.com");
    }

    @Test
    void notifyTaskAssigned_enabledWithAssignee_sendsEmail() {
        ReflectionTestUtils.setField(notificationService, "enabled", true);
        final Task task = taskWithAssignee("assignee@example.com");

        notificationService.notifyTaskAssigned(task);

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());
        assertThat(captor.getValue().getTo()).containsExactly("assignee@example.com");
        assertThat(captor.getValue().getSubject()).contains("Write report");
        assertThat(captor.getValue().getFrom()).isEqualTo("no-reply@example.com");
    }

    @Test
    void notifyTaskAssigned_disabled_sendsNothing() {
        ReflectionTestUtils.setField(notificationService, "enabled", false);

        notificationService.notifyTaskAssigned(taskWithAssignee("assignee@example.com"));

        verifyNoInteractions(mailSender);
    }

    @Test
    void notifyTaskAssigned_noAssignee_sendsNothing() {
        ReflectionTestUtils.setField(notificationService, "enabled", true);

        notificationService.notifyTaskAssigned(new Task());

        verifyNoInteractions(mailSender);
    }

    @Test
    void notifyTaskAssigned_assigneeWithoutEmail_sendsNothing() {
        ReflectionTestUtils.setField(notificationService, "enabled", true);

        notificationService.notifyTaskAssigned(taskWithAssignee(null));

        verifyNoInteractions(mailSender);
    }

    @Test
    void notifyTaskAssigned_mailFails_doesNotPropagateException() {
        ReflectionTestUtils.setField(notificationService, "enabled", true);
        doThrow(new MailSendException("smtp down"))
                .when(mailSender).send(any(SimpleMailMessage.class));
        final Task task = taskWithAssignee("assignee@example.com");

        assertThatCode(() -> notificationService.notifyTaskAssigned(task))
                .doesNotThrowAnyException();
    }

    private Task taskWithAssignee(String email) {
        User assignee = new User();
        assignee.setEmail(email);
        Task task = new Task();
        task.setName("Write report");
        task.setAssignee(assignee);
        return task;
    }
}
