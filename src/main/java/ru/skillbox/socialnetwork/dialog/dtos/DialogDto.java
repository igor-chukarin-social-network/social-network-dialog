package ru.skillbox.socialnetwork.dialog.dtos;

import java.util.UUID;

public class DialogDto {
    UUID id;
    Integer unreadCount;
    UUID conversationPartner1;
    UUID conversationPartner2;
    MessageDto lastMessage;
}
