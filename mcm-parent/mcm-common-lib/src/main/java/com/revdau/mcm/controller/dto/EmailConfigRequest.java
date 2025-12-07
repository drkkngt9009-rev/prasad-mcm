package com.revdau.mcm.controller.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailConfigRequest {

    @NotNull
    private String accessKey;

    @NotNull
    private String secretKey;

    @NotNull
    private String region;

    @NotNull
    private String senderEmail;
}
