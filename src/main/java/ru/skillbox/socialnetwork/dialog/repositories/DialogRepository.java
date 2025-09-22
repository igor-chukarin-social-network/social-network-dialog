package ru.skillbox.socialnetwork.dialog.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skillbox.socialnetwork.dialog.model.Dialog;

import java.util.Optional;
import java.util.UUID;

public interface DialogRepository extends JpaRepository<Dialog, UUID> {

    long countByUnreadCountGreaterThan(int unreadCount);

    Optional<Dialog> findByConversationPartner1OrConversationPartner2(UUID partner1, UUID partner2);
}
