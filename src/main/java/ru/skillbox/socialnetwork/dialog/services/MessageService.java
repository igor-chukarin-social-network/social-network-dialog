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

        return GetMessagesRs.builder()
                .error(null)
                .errorDescription(null)
                .timestamp((int) System.currentTimeMillis() / 1000)
                .total((int) messages.getTotalElements())
                .totalPages((int) messages.getTotalElements())
                .perPage(size)
                .offset(page)
                .unreadCount((int) messages.stream()
                    .filter(m -> m.getReadStatus() == ReadStatus.SENT)
                    .count())
                .content(messageDtos)
                .build();
    }


    public MessageDto toDto(Message message) {
        return MessageDto.builder()
                .id(message.getId())
                .dialogId(message.getDialog().getId())
                .time(message.getTime())
                .messageText(message.getMessageText())
                .conversationPartner1(message.getConversationPartner1())
                .conversationPartner2(message.getConversationPartner2())
                .readStatus(message.getReadStatus())
                .stubDate(message.getStubDate())
                .date(message.getDate())
                .build();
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
