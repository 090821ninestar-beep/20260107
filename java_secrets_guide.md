# AWS Secrets Manager Java Integration Guide (Migration from Shell)

기존의 Shell Script(`entrypoint.sh`) 방식을 제거하고, **Java Native Code (AWS SDK)**를 사용하여 애플리케이션 시작 시점에 Secrets Manager로부터 환경변수를 직접 주입받는 방식으로 변경했습니다.

## 🚀 변경된 구조 (Architecture Change)

| 구분 | 기존 방식 (Shell Script) | **변경 후 (Java SDK)** |
| :--- | :--- | :--- |
| **도구** | `aws-cli`, `jq`, `entrypoint.sh` | `AWS SDK for Java v2` |
| **실행 시점** | 컨테이너 시작 직전 (Shell) | **Spring Boot 시작 직전 (`main` 메서드)** |
| **장점** | 코드 변경 없이 적용 가능 | **Docker 이미지 경량화**, 외부 의존성 제거, 디버깅 용이 |
| **환경변수** | `export`로 OS 레벨 주입 | **Spring Environment 프로퍼티로 주입** |

---

## 🛠️ 구현 상세 (Implementation Details)

### 1. 의존성 추가 (`build.gradle`)
AWS SDK BOM(Bill of Materials)과 Secrets Manager 모듈을 추가했습니다.
```gradle
implementation platform('software.amazon.awssdk:bom:2.21.1')
implementation 'software.amazon.awssdk:secretsmanager'
```

### 2. 유틸리티 클래스 (`AwsSecretManager.java`)
`backend/src/main/java/com/megaz/backend/util/AwsSecretManager.java`

- AWS Secrets Manager에 접속하여 지정된 Secret ID의 값을 가져옵니다.
- 가져온 JSON 문자열을 파싱하여 `Map<String, Object>` 형태로 반환합니다.

### 3. 메인 애플리케이션 (`MegaZApplication.java`)
`backend/src/main/java/com/megaz/backend/MegaZApplication.java`

- `main` 메서드에서 `AwsSecretManager`를 호출합니다.
- `AWS_SECRET_NAME` 환경변수가 설정되어 있을 경우에만 동작합니다.
- `SpringApplicationBuilder`를 사용하여 가져온 시크릿을 Spring의 기본 프로퍼티로 설정한 후 애플리케이션을 시작합니다.
    - 이렇게 하면 `application.yml`의 `${SPRING_DATASOURCE_PASSWORD}` 같은 플레이스홀더가 자동으로 채워집니다.

```java
public static void main(String[] args) {
    String secretName = System.getenv("AWS_SECRET_NAME");
    String region = System.getenv().getOrDefault("AWS_REGION", "ap-northeast-2");

    // 시크릿 가져오기
    Map<String, Object> secrets = AwsSecretManager.getSecrets(secretName, region);

    // 시크릿을 포함하여 앱 시작
    new SpringApplicationBuilder(MegaZApplication.class)
            .properties(secrets)
            .run(args);
}
```

### 4. Dockerfile 최적화
불필요해진 `aws-cli`, `jq` 설치 과정과 `entrypoint.sh` 복사/실행 구문을 삭제하여 빌드 속도를 높이고 이미지를 가볍게 만들었습니다.

---

## ✅ 사용 방법 (How to Run)

### 로컬 실행 (Local)
환경변수만 설정하고 IDE에서 바로 실행하면 됩니다.
```bash
export AWS_SECRET_NAME=megaz-mr-prd-env-sm-an2
export AWS_REGION=ap-northeast-2
# AWS 자격증명 필요 (~/.aws/credentials or export AWS_ACCESS_KEY_ID...)
./gradlew bootRun
```

### Docker 실행 & 배포
기존과 동일하게 ECS/EC2에서 실행하면 됩니다. 단, `entrypoint.sh`가 없어졌으므로 Docker CMD/ENTRYPOINT 설정을 신경 쓸 필요가 없어졌습니다.

```bash
docker run -e AWS_SECRET_NAME=megaz-mr-prd-env-sm-an2 ... megaz-backend
```
