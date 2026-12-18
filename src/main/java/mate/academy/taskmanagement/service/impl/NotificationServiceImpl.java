package mate.academy.taskmanagement.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mate.academy.taskmanagement.model.Task;
import mate.academy.taskmanagement.model.User;
import mate.academy.taskmanagement.service.NotificationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final JavaMailSender mailSender;

    @Value("${notification.enabled}")
    private boolean enabled;

    @Value("${notification.from}")
    private String from;

    @Override
    public void notifyTaskAssigned(Task task) {
        User assignee = task.getAssignee();
        if (!enabled || assignee == null || assignee.getEmail() == null) {
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(assignee.getEmail());
        message.setSubject("New task assigned: " + task.getName());
        message.setText("You have been assigned to the task \"" + task.getName()
                + "\". Due date: " + task.getDueDate());
        try {
            mailSender.send(message);
        } catch (MailException e) {
            log.warn("Can't send notification to {}: {}", assignee.getEmail(), e.getMessage());
        }
    }
}
