package com.fpd.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdDeviceInfoDto {
    private Integer deviceId;   // 장치 내부 인덱스
    private String  serial;     // 장치 시리얼 번호
}