package pro.sky.telegrambot.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import pro.sky.telegrambot.service.NotificationTaskSender;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class NotificationTaskScheduler {

    private final NotificationTaskRepository repository;
    private final NotificationTaskSender sender;

    private Logger logger = LoggerFactory.getLogger(NotificationTaskScheduler.class);


    public NotificationTaskScheduler(NotificationTaskRepository repository,
                                     NotificationTaskSender sender) {
        this.repository = repository;
        this.sender = sender;
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void findAndSendNotificationTasks() {
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        LocalDateTime preReminderTime15Minutes = currentTime.plusMinutes(15);
        LocalDateTime preReminderTime1Hour = currentTime.plusHours(1);

        List<NotificationTask> currentTasks = repository.findByDateTime(currentTime);
        List<NotificationTask> TasksAfter15Minutes = repository.findByDateTime(preReminderTime15Minutes);
        List<NotificationTask> TasksAfter1Hour = repository.findByDateTime(preReminderTime1Hour);

        for (NotificationTask task : TasksAfter1Hour

        ) {
            try {
                sender.sendNotificationTask(task);
                logger.info("Напоминание отправлено: {}", task.getId());

            } catch (Exception e) {
                logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
            }
        }

        for (NotificationTask task : TasksAfter15Minutes) {
            try {
                sender.sendNotificationTask(task);
                logger.info("Напоминание отправлено: {}", task.getId());

            } catch (Exception e) {
                logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
            }
        }

        for (NotificationTask task : currentTasks) {
            try {
                sender.sendNotificationTask(task);
                logger.info("Напоминание отправлено: {}", task.getId());
                repository.delete(task);

            } catch (Exception e) {
                logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
            }
        }
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void findAndSendNotificationTasksForMorning() {
        List<NotificationTask> allTodayTasks = repository.findAllForToday();

        for (NotificationTask task : allTodayTasks) {
            try {
                sender.sendNotificationTask(task);
                logger.info("Напоминание отправлено: {}", task.getId());

            } catch (Exception e) {
                logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
            }
        }
    }

    /*private void sendNotificationTask(NotificationTask task) {
        String messageText =
                "Напоминание!\n" +
                task.getMessageText() + "\n" +
                "Запланировано на: " +
                task.getDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy в HH:mm"));


        sender.sendMessage(task.getChatId(), messageText);
    }*/

}
