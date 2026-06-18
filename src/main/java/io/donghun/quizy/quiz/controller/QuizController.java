package io.donghun.quizy.quiz.controller;

import io.donghun.quizy.common.dto.ApiResponse;
import io.donghun.quizy.quiz.dto.QuizGenerateRequest;
import io.donghun.quizy.quiz.dto.QuizGenerateResponse;
import io.donghun.quizy.quiz.dto.QuizSubmitRequest;
import io.donghun.quizy.quiz.dto.QuizSubmitResponse;
import io.donghun.quizy.quiz.service.QuizService;
import io.donghun.quizy.user.dto.AccessTokenBody;
import io.donghun.quizy.user.dto.WrongAnswerResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quizzes")
@RequiredArgsConstructor
public class QuizController {
    private final QuizService quizService;

    @PostMapping("/generate")
    public ApiResponse<QuizGenerateResponse> generateQuiz(
            @AuthenticationPrincipal AccessTokenBody loginUser,
            @Valid @RequestBody QuizGenerateRequest request
    ) {
        QuizGenerateResponse response = quizService.generateAiQuiz(loginUser.id(), request);
        return ApiResponse.ok(response, "AI 퀴즈 세트가 생성되었습니다.");
    }


    @PostMapping("/submit")
    public ApiResponse<QuizSubmitResponse> submitQuiz(
            @AuthenticationPrincipal AccessTokenBody loginUser,
            @Valid @RequestBody QuizSubmitRequest request
    ) {
        QuizSubmitResponse response = quizService.submitQuizAnswer(loginUser.id(), request);
        return ApiResponse.ok(response, "문항 채점이 완료되었습니다.");
    }

    @GetMapping("/wrong-answers")
    public ApiResponse<List<WrongAnswerResponse>> getWrongAnswers(
            @org.springframework.security.core.annotation.AuthenticationPrincipal io.donghun.quizy.user.dto.AccessTokenBody loginUser
    ) {
        List<WrongAnswerResponse> response = quizService.getUserWrongAnswers(loginUser.id());
        return ApiResponse.ok(response, "오답 노트를 성공적으로 조회했습니다.");
    }
}
