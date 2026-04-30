package com.fpd.demo.service;

import com.fpd.demo.constant.FpdWorkStatus;
import com.fpd.demo.model.FpdImageCompleteCallbackDto;
import com.fpd.demo.model.FpdImagePrepareCallbackDto;
import com.fpd.demo.model.FpdReadyCallbackDto;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
public class FpdCallbackService {

    @Getter private final AtomicReference<FpdReadyCallbackDto>          lastReady          = new AtomicReference<>();
    @Getter private final AtomicReference<FpdImagePrepareCallbackDto>   lastImagePrepare   = new AtomicReference<>();
    @Getter private final AtomicReference<FpdImageCompleteCallbackDto>  lastImageComplete  = new AtomicReference<>();

    // true: Ready 콜백 수신 후 X-Ray 촬영 가능 / false: 그 외 모든 상태
    private final AtomicBoolean xrayReady   = new AtomicBoolean(false);

    // true: ImageComplete 콜백 수신 후 이미지 다운로드 가능 / false: 그 외 모든 상태
    private final AtomicBoolean imageReady  = new AtomicBoolean(false);

    // WorkStatus
    private final AtomicReference<FpdWorkStatus> fpdWorkStatus = new AtomicReference(FpdWorkStatus.NORMAL);

    public boolean isXrayReady()  { return xrayReady.get();  }
    public boolean isImageReady() { return imageReady.get(); }
    public FpdWorkStatus getWorkStatus() { return fpdWorkStatus.get(); }

    public void resetXrayReady() {
        xrayReady.set(false);
        log.info("xrayReady=false (ready/cancel/terminate 호출)");
    }

    public void resetImageReady() {
      imageReady.set(false);
      log.info("imageReady=false (ready/cancel/terminate 호출)");
    }

    public void setFpdWorkStatus( FpdWorkStatus status ) {
        fpdWorkStatus.set( status );
    }

    public FpdWorkStatus getFpdWorkStatus() {
        return fpdWorkStatus.get();
    }

    public void onReady(FpdReadyCallbackDto dto) {
        xrayReady.set(true);
        imageReady.set(false);
        fpdWorkStatus.set(FpdWorkStatus.SHOOT_READY);
        lastReady.set(dto);
        log.info("[CALLBACK] /fpd/ready — xrayReady=true, imageReady=false, {}", dto);
    }

    public void onImagePrepare(FpdImagePrepareCallbackDto dto) {
        xrayReady.set(false);
        imageReady.set(false);
        fpdWorkStatus.set(FpdWorkStatus.SHOOT_TRIGGER);
        lastImagePrepare.set(dto);
        log.info("[CALLBACK] /fpd/image/prepare — xrayReady=false, imageReady=false, {}", dto);
    }

    public void onImageComplete(FpdImageCompleteCallbackDto dto) {
        xrayReady.set(false);
        imageReady.set(true);
        fpdWorkStatus.set(FpdWorkStatus.IMAGE_READY);
        lastImageComplete.set(dto);
        log.info("[CALLBACK] /fpd/image/complete — xrayReady=false, imageReady=true, {}", dto);
    }
}