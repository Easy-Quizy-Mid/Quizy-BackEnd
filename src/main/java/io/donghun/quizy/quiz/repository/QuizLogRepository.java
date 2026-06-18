package io.donghun.quizy.quiz.repository;

import io.donghun.quizy.quiz.domain.QuizLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizLogRepository extends JpaRepository<QuizLog, Long> {
}
