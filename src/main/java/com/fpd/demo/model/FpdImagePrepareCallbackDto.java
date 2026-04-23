package com.fpd.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// POST {restApiUrl}/callback/fpd/image/prepare
@Getter
@Setter
@ToString
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdImagePrepareCallbackDto {
    private Integer dIdx;       // InnoCare Only (LGDXD: 빈 객체)
    private String  serial;     // InnoCare Only
    private String  imageKey;   // InnoCare Only
    private String  userKey;    // InnoCare Only
}