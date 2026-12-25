package com.blogapp.repository;

import com.blogapp.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    Optional<Post> findByIdAndIsPublishedTrue(Long id);

    // Admin: all drafts
    List<Post> findByIsPublishedFalseOrderByUpdatedAtDesc();

    // Author: only their own drafts
    List<Post> findByIsPublishedFalseAndUserIdOrderByUpdatedAtDesc(Long userId);

    @Query("select p from Post p join p.comments c where c.id = :commentId")
    Optional<Post> findByCommentId(@Param("commentId") Long commentId);


//      Search(title, content, excerpt, author name and tag name) + filters(Author, Tag, Date) +
//      pagination (sorting comes from the Pageable). Published posts only.

    @Query("""
            select p from Post p
            where p.isPublished = true
              and (:filterByAuthors = false or p.user.id in :authorIds)
              and p.publishedAt >= :publishedFrom
              and p.publishedAt < :publishedBefore
              and (:filterByTags = false
                   or exists (select 1 from p.tags ft where ft.id in :tagIds))
              and (lower(p.title) like :search
                   or lower(p.content) like :search
                   or lower(p.excerpt) like :search
                   or lower(p.user.name) like :search
                   or exists (select 1 from p.tags st where lower(st.name) like :search))
            """)
    Page<Post> searchPublishedPosts(@Param("search") String search,
                                    @Param("filterByAuthors") boolean filterByAuthors,
                                    @Param("authorIds") List<Long> authorIds,
                                    @Param("publishedFrom") LocalDateTime publishedFrom,
                                    @Param("publishedBefore") LocalDateTime publishedBefore,
                                    @Param("filterByTags") boolean filterByTags,
                                    @Param("tagIds") List<Long> tagIds,
                                    Pageable pageable);
}