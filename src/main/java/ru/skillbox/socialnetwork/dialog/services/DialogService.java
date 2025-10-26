package ru.skillbox.socialnetwork.dialog.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.skillbox.socialnetwork.dialog.config.security.CustomUserPrincipal;
import ru.skillbox.socialnetwork.dialog.dtos.DialogDto;
import ru.skillbox.socialnetwork.dialog.dtos.UnreadCountDto;
import ru.skillbox.socialnetwork.dialog.model.Dialog;
import ru.skillbox.socialnetwork.dialog.repositories.DialogRepository;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogRs;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogsRs;
import ru.skillbox.socialnetwork.dialog.responses.UnreadCountRs;
import ru.skillbox.socialnetwork.dialog.responses.UpdateDialogRs;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DialogService {

    private final DialogRepository dialogRepository;
    private final MessageService messageService;

    public DialogService(DialogRepository dialogRepository, MessageService messageService) {
        this.dialogRepository = dialogRepository;
        this.messageService = messageService;
    }


    public UpdateDialogRs updateDialog(UUID dialogId) {
        return null; //TODO
    }


    public GetDialogsRs getDialogs(Integer page, Integer size, List<String> sort) {
        UUID currentUserId = getCurrentUserId();

        Sort sortSpec = parseSort(sort);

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
        UnreadCountRs response = new UnreadCountRs();
        response.setError(null);
        response.setTimestamp((int) System.currentTimeMillis() / 1000);

        UnreadCountDto data = new UnreadCountDto();
        data.setCount((int) dialogRepository.countByUnreadCountGreaterThan(0));
        response.setData(data);

        response.setData(null);
        response.setErrorDescription(null);
        return response;
    }


    public GetDialogRs getDialogByRecipientId(UUID recipientId) {
        UUID currentUserId = getCurrentUserId();

        Optional<Dialog> dialogOpt = dialogRepository
                .findByConversationPartner1AndConversationPartner2OrConversationPartner1AndConversationPartner2(
                        currentUserId, recipientId,
                        recipientId, currentUserId
                );

        DialogDto dialogDto = dialogOpt.map(this::toDto).orElse(null);

        if (dialogDto == null) {
            return new GetDialogRs();
        }

        GetDialogRs response = new GetDialogRs();
        response.setId(UUID.randomUUID());
        response.setUnreadCount(dialogDto.getUnreadCount());
        response.setLastMessage(dialogDto.getLastMessage());
        response.setConversationPartner1(dialogDto.getConversationPartner1());
        response.setConversationPartner2(dialogDto.getConversationPartner2());
        return response;
    }


    private Sort parseSort(List<String> sort) {
        if (sort == null || sort.isEmpty()) {
            return Sort.by("id").ascending();
        }

        List<Sort.Order> orders = sort.stream().map(s -> {
            String[] parts = s.split(",");
            String property = parts[0];
            Sort.Direction direction = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            return new Sort.Order(direction, property);
        }).toList();

        return Sort.by(orders);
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
            dto.setLastMessage(null); // или можно не ставить вовсе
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


    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Пользователь не аутентифицирован");
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserPrincipal) {
            return ((CustomUserPrincipal) principal).getUserId();
        } else {
            throw new RuntimeException("Неверный тип principal");
        }
    }
}