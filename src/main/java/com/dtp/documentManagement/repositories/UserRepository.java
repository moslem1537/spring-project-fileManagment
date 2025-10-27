package com.dtp.documentManagement.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dtp.documentManagement.entities.Admin;
import com.dtp.documentManagement.entities.User;

import java.util.Optional;

@Repository
public interface UserRepository extends PagingAndSortingRepository<User,Long> {
    User findByEmail(String email);

    /*@Query("SELECT count(u) FROM User u WHERE u.role IN ('UserApiRWF', 'UserApiRW', 'UserApiR', 'UserApiRF', 'UserApiW') AND u.projectId = :projectId")
    int findNumberUserApiByProject(@Param("projectId") long projectId);*/
    @Query("SELECT count(u) FROM User u WHERE u.role = 'Admin'")
    int findNumberAdmin();

    @Query("SELECT u FROM User u WHERE u.role = 'Admin'")
    Page<User> findAllAdmins(Pageable pageable);



}
