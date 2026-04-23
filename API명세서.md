# FPD DLL Tester — API 명세서

> 베이스 URL: `http://localhost:8888`  
> 모든 요청/응답 Content-Type: `application/json`

---

## 📌 공통 응답 구조

모든 API는 아래 봉투(Envelope) 구조로 응답합니다.

```json
{
  "success": true,
  "code": 0,
  "msg": "성공",
  "errors": [],
  "data": { }
}
```

| 필드 | 타입 | 설명                       |
|------|------|--------------------------|
| `success` | boolean | 요청 성공 여부                 |
| `code` | int | `0` 정상 / 그 외 비정상         |
| `msg` | string | 응답 메시지                   |
| `errors` | array | 유효성 오류 목록                |
| `data` | object | 응답 데이터 (SingleResult 한정) |

---

## 📌 장비 관리

### GET `/api/fpd/device`
현재 활성화된 장비를 조회합니다.

**Response `data`**

| 필드 | 타입 | 설명 |
|------|------|------|
| `type` | string | `INNOCARE` \| `LGDXD` |

```json
{ "success": true, "code": 0, "msg": "성공", "errors": [], "data": { "type": "INNOCARE" } }
```

---

### POST `/api/fpd/switch`
활성 장비를 전환합니다. 현재 장비가 초기화된 상태라면 Terminate를 먼저 호출한 후 전환합니다.

**Request Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `type` | string | ✅ | `INNOCARE` \| `LGDXD` |

```json
{ "type": "LGDXD" }
```

**Response** — `data` 없음 (CommonResult)

```json
{ "success": true, "code": 0, "msg": "LGDXD 장비로 전환되었습니다.", "errors": [] }
```

---

## 📌 촬영 상태 조회

### GET `/api/fpd/ready/shot`
X-Ray 촬영 가능 여부를 반환합니다. Ready 콜백 수신 시 `true`, 그 외 모든 경우 `false`.

**Response `data`**

| 필드 | 타입 | 설명 |
|------|------|------|
| `xrayReady` | boolean | 촬영 가능 여부 |

```json
{ "success": true, "code": 0, "msg": "성공", "errors": [], "data": { "xrayReady": true } }
```

---

### GET `/api/fpd/ready/image`
이미지 다운로드 가능 여부를 반환합니다. ImageComplete 콜백 수신 시 `true`, 그 외 모든 경우 `false`.

📌 이 API를 호출하면 내부적으로 `xrayReady`, `imageReady` 플래그가 모두 초기화됩니다.

**Response `data`**

| 필드 | 타입 | 설명 |
|------|------|------|
| `imageReady` | boolean | 이미지 다운로드 가능 여부 |

```json
{ "success": true, "code": 0, "msg": "성공", "errors": [], "data": { "imageReady": false } }
```

---

## 📌 DLL Export 함수 API

### POST `/api/fpd/initialize`
DLL 모듈을 초기화합니다. 성공 시 DLL의 초기화 상태(initialized)가 등록됩니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `discover` | integer | InnoCare | 장비 자동 탐색 여부 (`1`: 탐색) |
| `mask` | string | InnoCare | 브로드캐스트 마스크 (예: `192.168.0.255`) |
| `replyTime` | integer | InnoCare | 탐색 응답 대기 시간 (ms) |
| `restApiUrl` | string | Both | DLL 콜백을 수신할 서버 URL |

```json
// InnoCare
{ "discover": 1, "mask": "192.168.0.255", "replyTime": 3000, "restApiUrl": "http://localhost:8888" }

// LGDXD
{ "restApiUrl": "http://localhost:8888" }
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `devices` | array | InnoCare | 탐색된 장비 목록 |
| `devices[].deviceId` | integer | InnoCare | 장비 ID |
| `devices[].serial` | string | InnoCare | 장비 시리얼 번호 |

---

### POST `/api/fpd/connect`
장치에 접속합니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `deviceId` | string | InnoCare | 장비 시리얼 번호 |
| `addr` | string | LGDXD | 장비 IP 주소 |
| `timeoutMs` | integer | LGDXD | 접속 타임아웃 (ms) |

```json
// InnoCare
{ "deviceId": "SN12345678" }

// LGDXD
{ "addr": "192.168.0.100", "timeoutMs": 5000 }
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `deviceId` | string | InnoCare | 접속된 장비 ID |

---

### POST `/api/fpd/ready`
X-Ray 촬영 대기를 요청합니다.

📌 이 API 호출 시 이전에 촬영했던 이미지가 장치에서 삭제됩니다. Ready 상태였다면 DLL 내부에서 취소 후 재요청합니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `deviceId` | string | InnoCare | 장비 시리얼 번호 |
| `xrayWinMs` | integer | InnoCare | X-Ray 촬영 허용 시간 (ms) |
| `offsetWinMs` | integer | InnoCare | 오프셋 촬영 허용 시간 (ms) |
| `sleepTimeMs` | integer | InnoCare | 슬립 시간 (ms) |
| `timeoutMs` | integer | LGDXD | 대기 타임아웃 (ms) |

```json
// InnoCare
{ "deviceId": "SN12345678", "xrayWinMs": 10000, "offsetWinMs": 500, "sleepTimeMs": 100 }

// LGDXD
{ "timeoutMs": 10000 }
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `deviceId` | string | InnoCare | 장비 ID |

---

### POST `/api/fpd/cancel`
X-Ray 촬영 대기를 취소합니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `deviceId` | string | InnoCare | 장비 시리얼 번호 (LGDXD: 빈 객체) |

```json
// InnoCare
{ "deviceId": "SN12345678" }

// LGDXD
{}
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `deviceId` | string | InnoCare | 장비 ID |

---

### GET `/api/fpd/image`
촬영된 이미지를 장치로부터 다운로드하여 로컬에 저장합니다.

📌 `GET /api/fpd/ready/image`가 `true`를 반환한 후 호출해야 안전합니다.  
📌 이미지를 다운로드해도 장치 버퍼는 초기화되지 않습니다 (imageReady 플래그 유지).

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `deviceId` | string | InnoCare | 장비 시리얼 번호 |
| `InxImgType` | integer | InnoCare | 이미지 타입 (`1`: Raw16) |
| `subPath` | string | Both | 저장 하위 경로 |
| `timeoutMs` | integer | Both | 다운로드 타임아웃 (ms) |

```json
// InnoCare
{ "deviceId": "SN12345678", "InxImgType": 1, "subPath": "images/", "timeoutMs": 30000 }

// LGDXD
{ "subPath": "images/", "timeoutMs": 30000 }
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `deviceId` | string | InnoCare | 장비 ID |
| `imgType` | integer | InnoCare | 이미지 타입 |
| `imgKey` | string | InnoCare | 이미지 키 |
| `width` | integer | Both | 이미지 너비 (px) |
| `height` | integer | Both | 이미지 높이 (px) |
| `absoluteImgPath` | string | Both | 절대 경로 |
| `relativeImgPath` | string | Both | 상대 경로 |
| `filename` | string | Both | 파일명 |

---

### GET `/api/fpd/status`
장치의 현재 상태를 조회합니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `deviceId` | string | InnoCare | 장비 시리얼 번호 (LGDXD: 빈 객체) |

```json
// InnoCare
{ "deviceId": "SN12345678" }

// LGDXD
{}
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `deviceId` | string | InnoCare | 장비 ID |
| `mode` | integer | InnoCare | 동작 모드 |
| `state` | integer | InnoCare | 장비 상태 |
| `fpdInfo` | integer | InnoCare | FPD 정보 |
| `errorCode` | integer | InnoCare | 오류 코드 |
| `selected` | integer | InnoCare | 선택 상태 |
| `hostId` | string | InnoCare | 호스트 ID |
| `status` | object | LGDXD | 모니터링 상태 (하단 참조) |

🔹 **`status` (LGDXD Only — LGDXD_MONITORING)**

| 필드 | 타입 | 설명 |
|------|------|------|
| `darkShotCount` | integer | 다크 샷 횟수 |
| `brightShotCount` | integer | 브라이트 샷 횟수 |
| `tiltStatus` | integer | 기울기 상태 |
| `detectorAngle` | integer | 검출기 각도 |
| `gSensorStatus` | integer | G-센서 상태 |
| `controlBoxConnection` | integer | 컨트롤 박스 연결 상태 |
| `ethernetStatus` | integer | 이더넷 상태 |
| `wifiStatus` | integer | Wi-Fi 상태 |
| `wifiSignalLevel` | integer | Wi-Fi 신호 강도 |
| `batteryPower` | integer | 배터리 잔량 |
| `fpgaStatus` | integer | FPGA 상태 |
| `prepareTriggerStatus` | integer | 준비 트리거 상태 |
| `exposureTriggerStatus` | integer | 노출 트리거 상태 |
| `autoTriggerStatus` | integer | 자동 트리거 상태 |
| `dwHV_Position` | integer | HV 위치 |
| `dwNoImpacts` | integer | 충격 횟수 |
| `dwTemperature` | integer | 온도 |
| `dwACPwrConnStatus` | integer | AC 전원 연결 상태 |

---

### POST `/api/fpd/terminate`
장치 사용을 종료합니다. 성공 여부와 관계없이 initialized 상태 및 플래그가 초기화됩니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `deviceId` | string | InnoCare | 장비 시리얼 번호 (LGDXD: 빈 객체) |

```json
// InnoCare
{ "deviceId": "SN12345678" }

// LGDXD
{}
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `deviceId` | string | InnoCare | 장비 ID |

---

### GET `/api/fpd/help`
DLL Export 함수의 도움말을 조회합니다.

**Request Body**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `funcName` | string | Both | 조회할 함수명 (빈 문자열: 전체 목록) |

```json
{ "funcName": "Connect" }
{ "funcName": "" }
```

**Response `data`**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | `0` 성공 |
| `message` | string | Both | 결과 메시지 |
| `helpText` | string | Both | 도움말 텍스트 |

---

## 📌 콜백 수신 API (DLL → Server)

DLL이 `restApiUrl`로 이벤트를 POST합니다. 직접 호출하지 않으며, DLL에 의해 자동으로 호출됩니다.

### POST `/callback/fpd/ready`
촬영 대기 완료 이벤트. 수신 시 `xrayReady = true`, `imageReady = false` 로 설정됩니다.

**Request Body (DLL → Server)**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `result` | integer | Both | 결과 코드 |
| `dIdx` | integer | InnoCare | 장비 인덱스 |
| `serial` | string | InnoCare | 시리얼 번호 |
| `type` | integer | InnoCare | 촬영 타입 |
| `ofstType` | integer | InnoCare | 오프셋 타입 |
| `xrayWinMs` | integer | InnoCare | X-Ray 허용 시간 |
| `offsetWinMs` | integer | InnoCare | 오프셋 허용 시간 |
| `num` | integer | InnoCare | 번호 |
| `imageKey` | string | InnoCare | 이미지 키 |
| `userKey` | string | InnoCare | 사용자 키 |

---

### POST `/callback/fpd/image/prepare`
X-Ray 촬영 감지 이벤트. 수신 시 `xrayReady = false`, `imageReady = false` 로 설정됩니다.

**Request Body (DLL → Server)**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `dIdx` | integer | InnoCare | 장비 인덱스 (LGDXD: 빈 객체) |
| `serial` | string | InnoCare | 시리얼 번호 |
| `imageKey` | string | InnoCare | 이미지 키 |
| `userKey` | string | InnoCare | 사용자 키 |

---

### POST `/callback/fpd/image/complete`
이미지 수신 완료 이벤트. 수신 시 `xrayReady = false`, `imageReady = true` 로 설정됩니다.

📌 이 이벤트 수신 후 `GET /api/fpd/image`를 호출하면 안전하게 이미지를 획득할 수 있습니다.

**Request Body (DLL → Server)**

| 필드 | 타입 | 대상 | 설명 |
|------|------|------|------|
| `dIdx` | integer | InnoCare | 장비 인덱스 (LGDXD: 빈 객체) |
| `serial` | string | InnoCare | 시리얼 번호 |

---

## 📬 마지막 수신 콜백 조회

| 엔드포인트 | 설명 |
|-----------|------|
| `GET /callback/fpd/ready/last` | 마지막으로 수신한 Ready 콜백 데이터 |
| `GET /callback/fpd/image/prepare/last` | 마지막으로 수신한 ImagePrepare 콜백 데이터 |
| `GET /callback/fpd/image/complete/last` | 마지막으로 수신한 ImageComplete 콜백 데이터 |

---

## 📌 정상 촬영 플로우

```
1. POST /api/fpd/initialize     → initialized = true
2. POST /api/fpd/connect
3. POST /api/fpd/ready          → 촬영 대기
4. (DLL Callback) POST /callback/fpd/ready        → xrayReady = true
5. (X-Ray 촬영 실행)
6. (DLL Callback) POST /callback/fpd/image/prepare → xrayReady = false
7. (DLL Callback) POST /callback/fpd/image/complete → imageReady = true
8. GET /api/fpd/ready/image     → imageReady 확인 (true이면 진행)
9. GET /api/fpd/image           → 이미지 다운로드
10. POST /api/fpd/terminate     → initialized = false
```
