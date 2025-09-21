package ru.skillbox.socialnetwork.dialog.services;

import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.dtos.MessageDto;
import ru.skillbox.socialnetwork.dialog.model.Dialog;
import ru.skillbox.socialnetwork.dialog.model.Message;
import ru.skillbox.socialnetwork.dialog.repositories.DialogRepository;
import ru.skillbox.socialnetwork.dialog.repositories.MessageRepository;
import ru.skillbox.socialnetwork.dialog.responses.GetMessagesRs;

import java.util.List;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final DialogRepository dialogRepository;

    public MessageService(MessageRepository messageRepository, DialogRepository dialogRepository) {
        this.messageRepository = messageRepository;
        this.dialogRepository = dialogRepository;
    }

    public GetMessagesRs getMessages() {
        List<Message> messages = messageRepository.findAll();
        List<MessageDto> messageDtos = messages.stream().map(this::toDto).toList();
        GetMessagesRs response = new GetMessagesRs();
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

        message.setDialog(dialog); // github copilot suggests mock!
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
