package io.donghun.quizy.common.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode {

    USER_CREATED("가입되었습니다."),
    USER_LOGIN("로그인되었습니다."),
    USER_READ("계정이 성공적으로 조회되었습니다.");

    private final String successMessage;
}
