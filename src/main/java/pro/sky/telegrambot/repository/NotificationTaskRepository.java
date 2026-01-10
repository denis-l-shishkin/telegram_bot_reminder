package pro.sky.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationTaskRepository extends JpaRepository<NotificationTask, Long> {
    List<NotificationTask> findByChatId(Long chatId);

    List<NotificationTask> findByDateTime(LocalDateTime currentTime);

    @Query("SELECT n FROM NotificationTask as n WHERE DATE(n.dateTime) = CURRENT_DATE AND n.chatId = :chatId ORDER BY n.dateTime")
    List<NotificationTask> findToDayByChatId(@Param("chatId") Long chatId);

    @Query("SELECT n FROM NotificationTask n WHERE DATE(n.dateTime) = CURRENT_DATE ORDER BY n.dateTime")
    List<NotificationTask> findAllForToday();

    @Query("SELECT n FROM NotificationTask n WHERE n.dateTime IN :times")
    List<NotificationTask> findByDateTimes(@Param("times") List<LocalDateTime> times);

}

