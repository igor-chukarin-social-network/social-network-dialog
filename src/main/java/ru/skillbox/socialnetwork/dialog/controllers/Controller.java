package ru.skillbox.socialnetwork.dialog.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.skillbox.socialnetwork.dialog.responses.GetDialogsRs;
import ru.skillbox.socialnetwork.dialog.services.DialogService;

import java.util.List;
import java.util.UUID;

@RestController
public class Controller {

    private final DialogService dialogService;

    public Controller(DialogService dialogService) {
        this.dialogService = dialogService;
    }

    @PutMapping("/api/v1/dialogs/{dialogId}")
    public ResponseEntity updateDialog(@PathVariable UUID dialogId) {
        System.out.println("updateDialog");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/v1/dialogs")
    public ResponseEntity<GetDialogsRs> getDialogs(
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) List<String> sort
    ) {
        return ResponseEntity.ok(dialogService.getDialogs());
    }

    @GetMapping("/api/v1/dialogs/unread")
    public ResponseEntity unread() {
        System.out.println("unread");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/v1/dialogs/recipientId/{recipientId}")
    public ResponseEntity getDialogByRecipientId(@PathVariable UUID recipientId) {
        System.out.println("getDialogByRecipientId");
        return ResponseEntity.ok().build();
    }

    @GetMapping("/api/v1/dialogs/messages")
    public ResponseEntity getMessages(
            @RequestParam UUID recipientId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) List<String> sort
    ) {
        System.out.println("getMessages");
        return ResponseEntity.ok().build();
    }
}
