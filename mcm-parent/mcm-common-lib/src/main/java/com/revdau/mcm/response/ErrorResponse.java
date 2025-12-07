package com.revdau.mcm.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ErrorResponse {

    private String timestamp;
    private String message;
    private String details;

    //errorMessage, errorCode, success this fields are only for OFM
    private String errorMessage;
    private String errorCode;
    private String success;

}
