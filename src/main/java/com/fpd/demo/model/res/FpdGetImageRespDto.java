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
public class FpdGetImageRespDto implements FpdBaseRespDto {
    private Integer result;             // Both
    private String  message;            // Both
    private String  deviceId;           // InnoCare Only
    private Integer imgType;            // InnoCare Only
    private String  imgKey;             // InnoCare Only
    private Integer width;              // Both
    private Integer height;             // Both
    private String  absoluteImgPath;    // Both
    private String  relativeImgPath;    // Both
    private String  filename;           // Both
}