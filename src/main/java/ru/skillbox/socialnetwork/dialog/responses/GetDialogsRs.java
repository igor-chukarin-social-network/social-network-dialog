package ru.skillbox.socialnetwork.dialog.responses;

import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dtos.DialogDto;

import java.util.List;
import java.util.UUID;

@Data
public class GetDialogsRs {
    String error; // что это?
    String errorDescription;
    Integer timestamp; // timestamp чего?
    Integer total; // количество диалогов?
    Integer offset; // что за оффсет?
    Integer perPage; // что за perPage?
    UUID id; // id чего?
    List<DialogDto> content;
}
