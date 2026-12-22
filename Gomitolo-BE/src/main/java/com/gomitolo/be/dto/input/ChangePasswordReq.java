package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ChangePasswordReq {

    // ID of the user requesting the password change
    @NotNull(message = "usr-no-id")
    private Integer idUser;

    // Current password used to verify the user's identity
    @ToString.Exclude
    @NotBlank(message = "current-pwd-ntfnd")
    private String currentPassword;

    // New password to be stored after validation
    @ToString.Exclude
    @NotBlank(message = "new-pwd-ntfnd")
    private String newPassword;

}