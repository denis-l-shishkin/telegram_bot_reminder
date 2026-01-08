package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import pro.sky.telegrambot.scheduler.NotificationTaskScheduler;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {

    private Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);
    private final NotificationTaskRepository repository;
    private final NotificationTaskSender sender;

    private static Pattern PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2})\\s+(.+)");
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public NotificationTaskService(NotificationTaskRepository repository,
            NotificationTaskSender sender) {
        this.repository = repository;
        this.sender = sender;
    }

    public NotificationTask parseAndCreateTask(long chatId, String message) {
        Matcher matcher = PATTERN.matcher(message);

        if (matcher.matches()) {
            String dateTimeString = matcher.group(1);

            String taskText = matcher.group(2);

            try {
                LocalDateTime dateTime = LocalDateTime.parse(
                        dateTimeString,
                        DATE_TIME_FORMATTER
                );

                if (dateTime.isBefore(LocalDateTime.now())) {
                    return null;
                }

                NotificationTask task = new NotificationTask();
                task.setChatId(chatId);
                task.setMessageText(taskText);
                task.setDateTime(dateTime);

                return repository.save(task);

            } catch (Exception e) {
                return null;
            }
        }

        return null;
    }

    public boolean checkingReminderFormat(String message) {
        return PATTERN.matcher(message).matches();
    }

    public void findAllTasksByChatId(long chatId) {
        List<NotificationTask> tasks = repository.findByChatId(chatId);

        for (NotificationTask task : tasks) {
            try {
                sender.sendNotificationTask(task);
                logger.info("Напоминание отправлено: {}", task.getId());

            } catch (Exception e) {
                logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
            }
        }
    }

    public void findToDayByChatId(long chatId) {
        List<NotificationTask> tasks = repository.findToDayByChatId(chatId);


        for (NotificationTask task : tasks) {
            try {
                sender.sendNotificationTask(task);
                logger.info("Напоминание отправлено: {}", task.getId());

            } catch (Exception e) {
                logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
            }
        }
    }
}
