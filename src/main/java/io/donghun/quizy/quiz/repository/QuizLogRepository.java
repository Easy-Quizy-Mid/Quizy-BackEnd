package io.donghun.quizy.quiz.repository;

import io.donghun.quizy.quiz.domain.QuizLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizLogRepository extends JpaRepository<QuizLog, Long> {
    @Query("SELECT q FROM QuizLog q WHERE q.user.id = :userId AND q.choose IS NOT NULL AND q.choose <> q.correctAnswer")
    List<QuizLog> findWrongAnswersByUserId(@Param("userId") Long userId);
}
