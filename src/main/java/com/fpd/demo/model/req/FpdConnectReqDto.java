package com.fpd.demo.model.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FpdConnectReqDto {
    private String  deviceId;   // InnoCare Only (serial number)
    private String  addr;       // LGDXD Only (IP address)
    private Integer timeoutMs;  // LGDXD Only

    /**
     * InnoCare: { "deviceId": "SN12345678" }
     * LGDXD:    { "addr": "192.168.0.100", "timeoutMs": 5000 }
     */
}
