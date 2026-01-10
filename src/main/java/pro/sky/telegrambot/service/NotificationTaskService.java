package pro.sky.telegrambot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class NotificationTaskService {

    private final Logger logger = LoggerFactory.getLogger(NotificationTaskService.class);
    private final NotificationTaskRepository repository;
    private final NotificationTaskSender sender;

    private static final Pattern PATTERN = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2})\\s+(.+)");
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
        String messageText = "У вас запланированы следующие задачи:";

        if (!tasks.isEmpty()) sender.sendMessage(chatId, messageText);

        for (NotificationTask task : tasks) {
            tryCatchSendNotificationTask(task);
        }
    }

    public void findTodayByChatId(long chatId) {
        List<NotificationTask> tasks = repository.findToDayByChatId(chatId);
        String messageText = "На сегодня запланированы следующие задачи:";

        if (!tasks.isEmpty()) sender.sendMessage(chatId, messageText);

        for (NotificationTask task : tasks) {
            tryCatchSendNotificationTask(task);
        }
    }

    public void sendNotificationTaskBeforeTimeOrNow(List<NotificationTask> tasks, String timeText) {
        for (NotificationTask task : tasks) {
            if ("сейчас".equals(timeText)) {
                tryCatchSendNotificationTask(task);
            } else {
                tryCatchSendNotificationTaskBeforeTime(task, timeText);
            }
        }
    }

    public void tryCatchSendNotificationTask(NotificationTask task) {
        executeSendOperation(
                () -> sender.sendNotificationTask(task),
                task,
                true
        );
    }

    public void tryCatchSendNotificationTaskBeforeTime(NotificationTask task, String timeText) {
        executeSendOperation(
                () -> sender.sendNotificationTaskBeforeTime(task, timeText),
                task,
                false
        );
    }

    private void executeSendOperation(Runnable sendAction, NotificationTask task, boolean deleteIfTimeMatches) {
        try {
            sendAction.run();
            logger.info("Напоминание отправлено: {}", task.getId());

            if (deleteIfTimeMatches && task.getDateTime().equals(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES))) {
                repository.delete(task);
            }
        } catch (Exception e) {
            logger.info("Ошибка при отправке напоминания: {}", (task.getId() + " : " + e.getMessage()));
        }
    }

    public void processReminder(long chatId, String messageText) {
        try {
            NotificationTask task = parseAndCreateTask(chatId, messageText);

            if (task != null) {

                sender.sendMessage(chatId,
                        "Напоминание создано!\n\n" +
                                //"Дата: " + task.getDateTime() + "\n" +
                                "Дата: " + task.getDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy в HH:mm")) + "\n" +
                                "Текст: " + task.getMessageText() + "\n" +
                                "ID: " + task.getId()
                );

                logger.info("Created reminder: {}", task);
            } else {
                sender.sendMessage(chatId,
                        "Не удалось создать напоминание!\n" +
                                "Дата не может быть в прошлом!" +
                                "Проверьте формат даты.\n" +
                                "Пример: 01.01.2026 20:00 Сделать домашнюю работу."
                );
            }

        } catch (Exception e) {
            logger.error("Error processing reminder", e);
            sender.sendMessage(chatId, "Произошла ошибка при создании напоминания.");
        }
    }
}
