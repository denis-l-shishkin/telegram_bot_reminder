package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.service.NotificationTaskSender;
import pro.sky.telegrambot.service.NotificationTaskService;

import javax.annotation.PostConstruct;
import java.util.List;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final NotificationTaskService notificationTaskService;
    private final NotificationTaskSender notificationTaskSender;
    private final TelegramBot telegramBot;

    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);


    public TelegramBotUpdatesListener(
            NotificationTaskService notificationTaskService,
            NotificationTaskSender notificationTaskSender,
            TelegramBot telegramBot) {
        this.notificationTaskSender = notificationTaskSender;
        this.notificationTaskService = notificationTaskService;
        this.telegramBot = telegramBot;
    }


    private final String GREETING =
            "Привет! \n\n" +
                    "Напиши мне дату, время и задачу для напоминания.\n" +
                    "Отправь сообщение в таком формате:\n" +
                    "01.01.2026 20:00 Текст вашего напоминания.\n\n" +
                    "-----------------------\n" +
                    "Для получения описания и полного списка возможных" +
                    " действий отправь сообщение с текстом: \n\n" +
                    "/menu";

    private final String MENU =
            "Бот напоминаний пока работает в тестовом режиме!\n" +
                    "Напоминания присылаются по местному времени мск!\n" +
                    "В перспективе будет учтен часовой пояс.\n" +
                    "Напоминания приходят в 8:00 со списком всех задач на текущий день, а также за 1 час и за 15 минут до указанного времени!\n" +
                    "Отправьте сообщение для просмотра:\n\n" +
                    "/all - все задачи.\n\n" +
                    "/today - задачи на сегодня.\n\n" +
                    "---------------------------\n" +
                    "Задачи с истекшим сроком удаляются автоматически!";


    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);
            String messageText = update.message().text();
            long chatId = update.message().chat().id();
            if(messageText.equals("/start")){
                notificationTaskSender.sendMessage(chatId, GREETING);
            } else if(messageText.equals("/menu")) {
                notificationTaskSender.sendMessage(chatId, MENU);
            } else if(messageText.equals("/all")) {
                notificationTaskService.findAllTasksByChatId(chatId);
            } else if(messageText.equals("/today")) {
                notificationTaskService.findTodayByChatId(chatId);
            } else if (notificationTaskService.checkingReminderFormat(messageText)) {
                notificationTaskService.processReminder(chatId, messageText);
            }
            else {
                notificationTaskSender.sendMessage(chatId,
                        "Некорректный формат сообщения!\n\n" +
                                "Введите /start для начала работы или отправьте напоминание в формате:\n" +
                                "01.01.2026 20:00 Текст вашего напоминания."
                );
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }
}
