package io.donghun.quizy.quiz.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.donghun.quizy.quiz.constants.Difficulty;
import io.donghun.quizy.user.constants.Major;

import java.util.List;

public class AiServerDto {

    public record Request(
            @JsonProperty("class_name") Major className,
            @JsonProperty("difficulty") Difficulty difficulty,
            @JsonProperty("topic") String topic,
            @JsonProperty("is_previous_correct") Boolean isPreviousCorrect,
            @JsonProperty("question_count") int questionCount
    ) {}

    public record Response(
            @JsonProperty("quiz_set_id") String quizSetId,
            @JsonProperty("class_name") Major className,
            @JsonProperty("difficulty") Difficulty difficulty,
            @JsonProperty("topic") String topic,
            @JsonProperty("npc_name") String npcName,
            @JsonProperty("questions") List<AiQuestion> questions
    ) {}

    public record AiQuestion(
            @JsonProperty("quiz_id") String quizId,
            @JsonProperty("npc_dialogue") String npcDialogue,
            @JsonProperty("question") String question,
            @JsonProperty("option1") String option1,
            @JsonProperty("option2") String option2,
            @JsonProperty("option3") String option3,
            @JsonProperty("option4") String option4,
            @JsonProperty("answer_index") int answerIndex,
            @JsonProperty("explanation") String explanation
    ) {}
}
