package com.docket.docket.ticket.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.docket.docket.ticket.entities.TicketComment;

import jakarta.persistence.LockModeType;

public interface TicketCommentRepository extends JpaRepository<TicketComment, UUID> {

    @EntityGraph(attributePaths = "author")
    Page<TicketComment> findByTicketIdAndParentIsNull(UUID ticketId, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Page<TicketComment> findByParentId(UUID parentId, Pageable pageable);

    boolean existsByIdAndTicketId(UUID id, UUID ticketId);

    boolean existsByParentId(UUID parentId);

    long countByParentId(UUID parentId);

    @Query("select new com.docket.docket.ticket.repositories.ReplyCount(c.parent.id, count(c))"
        + " from TicketComment c where c.parent.id in :parentIds group by c.parent.id")
    List<ReplyCount> countRepliesByParentIds(@Param("parentIds") Collection<UUID> parentIds);

    @Query("select new com.docket.docket.ticket.repositories.CommentMention(c.id, u)"
        + " from TicketComment c join c.mentions u where c.id in :commentIds order by u.email, u.id")
    List<CommentMention> findMentionsByCommentIds(@Param("commentIds") Collection<UUID> commentIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from TicketComment c where c.id = :id and c.ticket.id = :ticketId")
    Optional<TicketComment> pessimisticWriteLockByIdAndTicketId(@Param("id") UUID id, @Param("ticketId") UUID ticketId);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select c from TicketComment c where c.id = :id and c.ticket.id = :ticketId")
    Optional<TicketComment> pessimisticReadLockByIdAndTicketId(@Param("id") UUID id, @Param("ticketId") UUID ticketId);
}
