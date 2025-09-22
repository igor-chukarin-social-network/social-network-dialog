package ru.skillbox.socialnetwork.dialog.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skillbox.socialnetwork.dialog.model.Message;

import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, UUID> {
}
