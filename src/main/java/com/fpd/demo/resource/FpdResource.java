package com.fpd.demo.resource;

import com.fpd.demo.constant.FpdWorkStatus;
import com.fpd.demo.model.base.CommonResult;
import com.fpd.demo.model.base.SingleResult;
import com.fpd.demo.model.req.*;
import com.fpd.demo.model.res.*;
import com.fpd.demo.service.FpdService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fpd")
@RequiredArgsConstructor
public class FpdResource {

    private final FpdService fpdService;

    /** 현재 활성 장비 조회 */
    @GetMapping("/device")
    public SingleResult<FpdActiveDeviceRespDto> getActiveDevice() {
        return fpdService.getActiveDevice();
    }

    /** X-Ray 촬영 가능 여부 조회 (Ready 콜백 수신 시 true, 그 외 false) */
    @GetMapping("/status/shoot/ready")
    public SingleResult<FpdXrayReadyRespDto> getXrayReady() {
        return fpdService.getXrayReadyStatus();
    }

    /** 이미지 다운로드 가능 여부 조회 (ImageComplete 콜백 수신 시 true, 그 외 false) */
    @GetMapping("/status/image/ready")
    public SingleResult<FpdImageReadyRespDto> getImageReady() {
        return fpdService.getImageReadyStatus();
    }

    /** 장치 작업 상태 (일반/촬영중/이미지 준비) */
    @GetMapping("/status/query")
    public SingleResult<FpdWorkStatus> getWorkStatus() {
        return fpdService.getFpdWorkStatus();
    }

    /** 활성 장비 전환 (INNOCARE ↔ LGDXD) */
    @PostMapping("/switch")
    public CommonResult switchDevice(@RequestBody FpdSwitchReqDto req) {
        return fpdService.switchDevice(req.getType());
    }

    /**
     * Desciption: 모듈 초기화.
     * @param req FpdInitializeReqDto
     * @return FpdInitializeRespDto
     */
    @PostMapping("/initialize")
    public SingleResult<FpdInitializeRespDto> initialize(@RequestBody FpdInitializeReqDto req) {
        return fpdService.initialize(req);
    }

    /**
     * Desciption: 장치 접속 요청.
     * @param req FpdConnectReqDto
     * @return FpdConnectRespDto
     */
    @PostMapping("/connect")
    public SingleResult<FpdConnectRespDto> connect(@RequestBody FpdConnectReqDto req) {
        return fpdService.connect(req);
    }

    /**
     * Desciption: X-Ray 촬영을 위한 장비 대기 요청. Ready 상태였다면 DLL 내부에서 취소 후 다시 Ready.
     *              이 전에 촬영했던 이미지는 이 때 장치에서 제거되므로 주의.
     * @param req FpdReadyReqDto
     * @return FpdReadyRespDto
     */
    @PostMapping("/ready")
    public SingleResult<FpdReadyRespDto> ready(@RequestBody FpdReadyReqDto req) {
        return fpdService.ready(req);
    }

    /**
     * Desciption: X-Ray 촬영 대기 취소. 앞서 요청한 Ready가 취소 됨.
     * @param req FpdCancelReqDto
     * @return FpdCancelRespDto
     */
    @PostMapping("/cancel")
    public SingleResult<FpdCancelRespDto> cancel(@RequestBody FpdCancelReqDto req) {
        return fpdService.cancel(req);
    }

    /**
     * Desciption: 촬영한 이미지를 장치로 부터 다운로드 받아 로컬에 저장.
     * @param req FpdGetImageReqDto
     * @return FpdGetImageRespDto
     */
    @GetMapping("/image")
    public SingleResult<FpdGetImageRespDto> getImage(@RequestBody FpdGetImageReqDto req) {
        return fpdService.getImage(req);
    }

    /**
     * Desciption: 장치의 현재 상태를 요청.
     * @param req FpdGetStatusReqDto
     * @return FpdGetStatusRespDto
     */
    @GetMapping("/status")
    public SingleResult<FpdGetStatusRespDto> getStatus(@RequestBody FpdGetStatusReqDto req) {
        return fpdService.getStatus(req);
    }

    /**
     * Desciption: 장치 사용을 종료한다.
     * @param req FpdTerminateReqDto
     * @return FpdTerminateRespDto
     */
    @PostMapping("/terminate")
    public SingleResult<FpdTerminateRespDto> terminate(@RequestBody FpdTerminateReqDto req) {
        return fpdService.terminate(req);
    }

    /**
     *
     * @param req FpdHelpReqDto
     * @return FpdHelpRespDto
     */
    @GetMapping("/help")
    public SingleResult<FpdHelpRespDto> help(@RequestBody FpdHelpReqDto req) {
        return fpdService.help(req);
    }
}