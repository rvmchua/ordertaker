package com.rvmc.ordertaker.dto;

import com.rvmc.ordertaker.entity.enums.Role;

public record AdminAccountResponse(
        Long userId,
        String username,
        String email,
        Role role,
        AdminAccountStatus status,
        String displayName
) {
}
