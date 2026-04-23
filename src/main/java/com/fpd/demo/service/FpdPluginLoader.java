package com.fpd.demo.service;

import com.fpd.demo.config.FpdPluginProperties;
import com.fpd.demo.constant.FpdPluginType;
import com.sun.jna.Native;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FpdPluginLoader {

    private final FpdPluginProperties properties;
    private final Map<FpdPluginType, FpdPlugin> plugins     = new EnumMap<>(FpdPluginType.class);
    private final Map<FpdPluginType, Boolean>   initialized = new EnumMap<>(FpdPluginType.class);

    @PostConstruct
    public void load() {
        String dllDir = Paths.get(properties.getDir()).toAbsolutePath().toString();
        System.setProperty("jna.library.path", dllDir);
        log.info("FPD DLL 탐색 경로: {}", dllDir);

        loadPlugin(FpdPluginType.INNOCARE, properties.getInnocareName());
        loadPlugin(FpdPluginType.LGDXD, properties.getLgdxdName());
    }

    private void loadPlugin(FpdPluginType type, String dllName) {
        try {
            plugins.put(type, Native.load(dllName, FpdPlugin.class));
            log.info("[{}] DLL 로드 성공: {}", type, dllName);
        } catch (UnsatisfiedLinkError e) {
            log.warn("[{}] DLL 로드 실패: {} — {}", type, dllName, e.getMessage());
        }
    }

    public FpdPlugin get(FpdPluginType type) {
        FpdPlugin plugin = plugins.get(type);
        if (plugin == null) {
            throw new IllegalStateException(type + " DLL이 로드되지 않았습니다.");
        }
        return plugin;
    }

    public boolean isLoaded(FpdPluginType type) {
        return plugins.containsKey(type);
    }

    public boolean isInitialized(FpdPluginType type) {
        return Boolean.TRUE.equals(initialized.get(type));
    }

    public void markInitialized(FpdPluginType type) {
        initialized.put(type, true);
        log.info("[{}] DLL initialized 상태 등록", type);
    }

    public void markTerminated(FpdPluginType type) {
        initialized.put(type, false);
        log.info("[{}] DLL initialized 상태 해제", type);
    }
}
