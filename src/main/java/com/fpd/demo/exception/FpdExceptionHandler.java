package com.fpd.demo.exception;

import com.fpd.demo.constant.ApiError;
import com.fpd.demo.model.base.CommonResult;
import com.fpd.demo.service.base.ResponseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class FpdExceptionHandler {

    private final ResponseService responseService;

    /** DLL 미로드 상태에서 호출 시 */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public CommonResult handleDllNotLoaded(IllegalStateException e) {
        log.warn("DLL 미로드 오류: {}", e.getMessage());
        return responseService.getFailResult(ApiError.ERROR.getCode(), e.getMessage());
    }

    /** 요청 DTO 직렬화 오류 */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public CommonResult handleBadRequest(IllegalArgumentException e) {
        log.warn("잘못된 요청: {}", e.getMessage());
        return responseService.getFailResult(ApiError.INVALID_PARAMETER.getCode(), e.getMessage());
    }
}