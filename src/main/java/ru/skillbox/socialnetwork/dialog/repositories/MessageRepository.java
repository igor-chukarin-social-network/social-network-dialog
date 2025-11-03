package ru.skillbox.socialnetwork.dialog.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.skillbox.socialnetwork.dialog.enums.ReadStatus;
import ru.skillbox.socialnetwork.dialog.model.Dialog;
import ru.skillbox.socialnetwork.dialog.model.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {

    Page<Message> findAllByConversationPartner1AndConversationPartner2OrConversationPartner1AndConversationPartner2(
            UUID partner1, UUID partner2,
            UUID partner2Alt, UUID partner1Alt,
            Pageable pageable
    );

    List<Message> findAllByDialog_IdAndReadStatus(UUID dialogId, ReadStatus readStatus);
}
