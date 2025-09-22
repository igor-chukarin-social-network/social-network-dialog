package ru.skillbox.socialnetwork.dialog.responses;

import ru.skillbox.socialnetwork.dialog.dtos.UnreadCountDto;
import ru.skillbox.socialnetwork.dialog.dtos.UpdateDialogDto;

public class UpdateDialogRs {
    String error;
    Integer timestamp;
    UpdateDialogDto data;
    String errorDescription;
}
