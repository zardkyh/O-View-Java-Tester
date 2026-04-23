package com.fpd.demo.model.res;

import com.fpd.demo.constant.FpdPluginType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FpdActiveDeviceRespDto {
    private FpdPluginType type;
}