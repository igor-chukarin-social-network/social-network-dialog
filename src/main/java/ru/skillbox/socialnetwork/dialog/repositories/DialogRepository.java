package ru.skillbox.socialnetwork.dialog.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.skillbox.socialnetwork.dialog.model.Dialog;

import java.util.Optional;
import java.util.UUID;

public interface DialogRepository extends JpaRepository<Dialog, UUID> {

    @Query("""
            SELECT d FROM Dialog d
            WHERE d.conversationPartner1 = :currentUserId
               OR d.conversationPartner2 = :currentUserId
            """)
    Page<Dialog> findDialogsByCurrentUserId(
            @Param("currentUserId") UUID currentUserId,
            Pageable pageable
    );

    Optional<Dialog> findByConversationPartner1AndConversationPartner2OrConversationPartner1AndConversationPartner2(
            UUID partner1, UUID partner2,
            UUID partner2Alt, UUID partner1Alt
    );

    Long countByConversationPartner1OrConversationPartner2AndUnreadCountGreaterThan(
            UUID partner1,
            UUID partner2,
            int unreadCount
    );

}
