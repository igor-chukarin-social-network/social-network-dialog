package ru.skillbox.socialnetwork.dialog.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.config.security.SecurityService;
import ru.skillbox.socialnetwork.dialog.dtos.MessageDto;
import ru.skillbox.socialnetwork.dialog.enums.ReadStatus;
import ru.skillbox.socialnetwork.dialog.model.Dialog;
import ru.skillbox.socialnetwork.dialog.model.Message;
import ru.skillbox.socialnetwork.dialog.repositories.DialogRepository;
import ru.skillbox.socialnetwork.dialog.repositories.MessageRepository;
import ru.skillbox.socialnetwork.dialog.responses.GetMessagesRs;
import ru.skillbox.socialnetwork.dialog.utils.SortUtils;

import java.util.List;
import java.util.UUID;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final DialogRepository dialogRepository;
    private final SecurityService securityService;

    public MessageService(MessageRepository messageRepository, DialogRepository dialogRepository, SecurityService securityService) {
        this.messageRepository = messageRepository;
        this.dialogRepository = dialogRepository;
        this.securityService = securityService;
    }


    public GetMessagesRs getMessages(UUID recipientId, Integer page, Integer size, List<String> sort) {
        UUID currentUserId = securityService.getCurrentUserIdOrThrow();

        Sort sortSpec = SortUtils.parseSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortSpec);
        Page<Message> messages = messageRepository
                .findAllByConversationPartner1AndConversationPartner2OrConversationPartner1AndConversationPartner2(
                        currentUserId, recipientId,
                        recipientId, currentUserId,
                        pageable
                );

        List<MessageDto> messageDtos = messages.stream().map(this::toDto).toList();

        GetMessagesRs response = new GetMessagesRs();
        response.setError(null);
        response.setErrorDescription(null);
        response.setTimestamp((int) System.currentTimeMillis() / 1000);
        response.setTotal((int) messages.getTotalElements());
        response.setTotalPages((int) messages.getTotalElements());
        response.setPerPage(size);
        response.setOffset(page);
        response.setUnreadCount((int) messages.stream()
                .filter(m -> m.getReadStatus() == ReadStatus.SENT)
                .count());
        response.setContent(messageDtos);
        return response;
    }


    public MessageDto toDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setDialogId(message.getDialog().getId());
        dto.setTime(message.getTime());
        dto.setMessageText(message.getMessageText());
        dto.setConversationPartner1(message.getConversationPartner1());
        dto.setConversationPartner2(message.getConversationPartner2());
        dto.setReadStatus(message.getReadStatus());
        dto.setStubDate(message.getStubDate());
        dto.setDate(message.getDate());
        return dto;
    }


    public Message toEntity(MessageDto dto) {
        Message message = new Message();
        message.setId(dto.getId());

        Dialog dialog = dialogRepository.findById(dto.getDialogId())
                .orElseThrow(() -> new IllegalArgumentException("Dialog not found with id: " + dto.getDialogId()));

        message.setDialog(dialog);
        message.setTime(dto.getTime());
        message.setMessageText(dto.getMessageText());
        message.setConversationPartner1(dto.getConversationPartner1());
        message.setConversationPartner2(dto.getConversationPartner2());
        message.setReadStatus(dto.getReadStatus());
        message.setStubDate(dto.getStubDate());
        message.setDate(dto.getDate());
        return message;
    }
}
