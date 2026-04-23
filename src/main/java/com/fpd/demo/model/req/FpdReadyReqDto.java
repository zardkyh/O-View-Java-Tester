package com.fpd.demo.model.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FpdReadyReqDto {
    private String  deviceId;     // InnoCare Only
    private Integer xrayWinMs;    // InnoCare Only
    private Integer offsetWinMs;  // InnoCare Only
    private Integer sleepTimeMs;  // InnoCare Only
    private Integer timeoutMs;    // LGDXD Only

    /**
     * InnoCare: { "deviceId": "SN12345678", "xrayWinMs": 10000, "offsetWinMs": 500, "sleepTimeMs": 100 }
     * LGDXD:    { "timeoutMs": 10000 }
     */
}
