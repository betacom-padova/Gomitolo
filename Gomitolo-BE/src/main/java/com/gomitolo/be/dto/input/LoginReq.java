package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class LoginReq {

    @NotBlank(groups = ValidationGroup.Create.class,
            message = "user-ntfnd")
    private String username;

    @ToString.Exclude
    @NotBlank(groups = ValidationGroup.Create.class,
            message = "user-ntfnd")
    private String password;

}