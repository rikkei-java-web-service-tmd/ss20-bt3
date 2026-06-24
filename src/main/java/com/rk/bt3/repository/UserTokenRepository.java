package com.rk.bt3.repository;

import com.rk.bt3.model.UserToken;
import com.rk.bt3.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    List<UserToken> findByUserAndIsRevokedFalseAndIsExpiredFalse(AppUser user);
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findByUser(AppUser user);
}

