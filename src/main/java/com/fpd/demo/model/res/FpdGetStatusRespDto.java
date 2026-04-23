package com.fpd.demo.model.res;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fpd.demo.model.FpdMonitoringStatusDto;
import com.fpd.demo.model.base.FpdBaseRespDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdGetStatusRespDto implements FpdBaseRespDto {
    private Integer result;     // Both
    private String  message;    // Both

    // InnoCare Only
    private String  deviceId;
    private Integer mode;
    private Integer state;
    private Integer fpdInfo;
    private Integer errorCode;
    private Integer selected;
    private String  hostId;

    // LGDXD Only (LGDXD_MONITORING 구조체)
    private FpdMonitoringStatusDto status;
}