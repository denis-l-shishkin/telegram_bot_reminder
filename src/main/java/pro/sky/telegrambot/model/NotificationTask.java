package pro.sky.telegrambot.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "notification_task")
public class NotificationTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long chatId;
    private String messageText;
    private LocalDateTime dateTime;

    public NotificationTask(long chatId, String messageText, LocalDateTime dateTime) {
        this.chatId = chatId;
        this.messageText = messageText;
        this.dateTime = dateTime;
    }

    public NotificationTask(long chatId, String messageText) {
        this.chatId = chatId;
        this.messageText = messageText;
    }

    public NotificationTask() {
    }

    public Long getId() {
        return id;
    }

    public long getChatId() {
        return chatId;
    }

    public String getMessageText() {
        return messageText;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationTask that = (NotificationTask) o;
        return Objects.equals(messageText, that.messageText)
                && Objects.equals(dateTime, that.dateTime)
                && Objects.equals(chatId, that.chatId)
                && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(messageText, dateTime, chatId);
    }

}
