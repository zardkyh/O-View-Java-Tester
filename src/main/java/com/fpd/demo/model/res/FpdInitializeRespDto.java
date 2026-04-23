package com.fpd.demo.model.res;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fpd.demo.model.FpdDeviceInfoDto;
import com.fpd.demo.model.base.FpdBaseRespDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdInitializeRespDto implements FpdBaseRespDto {
    private Integer result;                     // Both
    private String  message;                    // Both
    private List<FpdDeviceInfoDto> devices;     // InnoCare Only
}