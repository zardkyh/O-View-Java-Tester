package com.fpd.demo.resource;

import com.fpd.demo.model.FpdImageCompleteCallbackDto;
import com.fpd.demo.model.FpdImagePrepareCallbackDto;
import com.fpd.demo.model.FpdReadyCallbackDto;
import com.fpd.demo.model.base.CommonResult;
import com.fpd.demo.model.base.SingleResult;
import com.fpd.demo.service.FpdCallbackService;
import com.fpd.demo.service.base.ResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/callback/fpd")
@RequiredArgsConstructor
public class FpdCallbackResource {

    private final FpdCallbackService callbackService;
    private final ResponseService responseService;

    /** AED 촬영 대기 완료 콜백 */
    @PostMapping("/ready")
    public CommonResult onReady(@RequestBody FpdReadyCallbackDto dto) {
        callbackService.onReady(dto);
        return responseService.getSuccessResult();
    }

    /** X-Ray 촬영 감지 콜백 */
    @PostMapping("/image/prepare")
    public CommonResult onImagePrepare(@RequestBody FpdImagePrepareCallbackDto dto) {
        callbackService.onImagePrepare(dto);
        return responseService.getSuccessResult();
    }

    /**
     * 이미지 수신 완료 콜백
     * ※ 이 이벤트를 수신한 후 GET /api/fpd/get-image 를 호출하면 안전하게 이미지를 획득할 수 있습니다.
     */
    @PostMapping("/image/complete")
    public CommonResult onImageComplete(@RequestBody FpdImageCompleteCallbackDto dto) {
        callbackService.onImageComplete(dto);
        return responseService.getSuccessResult();
    }

    // ── 마지막 수신 콜백 조회 ────────────────────────────────────────────────

    @GetMapping("/ready/last")
    public SingleResult<FpdReadyCallbackDto> getLastReady() {
        return responseService.getSingleResult(callbackService.getLastReady().get());
    }

    @GetMapping("/image/prepare/last")
    public SingleResult<FpdImagePrepareCallbackDto> getLastImagePrepare() {
        return responseService.getSingleResult(callbackService.getLastImagePrepare().get());
    }

    @GetMapping("/image/complete/last")
    public SingleResult<FpdImageCompleteCallbackDto> getLastImageComplete() {
        return responseService.getSingleResult(callbackService.getLastImageComplete().get());
    }
}