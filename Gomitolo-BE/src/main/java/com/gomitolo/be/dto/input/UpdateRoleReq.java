package com.gomitolo.be.dto.input;

import com.gomitolo.be.enums.UserRole;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UpdateRoleReq {

    @NotNull(message = "usr-no-id")
    private Integer idUser;

    @NotNull(message = "role-ntfnd")
    private UserRole role;
}