package mate.academy.taskmanagement.service;

import mate.academy.taskmanagement.model.Task;

public interface NotificationService {
    void notifyTaskAssigned(Task task);
}
