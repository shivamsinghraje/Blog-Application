package com.blogapp.repository;

import com.blogapp.dto.UserResDto;
import com.blogapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("select new com.blogapp.dto.UserResDto(u.id, u.name) from User u order by lower(u.name), u.id")
    List<UserResDto> findAllOptions();


    // keyword is a lower-case LIKE pattern such as "%jo%"
    @Query("""
            select new com.blogapp.dto.UserResDto(u.id, u.name) from User u
            where lower(u.name) like :keyword
              and exists (select 1 from Post p where p.user = u and p.isPublished = true)
            order by lower(u.name), u.id
            """)
    List<UserResDto> searchPublishedAuthors(@Param("keyword") String keyword);
}