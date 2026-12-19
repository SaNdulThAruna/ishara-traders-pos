package com.isharatraders.pos.business.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateBusinessRequest {

    private String name;
    private String registrationNumber;
    private String phone;
    private String email;
    private String address;
    private String currency = "LKR";

}
