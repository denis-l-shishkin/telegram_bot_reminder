package pro.sky.telegrambot.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;
import pro.sky.telegrambot.service.NotificationTaskService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
public class NotificationTaskScheduler {

    private final NotificationTaskRepository repository;
    private final NotificationTaskService notificationTaskService;

    public NotificationTaskScheduler(NotificationTaskRepository repository,
                                     NotificationTaskService notificationTaskService) {
        this.repository = repository;
        this.notificationTaskService = notificationTaskService;
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void findNotificationTasksBeforeTime() {
        LocalDateTime currentTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        Map<LocalDateTime, String> timeToText = Map.of(
                currentTime, "сейчас",
                currentTime.plusMinutes(15), "15 минут",
                currentTime.plusHours(1), "1 час"
        );

        timeToText.forEach((time, timeText) -> {
            List<NotificationTask> tasks = repository.findByDateTime(time);
            notificationTaskService.sendNotificationTaskBeforeTimeOrNow(tasks, timeText);
        });
    }

    @Scheduled(cron = "0 48 21 * * *")
    public void findUniqueChatIdNotificationTasksToday() {
        repository.findAllForToday().stream()
                .map(NotificationTask::getChatId)
                .distinct()
                .forEach(notificationTaskService::findTodayByChatId);
    }
}
