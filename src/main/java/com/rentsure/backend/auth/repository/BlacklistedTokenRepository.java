package com.rentsure.backend.auth.repository;

import com.rentsure.backend.auth.entity.BlacklistedToken;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BlacklistedTokenRepository extends MongoRepository<BlacklistedToken, String> {

    boolean existsByToken(String token);
}