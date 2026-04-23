# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.


## 프로젝트 개요

Windows 네이티브 DLL(InnoCare, LG DXD 플러그인)과 연동하기 위한 Spring Boot 기반 테스터 웹 애플리케이션입니다.
- InnoCare, LGDXD Flat Panner Detector(이하 FPD) SDK Wrapper DLL 연동.
- Wrapper DLL의 모든 Export 함수는 `char* __cdecl FunctionName(const char* pszParams);`로 동일하게 구현되어 있습니다.
- Wrapper DLL의 모든 Export 함수 및 Request Param & Response 정보는 `dll/API정의서.html`을 참고하세요.
- InnoCare와 LGDXD 두 개의 장비를 동시에 지원 가능해야 하므로 resource(Controlller)에서는 각 Export 함수에 대응하는 URI와 별도로 장비를 스위칭할 수 있는 URI를 추가로 반드시 제공해야 합니다.
- 장비를 제어하기 위해 제공되는 resource는 반드시 모든 Request & Response의 파라미터는 모두 JSON으로 주고 받아야 하고, 하나의 resource에서 관리되어야 합니다.
- resource는 파라미터를 매핑하기 위한 DTO는 InnoCare, LGDXD 의 Export 각각의 함수의 파라미터를 Merge하여 만들어 공통된 하나의 DTO로 사용할 수 있도록 합니다.
``` java
# 예시: Exprot Function Connect의 DTO 예시
public class FpdConnectReqDto {
    private String      deviceId;      // InnoCare Only
    private String      addr;          // LG Dxd Only
    private Integer     timeoutMs;     // LG Dxd Only
}

public class FpdConnectRespDto {
    private Integer     result;        // Both
    private String      message;       // Both
    private String      deviceId;      // InnoCare Only
}
```
- FPD관련 API의(resource) 모든 Response는 아래의 예시와 같이 SingleResult 클래스를 이용해야 합니다.
``` java
@PostMapping("/initialize")
public SingleResult<FpdConnectRespDto> apiFpdInitialize( @RequestBody FpdConnectReqDto req ) {
    FpdConnectRespDto dto;
    .
    ..
    ...
    return responseService.getSingleResult(dto);
}
```
- DLL로 부터의 콜백(웹훅) 메시지를 받을 API는 FPD 제어 resource와 별도의 resource 클래스에서 작성해야 합니다.
- DLL의 Initialize Export 함수를 호출 시 restApiUrl은 localhost에 현재 지정된 서비스 포트를 조합하여 전달합니다.


- 이 프로젝트는 Gradle을 통해 Java ARchive(JAR)로 빌드합니다.  
- **Java 21**, **Spring Boot 4.0.5**, **Gradle 9.4.1**
- 패키지 루트: `com.fpd.demo`
- 서비스 포트: `8888` 


## 아키텍처

### DLL 파일 (`dll/` 디렉토리)

Java 애플리케이션이 연동해야 하는 Windows 64비트 네이티브 라이브러리들:

| 파일 | 설명 |
|------|------|
| `InnoCareAPI64.dll` | InnoCare 64비트 API |
| `InnoCarePlugin.dll` | InnoCare 플러그인 구현체 |
| `LGDXD_API.dll` | LG DXD API |
| `LgDxdPlugin.dll` | LG DXD 플러그인 구현체 |
| `LgDxdPlugin.lib` | LG DXD 링크용 임포트 라이브러리 |
| `00_PluginTester.exe` | 플러그인 테스트용 실행 파일 |
| `API정의서.html` | API 명세서 (한국어) |

### 주요 디렉토리 구조 및 파일 설명
```
dll/                    # FPD(Flat Pannel Detector SDK Wrapper DLLs(Widnows Navive DLL) & API Define Document
    API정의서.html       # InnoCare & LG DXD 통합 API 정의서
    InnoCareAPI64.dll   # InnoCare SDK DLL(64Bit)
    InnoCarePlugin.dll  # InnoCare SDK DLL Wrapper DLL
    LGDXD_API.dll       # LG DXD SDK DLL(64Bit)
    LgDxdPlugin.dll     # LG DXD SDK Wrapper DLL
src/main/java/com.fpd.demo/     # Project Main Source
    config/             # Config Classes
    constant/           # constant Classes
        ApiError.java   # Api Response Error Define Classes
    resource/           # Controller Classes
    service/            # Service Classes
        base/           # Response Service Base Classes
    model/              # DTO Classes
        base/           # Result Response DTO Base Classes
    util/               # Utility Classes
    exception/          # Exception Classes
        base/           # Exception Base Classes
src/main/resources/
    application.yaml    # Application 설정 파일
```

### 현재 소스 구조

- **`DemoApplication.java`** — Spring Boot 진입점 (`@SpringBootApplication`)
- **`application.yaml`** — 앱 이름만 설정된 최소 설정 파일
- **`DemoApplicationTests.java`** — Spring 컨텍스트 로드 검증 테스트 1건

DLL 연동은 JNI(Java Native Interface) 또는 시스템 콜 방식으로 구현 예정이나, 현재 관련 코드 없음.


## 플랫폼 제약

DLL 파일은 Windows 64비트 전용이므로, 빌드 및 런타임 환경은 Windows x86-64여야 합니다.


## 기술 스택 참조
- **언어/프레임워크**: Java, Spring Boot
- **빌드**: Gradle + JAR (Java Archive)
 
## 마크다운 작성 스타일

이 저장소의 문서는 이모지 마커를 활용한 섹션 구분을 사용합니다:
- `📌` 중요 항목, `🔹` 상세 항목, `📬` 기타 사항
- 섹션 구분은 `---` 수평선 사용
- 코드 블록에는 언어 지정 (` ```java `, ` ```properties `, ` ```bash ` 등)

