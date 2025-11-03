package ru.skillbox.socialnetwork.dialog.responses;

import lombok.Data;
import ru.skillbox.socialnetwork.dialog.dtos.UpdateDialogDto;

@Data
public class UpdateDialogRs {
    String error;
    Integer timestamp;
    UpdateDialogDto data;
    String errorDescription;
}
