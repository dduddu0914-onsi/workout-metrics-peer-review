# Workout metrics peer-review sample / 운동량 집계 코드 리뷰 샘플

This standalone Java sample calculates weekly totals from example workout rows.
The implementation and tests use only the Java standard library; there is no
Android app, database, network access, real workout/user data, or credentials in
this sample. All test dates and workout values are synthetic. Korean exercise
and unit labels are generic examples.

이 샘플은 가상의 운동 기록을 받아 주간 운동량을 집계하는 독립 Java 코드입니다.
Java 표준 라이브러리만 사용하며 앱 UI·DB·네트워크 연결·실제 운동 또는 사용자 데이터·인증정보는 포함하지 않았습니다.
시험 날짜와 운동 수치는 모두 가상의 값입니다. 한국어 종목·단위는 일반적인 예시입니다.

## Review questions / 의견 요청

1. Are the typed units and parser strict enough to avoid misclassifying mixed-unit, malformed, or legacy records?
   - 운동 유형과 단위 파서가 혼합 단위·잘못된 값·이전 기록의 오류를 안전하게 분류하고 있는가?
2. Is the running pace computed correctly from total time / total distance, with adequate decimal precision and rounding?
   - 총 소요 시간 ÷ 총 거리 페이스의 계산, 소수 정밀도 및 반올림 방식은 적절한가?
3. Are the Monday–Sunday/week-year boundary and timezone behavior clear, including daylight-saving transitions?
   - 월~일·연말/연초 경계와 시간대, 일광절약시간 변경을 어떻게 개선할 수 있는가?
4. Are the meanings of weighted sets, external-load volume, plank duration/sets, repeated identical entries, and valid zero-weight records clear?
   - 중량 세트·외부중량 볼륨·플랭크 시간과 세트·동일 반복 기록·유효 0kg 기록을 잘 구분하는가?
5. Which missing edge cases, readability improvements, or tests would you prioritize?
   - 추가해야 할 경계 조건, 가독성 개선 또는 시험 항목은 무엇인가?

## Run the sample / 실행 방법

With a Java 8+ JDK (UTF-8 source files):

```sh
mkdir -p out
javac -encoding UTF-8 -d out WorkoutMetrics.java WorkoutMetricsTest.java
java -cp out review.workout.WorkoutMetricsTest
```

The tests use synthetic inputs; they do not establish Android runtime or
production readiness. Please share review comments and suggestions; do not
include credentials, personal data, or third-party private code.

시험은 가상 입력을 사용하며 Android 실기기 동작이나 제품 출시 가능성에 대한 보증이 아닙니다.
의견을 댓글로 남겨 주시되, 개인 데이터·인증정보·제3자의 비공개 코드를 포함하지 말아 주세요.

## Review scope / 이용 범위

This is a limited public code-review sample. No additional open-source or
reuse license is granted by this notice; applicable GitHub Terms of Service
and applicable law continue to apply, including permitted viewing and forking.
No contribution is automatically accepted or merged.

검토 목적의 제한적인 공개 샘플입니다. 본 안내만으로 별도의 오픈소스 또는 재이용 허락이 부여되는 것은 아니며 GitHub 이용약관 및 관련 법률이 적용됩니다(허용된 열람과 포크 포함).
제안된 변경은 자동으로 채택하거나 병합하지 않습니다.
