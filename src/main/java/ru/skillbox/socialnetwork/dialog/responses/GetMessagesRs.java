package ru.skillbox.socialnetwork.dialog.responses;

import ru.skillbox.socialnetwork.dialog.dtos.MessageDto;

public class GetMessagesRs {
    String error;
    String errorDescription;
    Integer timestamp;
    Integer total;
    Integer totalPages;
    Integer perPage;
    Integer offset;
    Integer unreadCount;
    MessageDto[] content;
}
