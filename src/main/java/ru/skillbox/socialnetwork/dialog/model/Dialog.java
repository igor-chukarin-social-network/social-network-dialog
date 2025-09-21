package ru.skillbox.socialnetwork.dialog.model;

import jakarta.persistence.*;
import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dtos.MessageDto;

import java.util.UUID;

@Entity
@Data
public class Dialog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;
    Integer unreadCount;
    UUID conversationPartner1;
    UUID conversationPartner2;

    @OneToOne
    @JoinColumn(name = "last_message_id")
    Message lastMessage;
}
