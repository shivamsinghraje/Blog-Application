package com.blogapp.repository;

import com.blogapp.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findFirstByNameIgnoreCaseOrderByIdAsc(String name);


    @Query("select t from Tag t where lower(t.name) like :keyword order by lower(t.name) asc")
    List<Tag> searchByName(@Param("keyword") String keyword);
}