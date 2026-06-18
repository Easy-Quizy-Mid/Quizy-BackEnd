package io.donghun.quizy.quiz.repository;

import io.donghun.quizy.quiz.domain.Npc;
import io.donghun.quizy.quiz.domain.Topic;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findByNpc(Npc npc);
}
