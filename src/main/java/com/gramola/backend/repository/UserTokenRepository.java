package com.gramola.backend.repository;

import com.gramola.backend.domain.BarUser;
import com.gramola.backend.domain.UserToken;
import com.gramola.backend.domain.UserToken.TokenType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {

    Optional<UserToken> findByTokenAndType(String token, TokenType type);

    @Transactional
    @Modifying
    @Query("delete from UserToken t where t.bar = :bar and t.type = :type")
    void deleteByBarAndType(@Param("bar") BarUser bar, @Param("type") TokenType type);

    @Transactional
    @Modifying
    @Query("delete from UserToken t where t.bar = :bar")
    void deleteByBar(@Param("bar") BarUser bar);
}
