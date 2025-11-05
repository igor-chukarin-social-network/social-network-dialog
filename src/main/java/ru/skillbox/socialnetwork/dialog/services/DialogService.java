package ru.skillbox.socialnetwork.dialog.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.config.security.SecurityService;
import ru.skillbox.socialnetwork.dialog.dtos.DialogDto;
import ru.skillbox.socialnetwork.dialog.dtos.UnreadCountDto;
import ru.skillbox.socialnetwork.dialog.dtos.UpdateDialogDto;
import ru.skillbox.socialnetwork.dialog.enums.ReadStatus;
import ru.skillbox.socialnetwork.dialog.model.Dialog;
import ru.skillbox.socialnetwork.dialog.model.Message;
import ru.skillbox.socialnetwork.dialog.repositories.DialogRepository;
import ru.skillbox.socialnetwork.dialog.repositories.MessageRepository;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogRs;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogsRs;
import ru.skillbox.socialnetwork.dialog.responses.UnreadCountRs;
import ru.skillbox.socialnetwork.dialog.responses.UpdateDialogRs;
import ru.skillbox.socialnetwork.exception.DialogAccessDeniedException;
import ru.skillbox.socialnetwork.exception.DialogNotFoundException;
import ru.skillbox.socialnetwork.utils.SortUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DialogService {

    private final SecurityService securityService;
    private final DialogRepository dialogRepository;
    private final MessageRepository messageRepository;
    private final MessageService messageService;

    public DialogService(DialogRepository dialogRepository, MessageService messageService, SecurityService securityService, MessageRepository messageRepository) {
        this.dialogRepository = dialogRepository;
        this.messageService = messageService;
        this.securityService = securityService;
        this.messageRepository = messageRepository;
    }


    public UpdateDialogRs markDialogRead(UUID dialogId) {
        Dialog dialog = dialogRepository.findById(dialogId)
                .orElseThrow(() -> new DialogNotFoundException(dialogId));
        UUID currentUserId = securityService.getCurrentUserIdOrThrow();
        if (!dialog.getConversationPartner1().equals(currentUserId) &&
            !dialog.getConversationPartner2().equals(currentUserId)) {
            throw new DialogAccessDeniedException(dialogId, currentUserId);
        }

        List<Message> messagesToBeMarkedRead = messageRepository.findAllByDialog_IdAndReadStatus(dialogId, ReadStatus.SENT);
        messagesToBeMarkedRead.forEach(message -> message.setReadStatus(ReadStatus.READ));
        if (!messagesToBeMarkedRead.isEmpty()) {
            messagesToBeMarkedRead.forEach(message -> message.setReadStatus(ReadStatus.READ));
            messageRepository.saveAll(messagesToBeMarkedRead);
            dialog.setUnreadCount(0);
            dialogRepository.save(dialog);
        }

        UpdateDialogRs updateDialogRs = new UpdateDialogRs();
        UpdateDialogDto updateDialogDto = new UpdateDialogDto();
        updateDialogDto.setMessage("Messages marked as read");
        updateDialogRs.setData(updateDialogDto);
        updateDialogRs.setError(null);
        updateDialogRs.setTimestamp((int) System.currentTimeMillis() / 1000);
        updateDialogRs.setErrorDescription(null);
        return updateDialogRs;
    }


    public GetDialogsRs getDialogs(Integer page, Integer size, List<String> sort) {
        UUID currentUserId = securityService.getCurrentUserIdOrThrow();

        Sort sortSpec = SortUtils.parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortSpec);
        Page<Dialog> dialogsPage = dialogRepository.
                findByConversationPartner1OrConversationPartner2(currentUserId, currentUserId, pageable);

        List<DialogDto> dialogDtos = dialogsPage.stream().map(this::toDto).toList();

        GetDialogsRs response = new GetDialogsRs();
        response.setError(null);
        response.setErrorDescription(null);
        response.setTimestamp((int) System.currentTimeMillis() / 1000);
        response.setTotal((int) dialogsPage.getTotalElements());
        response.setOffset(page);
        response.setPerPage(size);
        response.setId(UUID.randomUUID());
        response.setContent(dialogDtos);
        return response;
    }


    public UnreadCountRs getUnreadCount() {
        UUID currentUserId = securityService.getCurrentUserIdOrThrow();
        long countLong = dialogRepository
                .countByConversationPartner1OrConversationPartner2AndUnreadCountGreaterThan(currentUserId, currentUserId, 0);

        int count = countLong > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) countLong;

        UnreadCountDto data = new UnreadCountDto();
        data.setCount(count);
        UnreadCountRs response = new UnreadCountRs();
        response.setError(null);
        response.setTimestamp((int) System.currentTimeMillis() / 1000);
        response.setData(data);
        response.setErrorDescription(null);
        return response;
    }


    public GetDialogRs getDialogByRecipientId(UUID recipientId) {
        UUID currentUserId = securityService.getCurrentUserIdOrThrow();

        Dialog dialog = dialogRepository
                .findByConversationPartner1AndConversationPartner2OrConversationPartner1AndConversationPartner2(
                        currentUserId, recipientId,
                        recipientId, currentUserId
                ).orElseThrow(() -> new DialogNotFoundException(currentUserId, recipientId));

        DialogDto dialogDto = toDto(dialog);

        GetDialogRs response = new GetDialogRs();
        response.setId(UUID.randomUUID());
        response.setUnreadCount(dialogDto.getUnreadCount());
        response.setLastMessage(dialogDto.getLastMessage());
        response.setConversationPartner1(dialogDto.getConversationPartner1());
        response.setConversationPartner2(dialogDto.getConversationPartner2());
        return response;
    }


    public DialogDto toDto(Dialog dialog) {
        DialogDto dto = new DialogDto();
        dto.setId(dialog.getId());
        dto.setUnreadCount(dialog.getUnreadCount());
        dto.setConversationPartner1(dialog.getConversationPartner1());
        dto.setConversationPartner2(dialog.getConversationPartner2());

        if (dialog.getLastMessage() != null) {
            dto.setLastMessage(messageService.toDto(dialog.getLastMessage()));
        } else {
            dto.setLastMessage(null);
        }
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