package com.campusos.user.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campusos.user.entity.UserEntity;
import com.campusos.user.mapper.UserMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class UserAccountService {
    private final UserMapper userMapper;

    public UserAccountService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Transactional
    public UserEntity register(String email, String passwordHash, String displayName) {
        String normalizedEmail = normalizeEmail(email);
        if (findByEmail(normalizedEmail) != null) {
            throw new DuplicateEmailException();
        }

        LocalDateTime now = LocalDateTime.now();
        UserEntity user = new UserEntity();
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordHash);
        user.setDisplayName(displayName.trim());
        user.setRole("USER");
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException exception) {
            throw new DuplicateEmailException();
        }
        return user;
    }

    @Transactional(readOnly = true)
    public UserEntity getByEmail(String email) {
        UserEntity user = findByEmail(normalizeEmail(email));
        if (user == null) {
            throw new IllegalStateException("Authenticated account no longer exists");
        }
        return user;
    }

    private UserEntity findByEmail(String email) {
        return userMapper.selectOne(Wrappers.<UserEntity>lambdaQuery()
                .eq(UserEntity::getEmail, email));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
