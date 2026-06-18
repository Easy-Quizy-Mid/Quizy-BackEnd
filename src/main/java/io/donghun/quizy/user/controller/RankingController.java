package io.donghun.quizy.user.controller;

import io.donghun.quizy.common.dto.ApiResponse;
import io.donghun.quizy.user.dto.RankingResponse;
import io.donghun.quizy.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rankings")
@RequiredArgsConstructor
public class RankingController {
    private final UserService userService;

    @GetMapping
    public ApiResponse<List<RankingResponse>> getRankings() {
        List<RankingResponse> response = userService.getRealTimeRankings();
        return ApiResponse.ok(response, "실시간 랭킹 조회가 완료되었습니다.");
    }
}
