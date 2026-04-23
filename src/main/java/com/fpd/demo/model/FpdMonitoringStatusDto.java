package com.fpd.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

// LGDXD GetStatus 응답의 status 객체 (LGDXD_MONITORING 구조체)
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class FpdMonitoringStatusDto {
    private Integer darkShotCount;
    private Integer brightShotCount;
    private Integer tiltStatus;
    private Integer detectorAngle;
    private Integer gSensorStatus;
    private Integer controlBoxConnection;
    private Integer ethernetStatus;
    private Integer wifiStatus;
    private Integer wifiSignalLevel;
    private Integer batteryPower;
    private Integer fpgaStatus;
    private Integer prepareTriggerStatus;
    private Integer exposureTriggerStatus;
    private Integer autoTriggerStatus;
    private Integer dwHV_Position;
    private Integer dwNoImpacts;
    private Integer dwTemperature;
    private Integer dwACPwrConnStatus;
}