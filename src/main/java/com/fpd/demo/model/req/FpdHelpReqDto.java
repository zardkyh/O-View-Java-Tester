package com.fpd.demo.model.req;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class FpdHelpReqDto {
    private String funcName;    // Both (optional, 빈 문자열이면 전체 목록)

    /**
     * { "funcName": "Connect" }
     * { "funcName": "" }
     */
}