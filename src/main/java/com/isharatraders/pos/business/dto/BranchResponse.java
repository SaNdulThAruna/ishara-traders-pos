package com.isharatraders.pos.business.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class BranchResponse {

    private UUID id;
    private UUID businessId;
    private String name;
    private String code;
    private String phone;
    private String address;
    private boolean active;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

}
