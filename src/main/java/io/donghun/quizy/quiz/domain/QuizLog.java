package io.donghun.quizy.quiz.domain;

import io.donghun.quizy.common.BaseEntity;
import io.donghun.quizy.quiz.constants.Difficulty;
import io.donghun.quizy.user.constants.Major;
import io.donghun.quizy.user.domain.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "quiz_log")
public class QuizLog extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "class_name", nullable = false)
    @Enumerated(EnumType.STRING)
    private Major className;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @Column(name = "npc_name", nullable = false)
    private String npcName;

    @Column(name = "npc_dialogue", nullable = false, columnDefinition = "TEXT")
    private String npcDialogue;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "option_1", nullable = false)
    private String option1;

    @Column(name = "option_2", nullable = false)
    private String option2;

    @Column(name = "option_3", nullable = false)
    private String option3;

    @Column(name = "option_4", nullable = false)
    private String option4;

    @Column(name = "correct_answer", nullable = false)
    private Integer correctAnswer;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String solution;

    private Integer choose;
    private Integer score;

    @Builder
    public QuizLog(User user, Major className, String topic, Difficulty difficulty, String npcName, String npcDialogue,
                   String questionText, String option1, String option2, String option3, String option4,
                   Integer correctAnswer, String solution) {
        this.user = user;
        this.className = className;
        this.topic = topic;
        this.difficulty = difficulty;
        this.npcName = npcName;
        this.npcDialogue = npcDialogue;
        this.questionText = questionText;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;
        this.correctAnswer = correctAnswer;
        this.solution = solution;
        this.choose = null;
        this.score = 0;
    }

    public void updateSubmitResult(int choose, int score) {
        this.choose = choose;
        this.score = score;
    }
}
