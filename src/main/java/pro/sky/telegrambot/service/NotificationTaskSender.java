package pro.sky.telegrambot.service;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.format.DateTimeFormatter;

@Service
public class NotificationTaskSender {

    private final TelegramBot telegramBot;

    public NotificationTaskSender(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }
    public void sendMessage(long chatId, String message) {
        telegramBot.execute(new SendMessage(chatId, message));
    }

    public void sendNotificationTask(NotificationTask task) {
        String messageText =
                "Напоминание!\n" +
                        task.getMessageText() + "\n" +
                        "Запланировано на: " +
                        task.getDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy в HH:mm"));


        sendMessage(task.getChatId(), messageText);
    }

    public void sendNotificationTaskBeforeTime(NotificationTask task,String timeText) {
        String messageText =
                "Предварительное напоминание!\n" +
                        "Через " + timeText + " у вас запланировано:\n" +
                        task.getMessageText() + "\n" +
                        "Время задачи: " +
                        task.getDateTime().format(DateTimeFormatter.ofPattern("dd.MM.yyyy в HH:mm"));


        sendMessage(task.getChatId(), messageText);
    }
}
