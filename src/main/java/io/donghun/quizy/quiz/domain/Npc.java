package io.donghun.quizy.quiz.domain;

import io.donghun.quizy.user.constants.Major;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "npc")
public class Npc {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Major major;

    @Builder
    public Npc(String name, Major major) {
        this.name = name;
        this.major = major;
    }
}
