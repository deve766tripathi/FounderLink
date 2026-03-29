package in.capgemini.notification_service.service;

import in.capgemini.notification_service.dto.NotificationRequestDTO;
import in.capgemini.notification_service.entity.Notification;

import java.util.List;

public interface NotificationService {

    Notification send(NotificationRequestDTO dto);

    List<Notification> getUserNotifications(String email);
}