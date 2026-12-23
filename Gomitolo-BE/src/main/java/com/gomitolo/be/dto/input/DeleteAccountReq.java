package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DeleteAccountReq {

    // Password required to confirm account deletion
    @ToString.Exclude
    @NotBlank(message = "pwd-ntfnd")
    private String password;

}