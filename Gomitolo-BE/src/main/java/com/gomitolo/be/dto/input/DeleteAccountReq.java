package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DeleteAccountReq {

    // ID of the user requesting account deletion
    @NotNull(message = "usr-no-id")
    private Integer idUser;

    // Password required to confirm account deletion
    @ToString.Exclude
    @NotBlank(message = "pwd-ntfnd")
    private String password;

}