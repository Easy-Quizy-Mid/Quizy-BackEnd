package io.donghun.quizy.quiz.repository;

import io.donghun.quizy.quiz.domain.Npc;
import io.donghun.quizy.user.constants.Major;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NpcRepository extends JpaRepository<Npc, Long> {
    List<Npc> findByMajor(Major major);
}
