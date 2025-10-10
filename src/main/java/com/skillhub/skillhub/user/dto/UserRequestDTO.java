package com.skillhub.skillhub.user.dto;

import com.skillhub.skillhub.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRequestDTO {

    @NotBlank
    @Size(max = 20)
    private String firstName;

    @NotBlank
    @Size(max = 20)
    private String lastName;

//    @Size(max = 20)
//    private String username;

    @NotBlank
    @Size(max = 20)
    private String email;

    @NotBlank
    @Size(min = 4, max = 100)
    private String password;

    private Role role;
}
