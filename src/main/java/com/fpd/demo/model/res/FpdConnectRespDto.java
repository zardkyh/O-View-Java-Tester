package com.fpd.demo.model.res;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fpd.demo.model.base.FpdBaseRespDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdConnectRespDto implements FpdBaseRespDto {
    private Integer result;     // Both
    private String  message;    // Both
    private String  deviceId;   // InnoCare Only (연결된 장치 시리얼 번호)
}
