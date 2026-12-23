package com.gomitolo.be.dto.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/*
 * all fields are optional -> PATCH and FE will send only the updated values
 * id -> got by JWT
 * pwd, role -> get by dedicated endpoints
 * */

@Getter
@Setter
@ToString
public class UpdateProfileReq {

    @Size(max = 50)
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "usrn-ntfnd"
    )
    private String username;

    @Email(message = "email-invalid")
    @Size(max = 150)
    @Pattern(
        regexp = "(?s).*\\S.*",
        message = "email-ntfnd"
    )
    private String email;

    @Size(max = 20)
    @Pattern(regexp = "(?s).*\\S.*")
    private String phoneNumber;
}