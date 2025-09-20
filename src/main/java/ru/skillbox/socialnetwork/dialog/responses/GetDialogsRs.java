package ru.skillbox.socialnetwork.dialog.responses;

import ru.skillbox.socialnetwork.dialog.dtos.DialogDto;

import java.util.UUID;

public class GetDialogsRs {
    String error;
    String errorDescription;
    Integer timestamp;
    Integer total;
    Integer offset;
    Integer perPage;
    UUID id;
    DialogDto[] content;
}
