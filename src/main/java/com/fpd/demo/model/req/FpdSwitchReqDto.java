package com.fpd.demo.model.req;

import com.fpd.demo.constant.FpdPluginType;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FpdSwitchReqDto {
    private FpdPluginType type;

    /**
     * { "type": "INNOCARE" }
     * { "type": "LGDXD" }
     */
}
