package com.fpd.demo.service;

import com.fpd.demo.constant.FpdWorkStatus;
import com.fpd.demo.model.req.*;
import com.fpd.demo.model.res.*;
import tools.jackson.databind.ObjectMapper;
import com.fpd.demo.constant.FpdPluginType;
import com.fpd.demo.model.base.CommonResult;
import com.fpd.demo.model.base.FpdBaseRespDto;
import com.fpd.demo.model.base.SingleResult;
import com.fpd.demo.service.base.ResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;

@Slf4j
@Service
@RequiredArgsConstructor
public class FpdService {

    private final FpdPluginLoader pluginLoader;
    private final FpdCallbackService callbackService;
    private final ResponseService responseService;
    private final ObjectMapper objectMapper;

    private final AtomicReference<FpdPluginType> activeType = new AtomicReference<>(FpdPluginType.INNOCARE);

    // ── 장비 스위칭 ──────────────────────────────────────────────────────────

    public CommonResult switchDevice(FpdPluginType type) {
        FpdPluginType current = activeType.get();
        if (pluginLoader.isInitialized(current)) {
            try {
                FpdPlugin plugin = pluginLoader.get(current);
                plugin.Terminate(toJson(new FpdTerminateReqDto()));
                pluginLoader.markTerminated(current);
                log.info("장비 전환 전 Terminate 완료: {}", current);
            } catch (Exception e) {
                log.warn("장비 전환 전 Terminate 실패 (계속 진행): {} — {}", current, e.getMessage());
            }
        }

        // DLL을 변경하면 장치의 모든 내용이 초기화 되므로 상태를 관리하는 플래그를 모두 초기화한다.
        callbackService.resetXrayReady();
        callbackService.resetImageReady();

        activeType.set(type);
        log.info("활성 장비 전환: {} → {}", current, type);
        boolean loaded = pluginLoader.isLoaded(type);
        String msg = type.name() + " 장비로 전환되었습니다." + (loaded ? "" : " (DLL 미로드 상태)");

        return loaded
            ? responseService.getSuccessResult(msg)
            : responseService.getFailResult(-1, msg);
    }

    public FpdPluginType getActiveType() {
        return activeType.get();
    }

    public boolean isXrayReady() {
        return callbackService.isXrayReady();
    }

    public SingleResult<FpdActiveDeviceRespDto> getActiveDevice() {
        return responseService.getSingleResult(new FpdActiveDeviceRespDto(activeType.get()));
    }

    public SingleResult<FpdXrayReadyRespDto> getXrayReadyStatus() {
        return responseService.getSingleResult(new FpdXrayReadyRespDto(callbackService.isXrayReady()));
    }

    public SingleResult<FpdImageReadyRespDto> getImageReadyStatus() {
        return responseService.getSingleResult(new FpdImageReadyRespDto(callbackService.isImageReady()));
    }

    public SingleResult<FpdWorkStatus> getFpdWorkStatus() {
        return responseService.getSingleResult(callbackService.getFpdWorkStatus());
    }

    // ── DLL Export 함수 호출 ─────────────────────────────────────────────────

    public SingleResult<FpdInitializeRespDto> initialize(FpdInitializeReqDto req) {
        callbackService.setFpdWorkStatus(FpdWorkStatus.NORMAL);
        callbackService.resetXrayReady();
        callbackService.resetImageReady();
        FpdPluginType current = activeType.get();
        SingleResult<FpdInitializeRespDto> result = call(plugin -> plugin.Initialize(toJson(req)), FpdInitializeRespDto.class);
        if (result.isSuccess()) {
            pluginLoader.markInitialized(current);
        }
        return result;
    }

    public SingleResult<FpdConnectRespDto> connect(FpdConnectReqDto req) {
        callbackService.setFpdWorkStatus(FpdWorkStatus.NORMAL);
        callbackService.resetXrayReady();
        callbackService.resetImageReady();
        return call(plugin -> plugin.Connect(toJson(req)), FpdConnectRespDto.class);
    }

    public SingleResult<FpdReadyRespDto> ready(FpdReadyReqDto req) {
        // 촬영 대기를하면 장치에서 상태 및 이미지 버퍼를 초기화 하므로 모든 플래그를 초기화 한다.
        callbackService.setFpdWorkStatus(FpdWorkStatus.SHOOT_READY);
        callbackService.resetXrayReady();
        callbackService.resetImageReady();
        return call(plugin -> plugin.Ready(toJson(req)), FpdReadyRespDto.class);
    }

    public SingleResult<FpdCancelRespDto> cancel(FpdCancelReqDto req) {
        // 취소하면 장치에서 촬영대기 및 이미지 버퍼를 초기화 하므로 모든 플래그를 초기화 한다.
        callbackService.setFpdWorkStatus(FpdWorkStatus.NORMAL);
        callbackService.resetXrayReady();
        callbackService.resetImageReady();
        SingleResult<FpdCancelRespDto> result = call(plugin -> plugin.Cancel(toJson(req)), FpdCancelRespDto.class);
        return result;
    }

    public SingleResult<FpdGetImageRespDto> getImage(FpdGetImageReqDto req) {
        // 이미지는 다운로드 받았다고 해서 장치에서 초기화 되지 않으므로 플래그를 초기화하지 않고 유지한다.
        return call(plugin -> plugin.GetImage(toJson(req)), FpdGetImageRespDto.class);
    }

    public SingleResult<FpdGetStatusRespDto> getStatus(FpdGetStatusReqDto req) {
        return call(plugin -> plugin.GetStatus(toJson(req)), FpdGetStatusRespDto.class);
    }

    public SingleResult<FpdTerminateRespDto> terminate(FpdTerminateReqDto req) {
        callbackService.setFpdWorkStatus(FpdWorkStatus.NORMAL);
        callbackService.resetXrayReady();
        callbackService.resetImageReady();
        FpdPluginType current = activeType.get();
        SingleResult<FpdTerminateRespDto> result = call(plugin -> plugin.Terminate(toJson(req)), FpdTerminateRespDto.class);
        // terminate가 호출되면 장치의 상태 및 이미지 버퍼가 초기화 되므로 상태를 관리하는 플래그도 모두 초기화 한다.
        pluginLoader.markTerminated(current);
        return result;
    }

    public SingleResult<FpdHelpRespDto> help(FpdHelpReqDto req) {
        return call(plugin -> plugin.Help(toJson(req)), FpdHelpRespDto.class);
    }

    // ── 내부 헬퍼 ────────────────────────────────────────────────────────────

    private <T extends FpdBaseRespDto> SingleResult<T> call(Function<FpdPlugin, String> fn, Class<T> respType) {
        FpdPlugin plugin = pluginLoader.get(activeType.get());
        T dto = parseResponse(fn.apply(plugin), respType);
        Integer result = dto.getResult();
        return (result != null && result == 0)
            ? responseService.getSingleResult(dto)
            : responseService.getFailSingleResult(dto, result != null ? result : -1, dto.getMessage());
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new IllegalArgumentException("요청 직렬화 오류: " + e.getMessage(), e);
        }
    }

    private <T> T parseResponse(String json, Class<T> type) {
        if (json == null) {
            throw new IllegalStateException("DLL 응답 없음");
        }
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            log.warn("DLL 응답 파싱 오류: raw={}", json, e);
            throw new IllegalStateException("응답 파싱 오류: " + e.getMessage());
        }
    }
}