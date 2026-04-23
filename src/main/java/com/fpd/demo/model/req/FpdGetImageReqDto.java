package com.fpd.demo.model.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FpdGetImageReqDto {
    private String  deviceId;   // InnoCare Only
    private Integer InxImgType; // InnoCare Only (1=Raw16)
    private String  subPath;    // Both
    private Integer timeoutMs;  // Both

    /**
     * InnoCare: { "deviceId": "SN12345678", "InxImgType": 1, "subPath": "images/", "timeoutMs": 30000 }
     * LGDXD:    { "subPath": "images/", "timeoutMs": 30000 }
     */
}
