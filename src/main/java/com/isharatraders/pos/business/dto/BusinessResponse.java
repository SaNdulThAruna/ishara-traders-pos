package com.isharatraders.pos.business.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class BusinessResponse {

    private UUID id;
    private String name;
    private String registrationNumber;
    private String phone;
    private String email;
    private String address;
    private String currency;
    private boolean active;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

}
