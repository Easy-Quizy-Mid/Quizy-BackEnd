package io.donghun.quizy.quiz.service;

import io.donghun.quizy.common.constants.ErrorCode;
import io.donghun.quizy.common.exception.BusinessException;
import io.donghun.quizy.quiz.domain.Npc;
import io.donghun.quizy.quiz.domain.QuizLog;
import io.donghun.quizy.quiz.domain.Topic;
import io.donghun.quizy.quiz.dto.*;
import io.donghun.quizy.quiz.repository.NpcRepository;
import io.donghun.quizy.quiz.repository.QuizLogRepository;
import io.donghun.quizy.quiz.repository.TopicRepository;
import io.donghun.quizy.user.domain.User;
import io.donghun.quizy.user.dto.WrongAnswerResponse;
import io.donghun.quizy.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {
    private final NpcRepository npcRepository;
    private final TopicRepository topicRepository;
    private final QuizLogRepository quizLogRepository;
    private final UserRepository userRepository;

    private final ObjectMapper objectMapper;

//    private final RestClient restClient = RestClient.builder()
//            .baseUrl("http://192.168.0.11:8080")
//            .build();

    //HttpClient 설정을 커스텀하여 버전을 HTTP/1.1로 고정
    private final java.net.http.HttpClient javaHttpClient = java.net.http.HttpClient.newBuilder()
            .version(java.net.http.HttpClient.Version.HTTP_1_1)
            .build();

    private final RestClient restClient = RestClient.builder()
            .baseUrl("http://192.168.0.11:8080")
            .requestFactory(new org.springframework.http.client.JdkClientHttpRequestFactory(javaHttpClient)) // ◀ 팩토리 장착
            .build();

    @Transactional
    public QuizGenerateResponse generateAiQuiz(Long userId, QuizGenerateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        List<Npc> npcs = npcRepository.findByMajor(request.className());
        if (npcs.isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "해당 전공반의 출제 NPC가 등록되어 있지 않습니다.");
        }
        Npc selectedNpc = npcs.get(new Random().nextInt(npcs.size()));

        List<Topic> topics = topicRepository.findByNpc(selectedNpc);
        String selectedTopicName = topics.isEmpty() ? "공통 직무 기초 지식" : topics.get(new Random().nextInt(topics.size())).getName();

        AiServerDto.Request aiRequest = new AiServerDto.Request(
                request.className(),
                request.difficulty(),
                selectedTopicName,
                request.isPreviousCorrect(),
                2
        );

        try {
            String prettyJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(aiRequest);
            System.out.println("\n▲▲▲▲▲▲▲▲▲ [BACKEND -> AI SERVER REQUEST LOG] ▲▲▲▲▲▲▲▲▲");
            System.out.println(prettyJson);
            System.out.println("▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼▼\n");
        } catch (Exception e) {
            System.out.println("리퀘스트 로그 변환 실패: " + e.getMessage());
        }

        AiServerDto.Response aiResponse;
        try {
            aiResponse = restClient.post()
                    .uri("/api/ai/quizzes/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(aiRequest)
                    .retrieve()
                    .body(AiServerDto.Response.class);
        } catch (Exception e) {
            e.printStackTrace();
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "AI 서버와의 통신에 실패했습니다.");
        }

        if (aiResponse == null || aiResponse.questions() == null || aiResponse.questions().isEmpty()) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "AI 서버가 빈 퀴즈 세트를 반환했습니다.");
        }

        List<QuizGenerateResponse.QuizQueryDto> responseQuestions = aiResponse.questions().stream().map(aiQ -> {
            QuizLog quizLog = QuizLog.builder()
                    .user(user)
                    .className(aiResponse.className())
                    .topic(aiResponse.topic())
                    .difficulty(aiResponse.difficulty())
                    .npcName(aiResponse.npcName())
                    .npcDialogue(aiQ.npcDialogue())
                    .questionText(aiQ.question())
                    .option1(aiQ.option1())
                    .option2(aiQ.option2())
                    .option3(aiQ.option3())
                    .option4(aiQ.option4())
                    .correctAnswer(aiQ.answerIndex())
                    .solution(aiQ.explanation())
                    .build();

            QuizLog savedLog = quizLogRepository.save(quizLog);

            return new QuizGenerateResponse.QuizQueryDto(
                    savedLog.getId(),
                    aiQ.npcDialogue(),
                    aiQ.question(),
                    aiQ.option1(),
                    aiQ.option2(),
                    aiQ.option3(),
                    aiQ.option4(),
                    aiQ.answerIndex()
            );
        }).toList();

        return new QuizGenerateResponse(
                aiResponse.className(),
                aiResponse.difficulty(),
                aiResponse.topic(),
                aiResponse.npcName(),
                responseQuestions
        );
    }

    @Transactional
    public QuizSubmitResponse submitQuizAnswer(Long userId, QuizSubmitRequest request) {
        QuizLog quizLog = quizLogRepository.findById(request.quizLogId())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_PARAMETER, "존재하지 않는 퀴즈 로그입니다."));

        if (!quizLog.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "본인의 퀴즈 마킹 자격이 없습니다.");
        }

        if (quizLog.getChoose() != null) {
            throw new BusinessException(ErrorCode.INVALID_PARAMETER, "이미 채점이 완료된 문항입니다.");
        }

        boolean isCorrect = quizLog.getCorrectAnswer().equals(request.choose());
        int earnedScore = 0;

        if (isCorrect) {
            earnedScore = quizLog.getDifficulty().getScore();

            User user = quizLog.getUser();
            user.addScore(earnedScore);
        }

        quizLog.updateSubmitResult(request.choose(), earnedScore);

        return new QuizSubmitResponse(
                isCorrect,
                quizLog.getCorrectAnswer(),
                request.choose(),
                earnedScore,
                quizLog.getSolution()
        );
    }

    @Transactional(readOnly = true)
    public List<WrongAnswerResponse> getUserWrongAnswers(Long userId) {
        List<QuizLog> wrongLogs = quizLogRepository.findWrongAnswersByUserId(userId);

        return wrongLogs.stream()
                .map(log -> new WrongAnswerResponse(
                        log.getId(),
                        log.getClassName(),
                        log.getDifficulty(),
                        log.getTopic(),
                        log.getQuestionText(),
                        log.getOption1(),
                        log.getOption2(),
                        log.getOption3(),
                        log.getOption4(),
                        log.getCorrectAnswer(),
                        log.getChoose(),
                        log.getSolution()
                ))
                .toList();
    }
}
