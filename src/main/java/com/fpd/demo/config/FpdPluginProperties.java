package com.fpd.demo.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "fpd.dll")
public class FpdPluginProperties {
    private String dir = "./dll";
    private String innocareName = "InnoCarePlugin";
    private String lgdxdName = "LgDxdPlugin";
}
