package com.campusos.common.service;

import com.campusos.user.entity.UserEntity;
import com.campusos.user.service.UserAccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {
    private final UserAccountService userAccountService;

    public AuthenticatedUserService(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    public UserEntity require(Authentication authentication) {
        return userAccountService.getByEmail(authentication.getName());
    }
}
