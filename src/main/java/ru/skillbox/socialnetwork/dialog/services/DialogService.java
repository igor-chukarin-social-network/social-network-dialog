package ru.skillbox.socialnetwork.dialog.services;

import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.dtos.DialogDto;
import ru.skillbox.socialnetwork.dialog.model.Dialog;
import ru.skillbox.socialnetwork.dialog.repositories.DialogRepository;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogsRs;

import java.util.List;
import java.util.UUID;

@Service
public class DialogService {

    private final DialogRepository dialogRepository;
    private final MessageService messageService;

    public DialogService(DialogRepository dialogRepository, MessageService messageService) {
        this.dialogRepository = dialogRepository;
        this.messageService = messageService;
    }

    public GetDialogsRs getDialogs(Integer page, Integer size, List<String> sort) {
        List<Dialog> dialogs = dialogRepository.findAll();
        List<DialogDto> dialogDtos = dialogs.stream().map(this::toDto).toList();
        GetDialogsRs response = new GetDialogsRs();
        response.setError(null);
        response.setErrorDescription(null);
        response.setTimestamp((int) System.currentTimeMillis() / 1000);
        response.setTotal(dialogs.size());
        response.setOffset(page);
        response.setPerPage(size);
        response.setId(UUID.randomUUID());
        response.setContent(dialogDtos);
        return response;
    }

    public DialogDto toDto(Dialog dialog) {
        DialogDto dto = new DialogDto();
        dto.setId(dialog.getId());
        dto.setUnreadCount(dialog.getUnreadCount());
        dto.setConversationPartner1(dialog.getConversationPartner1());
        dto.setConversationPartner2(dialog.getConversationPartner2());
        dto.setLastMessage(messageService.toDto(dialog.getLastMessage()));
        return dto;
    }

    public Dialog toEntity(DialogDto dto) {
        Dialog dialog = new Dialog();
        dialog.setId(dto.getId());
        dialog.setUnreadCount(dto.getUnreadCount());
        dialog.setConversationPartner1(dto.getConversationPartner1());
        dialog.setConversationPartner2(dto.getConversationPartner2());
        dialog.setLastMessage(messageService.toEntity(dto.getLastMessage()));
        return dialog;
    }
}
