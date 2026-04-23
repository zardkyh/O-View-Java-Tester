package com.fpd.demo.model.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FpdInitializeReqDto {
    private Integer discover;   // InnoCare Only
    private String  mask;       // InnoCare Only
    private Integer replyTime;  // InnoCare Only
    private String  restApiUrl; // Both (required)

    /**
     * InnoCare: { "discover": 1, "mask": "192.168.0.255", "replyTime": 3000, "restApiUrl": "http://localhost:8888" }
     * LGDXD:    { "restApiUrl": "http://localhost:8888" }
     */
}
