package io.donghun.quizy.quiz.controller;

import io.donghun.quizy.common.dto.ApiResponse;
import io.donghun.quizy.quiz.dto.QuizGenerateRequest;
import io.donghun.quizy.quiz.dto.QuizGenerateResponse;
import io.donghun.quizy.quiz.dto.QuizSubmitRequest;
import io.donghun.quizy.quiz.dto.QuizSubmitResponse;
import io.donghun.quizy.quiz.service.QuizService;
import io.donghun.quizy.user.dto.AccessTokenBody;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
