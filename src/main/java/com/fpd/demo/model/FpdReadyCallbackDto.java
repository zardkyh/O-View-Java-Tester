package com.fpd.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// POST {restApiUrl}/callback/fpd/ready
@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdReadyCallbackDto {
    private Integer result;         // Both  (LGDXD는 result만 포함)
    private Integer dIdx;           // InnoCare Only
    private String  serial;         // InnoCare Only
    private Integer type;           // InnoCare Only
    private Integer ofstType;       // InnoCare Only
    private Integer xrayWinMs;      // InnoCare Only
    private Integer offsetWinMs;    // InnoCare Only
    private Integer num;            // InnoCare Only
    private String  imageKey;       // InnoCare Only
    private String  userKey;        // InnoCare Only
}
