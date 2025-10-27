package com.dtp.documentManagement.repositories;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.Token;

import java.util.Optional;

@Repository
public interface TokenRepository  extends CrudRepository<Token,Long> {
    Optional<Token> findByToken(String token);
}
