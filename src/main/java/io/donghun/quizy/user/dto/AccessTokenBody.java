package io.donghun.quizy.user.dto;

import io.donghun.quizy.user.constants.Major;
import io.donghun.quizy.user.constants.Role;

public record AccessTokenBody(Long id, String email, Role role, Major major) {
}
