package com.fpd.demo.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum FpdWorkStatus {

    // 일반
    NORMAL( 0, "normal" ),
    // 촬영 중(촬영 대기 - 촬영 확인 - 이미지 준비)
    SHOOT_READY( 10, "shootReady" ),
    // 촬영 중(촬영 대기 - 촬영 확인 - 이미지 준비)
    SHOOT_TRIGGER( 20, "shootTrigger" ),
    // 이미지 준비 완료(이미지 다운로드 가능)
    IMAGE_READY( 30, "imageReady" );

    private int status;
    private String statusText;
}
