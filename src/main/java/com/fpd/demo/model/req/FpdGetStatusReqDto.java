package com.fpd.demo.model.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FpdGetStatusReqDto {
    private String deviceId;    // InnoCare Only (LGDXD: empty object)

    /**
     * InnoCare: { "deviceId": "SN12345678" }
     * LGDXD:    {}
     */
}
