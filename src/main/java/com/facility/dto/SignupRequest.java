package com.facility.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SignupRequest {

    @NotBlank(message = "아이디를 입력해주세요")
    @Size(min = 4, max = 20)
    private String username;

    @NotBlank(message = "비밀번호를 입력해주세요")
    @Size(min = 8)
    private String password;

    @NotBlank(message = "이메일을 입력해주세요")
    @Email
    private String email;

    @NotBlank(message = "이름을 입력해주세요")
    private String name;

    private String phone;
}
