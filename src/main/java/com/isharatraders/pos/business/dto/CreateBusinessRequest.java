package com.isharatraders.pos.business.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateBusinessRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 50)
    private String registrationNumber;

    @Size(max = 20)
    private String phone;

    @Email
    @NotBlank
    @Size(max = 150)
    private String email;

    @Size(max = 255)
    private String address;

    @NotBlank
    @Size(min = 3, max = 3)
    private String currency = "LKR";

}
