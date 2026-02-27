# Design Patterns Study

디자인 패턴 학습 정리 문서

---

## 목차

- [Creational Patterns (생성 패턴)](#creational-patterns-생성-패턴)
  - [Factory Method](#factory-method)
  - [Abstract Factory](#abstract-factory)
  - [Builder](#builder)
  - [Prototype](#prototype)
  - [Singleton](#singleton)
- [Structural Patterns (구조 패턴)](#structural-patterns-구조-패턴)
  - [Adapter](#adapter)
  - [Bridge](#bridge)
  - [Composite](#composite)
  - [Decorator](#decorator)
  - [Facade](#facade)
  - [Flyweight](#flyweight)
  - [Proxy](#proxy)
- [Behavioral Patterns (행동 패턴)](#behavioral-patterns-행동-패턴)

---

# Creational Patterns (생성 패턴)

객체 생성 메커니즘을 다루는 패턴. 상황에 맞게 객체를 생성하는 방법을 제공한다.

---

## Factory Method

> 객체 생성을 서브클래스에 위임하는 패턴

### 핵심 개념

- **Creator**(부모 클래스)가 객체 생성 메서드를 정의하지만, 실제 생성은 **서브클래스**가 결정
- 객체 생성 로직을 분리하여 코드의 결합도를 낮춤

### 구조

```
Dialog (추상 클래스 - Creator)
├── renderWindow()          ← 공통 로직
└── abstract createButton() ← 팩토리 메서드
        │
        ├── WindowsDialog ──→ createButton() → WindowsButton
        └── HtmlDialog ────→ createButton() → HtmlButton
```

### 코드 위치

```
src/main/java/org/example/pattern/creational/Factory/
├── Dialog.java              // Creator (추상 클래스)
├── WindowsDialog.java       // Concrete Creator
├── HtmlDialog.java          // Concrete Creator
└── buttons/
    ├── Button.java          // Product (인터페이스)
    ├── WindowsButton.java   // Concrete Product
    └── HtmlButton.java      // Concrete Product
```

### 핵심 코드

```java
// Creator - 팩토리 메서드를 가진 추상 클래스
public abstract class Dialog {
  public void renderWindow() {
    Button okButton = createButton();  // 어떤 버튼인지 모름
    okButton.render();
  }

  public abstract Button createButton();  // 서브클래스가 결정
}

// Concrete Creator - 실제 객체 생성
public class WindowsDialog extends Dialog {
  @Override
  public Button createButton() {
    return new WindowsButton();
  }
}
```

### 사용 예시

```java
Dialog dialog;
String os = System.getProperty("os.name").toLowerCase();

if (os.contains("win")) {
    dialog = new WindowsDialog();
} else {
    dialog = new HtmlDialog();
}

dialog.renderWindow();  // 내부에서 알맞은 Button 생성
```

### 언제 사용하나?

- 생성할 객체의 타입을 런타임에 결정해야 할 때
- 객체 생성 로직을 서브클래스에 위임하고 싶을 때
- 단일 제품의 생성 방식만 다를 때

---

## Abstract Factory

> 관련된 객체들의 제품군(family)을 일관성 있게 생성하는 패턴

### 핵심 개념

- **여러 종류의 관련 객체**를 함께 생성
- 제품군의 일관성을 보장 (MacOS 버튼 + MacOS 체크박스)
- Factory Method와 달리 **여러 개의 생성 메서드**를 가짐

### 구조

```
GUIFactory (인터페이스 - Abstract Factory)
├── createButton()
└── createCheckbox()
        │
        ├── MacOSFactory ────→ MacOSButton + MacOSCheckbox
        └── WindowsFactory ──→ WindowsButton + WindowsCheckbox
```

### 코드 위치

```
src/main/java/org/example/pattern/creational/Abstract/
├── GUIFactory.java          // Abstract Factory (인터페이스)
├── MacOSFactory.java        // Concrete Factory
├── WindowsFactory.java      // Concrete Factory
├── buttons/
│   ├── Button.java          // Abstract Product
│   ├── MacOSButton.java     // Concrete Product
│   └── WindowsButton.java   // Concrete Product
└── checkboxes/
    ├── Checkbox.java        // Abstract Product
    ├── MacOSCheckbox.java   // Concrete Product
    └── WindowsCheckbox.java // Concrete Product
```

### 핵심 코드

```java
// Abstract Factory - 여러 제품 생성 메서드 정의
public interface GUIFactory {
  Button createButton();      // 제품 1
  Checkbox createCheckbox();  // 제품 2
}

// Concrete Factory - 같은 테마의 제품군 생성
public class MacOSFactory implements GUIFactory {
  @Override
  public Button createButton() {
    return new MacOSButton();
  }

  @Override
  public Checkbox createCheckbox() {
    return new MacOSCheckbox();
  }
}
```

### 사용 예시

```java
// 팩토리 선택
GUIFactory factory = new MacOSFactory();
// GUIFactory factory = new WindowsFactory();

// 같은 테마의 제품군 생성
Button button = factory.createButton();
Checkbox checkbox = factory.createCheckbox();

button.paint();
checkbox.paint();
```

### 언제 사용하나?

- 관련된 여러 객체를 일관성 있게 생성해야 할 때
- 제품군 간의 호환성이 중요할 때
- UI 테마, 플랫폼별 컴포넌트 등

### Factory Method vs Abstract Factory

| Factory Method | Abstract Factory |
|----------------|------------------|
| **단일 제품** 생성 | **제품군** 생성 |
| `createButton()` 하나 | `createButton()` + `createCheckbox()` 여러 개 |
| 상속으로 확장 | 구성(composition)으로 확장 |

---

## Builder

> 복잡한 객체를 단계별로 생성하는 패턴

### 핵심 개념

- 복잡한 객체를 **단계별로 조립**
- 같은 생성 과정으로 **다른 표현**의 객체 생성 가능 (Car, Manual)
- 생성자 파라미터가 많을 때 유용
- **Director**: 생성 순서를 아는 감독 (선택적)

### 구조

```
Builder (인터페이스)
├── setCarType(), setSeats(), setEngine()...
│
├── CarBuilder ──────→ getResult() → Car
└── CarManualBuilder ─→ getResult() → Manual

Director (선택적)
├── constructSportsCar(builder)
├── constructCityCar(builder)
└── constructSUV(builder)
```

### 코드 위치

```
src/main/java/org/example/pattern/creational/Builder/
├── Builder.java           // Builder 인터페이스
├── CarBuilder.java        // Concrete Builder
├── CarManualBuilder.java  // Concrete Builder
├── Director.java          // Director (빌드 순서 관리)
├── Car.java               // Product
├── Manual.java            // Product
├── Engine.java            // 부품
├── GPSNavigator.java      // 부품
├── TripComputer.java      // 부품
├── Transmission.java      // 부품 (enum)
└── CarType.java           // 부품 (enum)
```

### 핵심 코드

```java
// Builder 인터페이스 - 빌드 단계 정의
public interface Builder {
  void setCarType(CarType type);
  void setSeats(int seats);
  void setEngine(Engine engine);
  void setTransmission(Transmission transmission);
  void setTripComputer(TripComputer tripComputer);
  void setGPSNavigator(GPSNavigator gpsNavigator);
}

// Concrete Builder - 실제 조립
public class CarBuilder implements Builder {
  private CarType type;
  private int seats;
  private Engine engine;
  // ...

  @Override
  public void setSeats(int seats) {
    this.seats = seats;
  }

  public Car getResult() {
    return new Car(type, seats, engine, transmission, tripComputer, gpsNavigator);
  }
}

// Director - 빌드 레시피
public class Director {
  public void constructSportsCar(Builder builder) {
    builder.setCarType(CarType.SPORTS_CAR);
    builder.setSeats(2);
    builder.setEngine(new Engine(3.0, 0));
    builder.setTransmission(Transmission.SEMI_AUTOMATIC);
    builder.setTripComputer(new TripComputer());
    builder.setGPSNavigator(new GPSNavigator());
  }
}
```

### 사용 예시

```java
// 방법 1: Director 사용 (미리 정의된 레시피)
Director director = new Director();
CarBuilder carBuilder = new CarBuilder();
director.constructSportsCar(carBuilder);
Car sportsCar = carBuilder.getResult();

// 같은 설정으로 Manual 생성
CarManualBuilder manualBuilder = new CarManualBuilder();
director.constructSportsCar(manualBuilder);
Manual manual = manualBuilder.getResult();

// 방법 2: 직접 커스텀 빌드
CarBuilder customBuilder = new CarBuilder();
customBuilder.setCarType(CarType.CITY_CAR);
customBuilder.setSeats(4);
customBuilder.setEngine(new Engine(1.6, 0));
customBuilder.setTransmission(Transmission.AUTOMATIC);
Car customCar = customBuilder.getResult();

// 생성 후 객체 사용
Engine engine = sportsCar.getEngine();
engine.on();
engine.go(100);
sportsCar.getTripComputer().showStatus();
```

### 실무에서의 Builder (Lombok)

```java
@Builder
public class UserDTO {
    private String name;
    private String email;
    private int age;
}

// 사용
UserDTO user = UserDTO.builder()
    .name("홍길동")
    .email("hong@example.com")
    .age(25)
    .build();
```

### 언제 사용하나?

- 생성자 파라미터가 많을 때
- 선택적 파라미터가 많을 때
- 객체 생성 과정이 복잡할 때
- DTO, Entity, Config 객체 생성 시

### 상세 설명

#### CarBuilder vs CarManualBuilder - 왜 두 개?

**같은 설정으로 다른 결과물**을 만들기 위해서다.

```
같은 "스포츠카" 설정
        │
        ├── CarBuilder ────→ Car 객체 (실제 차)
        │
        └── CarManualBuilder ─→ Manual 객체 (사용 설명서)
```

실무 비유:
- 같은 주문서로 **제품**도 만들고 **영수증**도 만드는 것
- 같은 설계로 **건물**도 짓고 **설계 문서**도 만드는 것

#### Director - 역할

**"레시피를 알고 있는 감독"**이다.

```java
public class Director {
  // 스포츠카 레시피
  public void constructSportsCar(Builder builder) {
    builder.setCarType(CarType.SPORTS_CAR);
    builder.setSeats(2);
    builder.setEngine(new Engine(3.0, 0));
    // ...
  }

  // SUV 레시피
  public void constructSUV(Builder builder) {
    builder.setCarType(CarType.SUV);
    builder.setSeats(4);
    // ...
  }
}
```

Director가 있으면:
```java
director.constructSportsCar(builder);  // 간단하게 호출만
```

Director가 없으면:
```java
// 매번 다 직접 설정해야 함
builder.setCarType(CarType.SPORTS_CAR);
builder.setSeats(2);
builder.setEngine(new Engine(3.0, 0));
// ... 계속
```

비유: 요리사(Director)가 레시피를 알고 있으면, 주문만 하면 됨. 없으면 직접 재료부터 다 준비해야 함.

#### 전체 흐름

```
[Client/Main]
      │
      │ 1. Director 생성
      ▼
[Director] ─── "스포츠카는 이렇게 만들어"
      │
      │ 2. Builder 선택 (Car? Manual?)
      ▼
[CarBuilder] 또는 [CarManualBuilder]
      │
      │ 3. Director가 Builder에게 지시
      │    setCarType() → setSeats() → setEngine() → ...
      ▼
[Builder 내부]
      │  type = SPORTS_CAR
      │  seats = 2
      │  engine = 3.0
      │
      │ 4. getResult() 호출
      ▼
[Car] 또는 [Manual] 완성!
```

#### 구성 요소 정리

| 구성 요소 | 역할 | 비유 |
|----------|------|------|
| **Builder 인터페이스** | 빌드 단계 정의 | 조립 설명서 |
| **CarBuilder** | Car 객체 조립 | 자동차 생산 라인 |
| **CarManualBuilder** | Manual 객체 조립 | 설명서 인쇄 라인 |
| **Director** | 빌드 순서/레시피 저장 | 요리사/감독 |
| **Client (Main)** | 원하는 것 주문 | 고객 |

---

## Prototype

> 기존 객체를 복제해서 새 객체를 생성하는 패턴

### 핵심 개념

- **new로 생성하지 않고 기존 객체를 복제(clone)**
- 객체 생성 비용이 클 때 유용 (DB 조회 후 생성된 객체 등)
- 구체 클래스를 몰라도 복제 가능
- **복사 생성자**를 통해 깊은 복사 구현

### 구조

```
Shape (추상 클래스 - Prototype)
├── x, y, color (공통 속성)
├── Shape(Shape target)   ← 복사 생성자
└── abstract clone()      ← 복제 메서드
        │
        ├── Circle ────→ clone() → new Circle(this)
        │   └── radius
        │
        └── Rectangle ─→ clone() → new Rectangle(this)
            └── width, height
```

### 코드 위치

```
src/main/java/org/example/pattern/creational/Prototype/
└── shapes/
    ├── Shape.java       // Prototype (추상 클래스)
    ├── Circle.java      // Concrete Prototype
    └── Ractangle.java   // Concrete Prototype
```

### 핵심 코드

```java
// Prototype - 복제 메서드를 가진 추상 클래스
public abstract class Shape {
  public int x;
  public int y;
  public String color;

  // 복사 생성자 - 깊은 복사
  public Shape(Shape target) {
    if (target != null) {
      this.x = target.x;
      this.y = target.y;
      this.color = target.color;
    }
  }

  public abstract Shape clone();  // 서브클래스가 구현
}

// Concrete Prototype - 실제 복제 구현
public class Circle extends Shape {
  public int radius;

  public Circle(Circle target) {
    super(target);  // 부모 속성 복사
    if (target != null) {
      this.radius = target.radius;  // 자신의 속성 복사
    }
  }

  @Override
  public Shape clone() {
    return new Circle(this);  // 자기 자신을 복사 생성자에 전달
  }
}
```

### 사용 예시

```java
// 원본 생성
Circle circle = new Circle();
circle.x = 10;
circle.y = 20;
circle.color = "red";
circle.radius = 15;

// 복제
Circle clonedCircle = (Circle) circle.clone();

// 둘은 다른 객체지만 같은 값
System.out.println(circle != clonedCircle);      // true (다른 객체)
System.out.println(circle.equals(clonedCircle)); // true (같은 값)

// 복제 후 수정해도 원본에 영향 없음
clonedCircle.radius = 100;
System.out.println(circle.radius);        // 15 (원본 유지)
System.out.println(clonedCircle.radius);  // 100 (복제본만 변경)

// 구체 타입을 몰라도 복제 가능
Shape unknownShape = circle;
Shape cloned = unknownShape.clone();  // Circle인지 몰라도 복제됨
```

### 언제 사용하나?

- 객체 생성 비용이 클 때 (DB 조회, 네트워크 요청 등)
- 구체 클래스에 의존하지 않고 복제하고 싶을 때
- 비슷한 객체를 여러 개 만들어야 할 때
- 객체의 상태를 저장하고 복원해야 할 때

### Prototype vs 다른 생성 패턴

| 패턴 | 방식 |
|------|------|
| **Factory Method** | 서브클래스가 `new`로 생성 |
| **Abstract Factory** | 팩토리가 `new`로 생성 |
| **Builder** | 단계별로 `new`로 생성 |
| **Prototype** | 기존 객체를 `clone()`으로 복제 |
| **Singleton** | 인스턴스 오직 하나만 존재 |

---

## Singleton

> 클래스의 인스턴스가 오직 하나만 존재하도록 보장하는 패턴

### 핵심 개념

- **인스턴스가 단 하나**만 존재함을 보장
- **전역 접근점** 제공 (`getInstance()`)
- **private 생성자**로 외부 생성 차단
- Lazy Initialization: 처음 호출 시에만 인스턴스 생성

### 구조

```
Singleton
├── private static instance     ← 유일한 인스턴스 저장
├── private Singleton()         ← 외부 생성 차단
└── public static getInstance() ← 인스턴스 접근점
```

### 코드 위치

```
src/main/java/org/example/pattern/creational/Singleton/
└── Singleton.java
```

### 핵심 코드

```java
public final class Singleton {
  private static Singleton instance;  // 유일한 인스턴스
  public String value;

  // private 생성자 - 외부에서 new 불가
  private Singleton(String value) {
    this.value = value;
  }

  // 인스턴스 접근점
  public static Singleton getInstance(String value) {
    if (instance == null) {           // 처음 호출 시에만
      instance = new Singleton(value); // 인스턴스 생성
    }
    return instance;
  }
}
```

### 사용 예시

```java
Singleton s1 = Singleton.getInstance("FOO");
Singleton s2 = Singleton.getInstance("BAR");

System.out.println(s1 == s2);      // true (같은 객체!)
System.out.println(s1.value);      // "FOO"
System.out.println(s2.value);      // "FOO" (BAR가 아님! 이미 생성됨)
```

### 멀티스레드 안전한 Singleton

현재 코드는 멀티스레드 환경에서 안전하지 않음. 개선 방법:

```java
// 방법 1: synchronized (성능 저하)
public static synchronized Singleton getInstance(String value) {
  if (instance == null) {
    instance = new Singleton(value);
  }
  return instance;
}

// 방법 2: Double-Checked Locking
private static volatile Singleton instance;

public static Singleton getInstance(String value) {
  if (instance == null) {
    synchronized (Singleton.class) {
      if (instance == null) {
        instance = new Singleton(value);
      }
    }
  }
  return instance;
}

// 방법 3: Eager Initialization (가장 간단)
private static final Singleton instance = new Singleton("DEFAULT");

public static Singleton getInstance() {
  return instance;
}
```

### 언제 사용하나?

- DB 커넥션 풀
- 로깅 시스템
- 설정(Configuration) 관리
- 캐시
- 스레드 풀

### 주의사항

- 전역 상태를 만들어 테스트가 어려워질 수 있음
- 멀티스레드 환경에서 동기화 필요
- 의존성 주입(DI) 환경에서는 프레임워크가 관리하는 경우가 많음 (Spring Bean 등)

---

# Structural Patterns (구조 패턴)

클래스와 객체를 더 큰 구조로 조합하는 패턴.

---

## Adapter

> 호환되지 않는 인터페이스를 연결해주는 패턴

### 핵심 개념

- **서로 다른 인터페이스를 가진 객체들을 연결**
- 기존 코드를 수정하지 않고 호환성 확보
- "변환기" 또는 "어댑터" 역할

### 현재 문제 상황

```
RoundHole (둥근 구멍)
    │
    │ fits(RoundPeg) ← 둥근 못만 받음!
    │
    ▼
RoundPeg (둥근 못) ✓ 호환
SquarePeg (네모 못) ✗ 호환 안 됨!
```

### Adapter가 해결

```
SquarePeg ──→ SquarePegAdapter ──→ RoundHole
 (네모 못)      (변환기)            (둥근 구멍)
              "나는 RoundPeg인 척 할게!"
```

### 구조

```
RoundHole
    │
    │ fits(RoundPeg)
    ▼
RoundPeg (기존 인터페이스)
    △
    │ extends
    │
SquarePegAdapter ───→ SquarePeg (adaptee)
    │
    └── getRadius() 오버라이드
        → SquarePeg의 width를 radius로 변환
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/Adapter/
├── RoundHole.java        // 기존 시스템 (둥근 구멍)
├── RoundPeg.java         // 기존 인터페이스 (둥근 못)
├── SquarePeg.java        // 적응 대상 (네모 못)
└── SquarePegAdapter.java // Adapter
```

### 핵심 코드

```java
// 기존 시스템 - 둥근 못만 받음
public class RoundHole {
  private double radius;

  public boolean fits(RoundPeg peg) {
    return this.getRadius() >= peg.getRadius();
  }
}

// 기존 인터페이스
public class RoundPeg {
  private double radius;

  public double getRadius() {
    return radius;
  }
}

// 적응 대상 - 호환 안 됨
public class SquarePeg {
  private double width;

  public double getWidth() {
    return width;
  }
}

// Adapter - RoundPeg를 상속하여 SquarePeg를 감쌈
public class SquarePegAdapter extends RoundPeg {
  private SquarePeg peg;  // 적응시킬 대상

  public SquarePegAdapter(SquarePeg peg) {
    this.peg = peg;
  }

  @Override
  public double getRadius() {
    // 정사각형의 width를 원의 radius로 변환!
    // 정사각형의 대각선/2 = 원에 외접하는 반지름
    return (Math.sqrt(Math.pow((peg.getWidth() / 2), 2) * 2));
  }
}
```

### 사용 예시

```java
RoundHole hole = new RoundHole(5);
RoundPeg roundPeg = new RoundPeg(5);

if (hole.fits(roundPeg)) {
  System.out.println("Round peg r5 fits round hole r5.");
}

SquarePeg smallSqPeg = new SquarePeg(2);
SquarePeg largeSqPeg = new SquarePeg(20);

// hole.fits(smallSqPeg);  // 컴파일 에러! 타입이 안 맞음

// Adapter로 감싸서 사용
SquarePegAdapter smallAdapter = new SquarePegAdapter(smallSqPeg);
SquarePegAdapter largeAdapter = new SquarePegAdapter(largeSqPeg);

if (hole.fits(smallAdapter)) {
  System.out.println("Square peg w2 fits round hole r5.");
}
if (!hole.fits(largeAdapter)) {
  System.out.println("Square peg w20 does not fit into round hole r5.");
}
```

### 비유

```
                    110V 콘센트 (한국)
                          │
                          │ 호환 안 됨!
                          ▼
220V 플러그 (유럽) ──→ 변압기/어댑터 ──→ 사용 가능!
```

### 언제 사용하나?

- 기존 클래스를 수정할 수 없을 때
- 외부 라이브러리와 내 코드를 연결할 때
- 레거시 코드와 새 코드를 통합할 때
- 서로 다른 API를 사용하는 시스템을 연결할 때

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Target** | 클라이언트가 사용하는 인터페이스 | `RoundPeg` |
| **Adaptee** | 적응이 필요한 기존 클래스 | `SquarePeg` |
| **Adapter** | Target을 구현하고 Adaptee를 감싸는 클래스 | `SquarePegAdapter` |
| **Client** | Target 인터페이스를 사용하는 코드 | `RoundHole` |

---

## Bridge

> 추상화와 구현을 분리하여 독립적으로 확장할 수 있게 하는 패턴

### 핵심 개념

- **추상화(Abstraction)와 구현(Implementation)을 분리**
- 두 계층이 **독립적으로 확장** 가능
- 상속 대신 **구성(composition)** 사용
- "has-a" 관계로 연결

### 문제 상황

```
Remote (리모컨)
    │
    ├── TvRemote
    │   ├── TvBasicRemote
    │   └── TvAdvancedRemote
    │
    └── RadioRemote
        ├── RadioBasicRemote
        └── RadioAdvancedRemote

문제: 기기와 리모컨 조합마다 클래스가 필요!
      → 클래스 폭발 (Class Explosion)
```

### Bridge가 해결

```
Abstraction (Remote)              Implementation (Device)
       │                                  │
       ├── BasicRemote ──────────────────►├── Tv
       │                                  │
       └── AdvancedRemote                 └── Radio

Remote가 Device를 "참조"하여 사용
→ 4개 클래스로 모든 조합 가능!
```

### 구조

```
Remote (Abstraction 인터페이스)
├── power()
├── volumeUp()
├── volumeDown()
└── channelUp/Down()
        │
        ├── BasicRemote ─────────┐
        │   └── device (참조) ──►│
        │                        │
        └── AdvancedRemote       │
            └── mute() 추가      │
                                 ▼
                        Device (Implementation 인터페이스)
                        ├── enable/disable()
                        ├── setVolume()
                        └── setChannel()
                                │
                                ├── Tv
                                └── Radio
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/Bridge/
├── devices/
│   ├── Device.java       // Implementation 인터페이스
│   ├── Tv.java           // Concrete Implementation
│   └── Radio.java        // Concrete Implementation
└── remotes/
    ├── Remote.java       // Abstraction 인터페이스
    ├── BasicRemote.java  // Refined Abstraction
    └── AdvancedRemote.java // Refined Abstraction
```

### 핵심 코드

```java
// Implementation 인터페이스 - 기기의 저수준 동작
public interface Device {
  boolean isEnabled();
  void enable();
  void disable();
  int getVolume();
  void setVolume(int percent);
  int getChannel();
  void setChannel(int channel);
}

// Concrete Implementation - TV
public class Tv implements Device {
  private boolean on = false;
  private int volume = 30;
  private int channel = 1;

  @Override
  public void enable() { on = true; }

  @Override
  public void setVolume(int volume) {
    if (volume > 100) this.volume = 100;
    else if (volume < 0) this.volume = 0;
    else this.volume = volume;
  }
  // ...
}

// Abstraction 인터페이스 - 리모컨의 고수준 동작
public interface Remote {
  void power();
  void volumeUp();
  void volumeDown();
  void channelUp();
  void channelDown();
}

// Refined Abstraction - 기본 리모컨
public class BasicRemote implements Remote {
  protected Device device;  // Bridge! Implementation을 참조

  public BasicRemote(Device device) {
    this.device = device;
  }

  @Override
  public void power() {
    if (device.isEnabled()) {
      device.disable();
    } else {
      device.enable();
    }
  }

  @Override
  public void volumeUp() {
    device.setVolume(device.getVolume() + 10);
  }
  // ...
}

// Refined Abstraction - 고급 리모컨 (기능 추가)
public class AdvancedRemote extends BasicRemote {
  public AdvancedRemote(Device device) {
    super.device = device;
  }

  public void mute() {  // 추가 기능!
    device.setVolume(0);
  }
}
```

### 사용 예시

```java
// TV + BasicRemote 조합
Device tv = new Tv();
BasicRemote basicRemote = new BasicRemote(tv);

basicRemote.power();      // TV 켜기
basicRemote.volumeUp();   // 볼륨 +10
basicRemote.channelUp();  // 채널 +1
tv.printStatus();

// Radio + AdvancedRemote 조합
Device radio = new Radio();
AdvancedRemote advancedRemote = new AdvancedRemote(radio);

advancedRemote.power();    // Radio 켜기
advancedRemote.volumeUp(); // 볼륨 +10
advancedRemote.mute();     // AdvancedRemote만의 기능!
radio.printStatus();

// 같은 BasicRemote로 다른 기기도 조작 가능!
BasicRemote radioBasic = new BasicRemote(radio);
radioBasic.power();  // Radio 끄기
```

### 비유

```
              ┌─────────────────────────┐
              │     Abstraction         │
              │    (운전 인터페이스)    │
              │  핸들, 가속, 브레이크   │
              └───────────┬─────────────┘
                          │ Bridge (연결)
              ┌───────────┴─────────────┐
              │    Implementation       │
              │    (엔진/구동 시스템)   │
              │  가솔린, 전기, 하이브리드│
              └─────────────────────────┘

운전자는 항상 같은 방식으로 운전 (핸들, 페달)
→ 엔진이 가솔린이든 전기든 상관없이 동작!
```

### 언제 사용하나?

- 추상화와 구현이 **독립적으로 확장**되어야 할 때
- **클래스 폭발**을 방지하고 싶을 때
- 런타임에 구현을 변경해야 할 때
- 플랫폼 독립적인 기능을 만들 때

### Adapter vs Bridge

| Adapter | Bridge |
|---------|--------|
| 기존 코드를 **호환**시킴 | 설계 시 **분리**를 위해 사용 |
| 이미 존재하는 인터페이스 연결 | 처음부터 확장성 고려 |
| 사후 적용 (레거시 통합) | 사전 설계 |

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Abstraction** | 고수준 제어 인터페이스 | `Remote` |
| **Refined Abstraction** | Abstraction 확장 | `BasicRemote`, `AdvancedRemote` |
| **Implementation** | 저수준 동작 인터페이스 | `Device` |
| **Concrete Implementation** | Implementation 구현 | `Tv`, `Radio` |

---

## Composite

> 개별 객체와 객체들의 집합(그룹)을 동일하게 다루는 패턴

### 핵심 개념

- **단일 객체(Leaf)**와 **복합 객체(Composite)**를 같은 인터페이스로 처리
- **트리 구조**로 객체를 구성
- 클라이언트는 개별인지 그룹인지 **구분 없이 동일하게 사용**

### 쉬운 비유: 파일 시스템

```
📁 폴더 (Composite)
├── 📄 파일1.txt (Leaf)
├── 📄 파일2.txt (Leaf)
└── 📁 하위폴더 (Composite)
    ├── 📄 파일3.txt (Leaf)
    └── 📄 파일4.txt (Leaf)

- 파일(Leaf): 단일 객체, 자식이 없음
- 폴더(Composite): 파일이나 다른 폴더를 담을 수 있음
- 핵심: 파일이든 폴더든 "삭제", "이름변경" 할 수 있음 → 같은 인터페이스!
```

### 구조

```
Shape (인터페이스 - Component)
├── move(), paint(), select()...
│
├── BaseShape (추상 클래스)
│   │
│   ├── Dot (Leaf) ────────── 점 하나
│   ├── Circle (Leaf) ─────── 원 하나
│   ├── Rectangle (Leaf) ──── 사각형 하나
│   │
│   └── CompoundShape (Composite) ─── 여러 도형을 담는 컨테이너
│       └── List<Shape> children ← 자식들 (Dot, Circle, 또는 다른 CompoundShape!)
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/composite/
├── Shape.java          // Component 인터페이스
├── BaseShape.java      // 공통 구현
├── Dot.java            // Leaf
├── Circle.java         // Leaf
├── Rectangle.java      // Leaf
├── CompoundShape.java  // Composite (핵심!)
└── ImageEditor.java    // Client
```

### 핵심 코드

```java
// Component - 공통 인터페이스
public interface Shape {
  int getX();
  int getY();
  void move(int x, int y);
  void paint(Graphics graphics);
}

// Leaf - 단일 객체 (원)
public class Circle extends BaseShape {
  public int radius;

  @Override
  public void paint(Graphics graphics) {
    super.paint(graphics);
    graphics.drawOval(x, y, getWidth() - 1, getHeight() - 1);
  }
}

// ⭐ Composite - 여러 Shape를 담는 컨테이너
public class CompoundShape extends BaseShape {
  protected List<Shape> children = new ArrayList<>();  // 자식들!

  // 자식 추가/제거
  public void add(Shape component) {
    children.add(component);
  }

  public void remove(Shape child) {
    children.remove(child);
  }

  // ⭐ 핵심: move()를 호출하면 모든 자식에게 전파!
  @Override
  public void move(int x, int y) {
    for (Shape child : children) {
      child.move(x, y);  // 자식이 Circle이든, CompoundShape이든 동일하게 동작!
    }
  }

  // ⭐ 핵심: paint()도 모든 자식에게 전파!
  @Override
  public void paint(Graphics graphics) {
    if (isSelected()) {
      // 선택된 경우 테두리 그리기
      graphics.drawRect(getX() - 1, getY() - 1, getWidth() + 1, getHeight() + 1);
    }
    // 모든 자식 그리기
    for (Shape child : children) {
      child.paint(graphics);  // 각자 알아서 그려짐
    }
  }

  // 그룹 전체의 위치/크기 계산
  @Override
  public int getX() {
    int x = children.get(0).getX();
    for (Shape child : children) {
      if (child.getX() < x) x = child.getX();
    }
    return x;  // 가장 왼쪽 자식의 X
  }
}
```

### 사용 예시

```java
// 개별 도형들 (Leaf)
Circle circle = new Circle(10, 10, 50, Color.RED);
Rectangle rect = new Rectangle(100, 100, 80, 60, Color.BLUE);
Dot dot = new Dot(200, 200, Color.GREEN);

// 그룹으로 묶기 (Composite)
CompoundShape group = new CompoundShape(circle, rect);

// ⭐ 그룹 전체를 한 번에 이동!
group.move(50, 50);  // circle과 rect 둘 다 (50, 50) 이동됨!

// ⭐ 그룹도 그룹에 넣을 수 있음! (트리 구조)
CompoundShape bigGroup = new CompoundShape(group, dot);
bigGroup.move(10, 10);  // group(circle + rect) + dot 전부 이동!

// ⭐ 그리기도 한 줄로!
bigGroup.paint(graphics);  // 내부의 모든 도형이 그려짐

// ImageEditor는 CompoundShape를 내부적으로 사용
ImageEditor editor = new ImageEditor();
editor.loadShapes(circle, rect, dot);  // 내부에서 CompoundShape로 관리
```

### 트리 구조로 이해하기

```
bigGroup (CompoundShape)
    │
    ├── group (CompoundShape)
    │   ├── circle (Circle) ← Leaf
    │   └── rect (Rectangle) ← Leaf
    │
    └── dot (Dot) ← Leaf

bigGroup.move(10, 10) 호출 시:
1. bigGroup이 자식들에게 move() 전파
2. group이 자신의 자식들(circle, rect)에게 move() 전파
3. dot도 move() 실행
→ 모든 도형이 이동됨!
```

### 왜 유용한가?

```
┌─────────────────────────────────────────────────┐
│  Client (ImageEditor)                           │
│                                                 │
│  allShapes.paint(graphics);  ← 한 줄로 전부 그림!│
│  allShapes.move(10, 10);     ← 한 줄로 전부 이동!│
│                                                 │
│  Circle인지, CompoundShape인지 신경 안 써도 됨   │
└─────────────────────────────────────────────────┘
```

**Client는 개별 객체(Circle)든 복합 객체(CompoundShape)든 구분 없이 동일하게 사용!**

### 비유

```
그래픽 프로그램에서 도형 선택:

1. 원 하나 클릭 → 원만 선택
2. 드래그로 여러 도형 선택 → "그룹"이 됨
3. 그룹을 이동 → 내부 모든 도형이 함께 이동
4. 그룹 안에 또 그룹 → 중첩된 그룹도 가능

PowerPoint, Figma, Photoshop 모두 이 패턴 사용!
```

### 언제 사용하나?

- **트리 구조**로 객체를 표현해야 할 때
- **부분-전체 계층**을 표현해야 할 때
- 클라이언트가 개별/그룹을 **동일하게 처리**해야 할 때
- GUI 컴포넌트, 파일 시스템, 조직도 등

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Component** | 공통 인터페이스 | `Shape` |
| **Leaf** | 단일 객체, 자식 없음 | `Dot`, `Circle`, `Rectangle` |
| **Composite** | 자식을 가지는 복합 객체 | `CompoundShape` |
| **Client** | Component를 사용 | `ImageEditor` |

### Composite vs 다른 패턴

| 패턴 | 목적 |
|------|------|
| **Decorator** | 객체에 **기능을 추가** |
| **Composite** | 객체를 **트리 구조로 조합** |
| **Adapter** | 인터페이스를 **변환** |

---

## Decorator

> 객체에 동적으로 새로운 기능을 추가하는 패턴

### 핵심 개념

- **상속 없이** 객체에 기능을 추가
- 원본 객체를 **래핑(wrapping)**하여 기능 확장
- 여러 Decorator를 **중첩**해서 조합 가능
- 런타임에 동적으로 기능 추가/제거

### 쉬운 비유: 커피 주문

```
기본 커피 (Component)
    │
    ├── 에스프레소 → 가격: 3000원
    │
    └── 우유 추가 (Decorator) → +500원
        └── 시럽 추가 (Decorator) → +300원
            └── 휘핑 추가 (Decorator) → +500원

최종 가격: 3000 + 500 + 300 + 500 = 4300원

핵심: 기본 커피를 수정하지 않고 토핑(Decorator)을 계속 추가!
```

### 구조

```
DataSource (Component 인터페이스)
├── writeData()
└── readData()
        │
        ├── FileDataSource (Concrete Component)
        │   └── 실제 파일 읽기/쓰기
        │
        └── DataSourceDecorator (Base Decorator)
            └── wrappee (감싸는 대상)
                │
                ├── EncryptionDecorator
                │   └── 암호화/복호화 추가
                │
                └── CompressionDecorator
                    └── 압축/해제 추가
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/Decotators/
├── DataSource.java           // Component 인터페이스
├── FileDataSource.java       // Concrete Component
├── DataSourceDecorator.java  // Base Decorator
├── EncryptionDecorator.java  // Concrete Decorator
└── CompressionDecorator.java // Concrete Decorator
```

### 핵심 코드

```java
// Component 인터페이스
public interface DataSource {
  void writeData(String data);
  String readData();
}

// Concrete Component - 실제 파일 처리
public class FileDataSource implements DataSource {
  private String name;

  public FileDataSource(String name) {
    this.name = name;
  }

  @Override
  public void writeData(String data) {
    // 파일에 데이터 쓰기
    File file = new File(name);
    try (OutputStream fos = new FileOutputStream(file)) {
      fos.write(data.getBytes(), 0, data.length());
    } catch (IOException e) { ... }
  }

  @Override
  public String readData() {
    // 파일에서 데이터 읽기
    File file = new File(name);
    try (FileReader reader = new FileReader(file)) {
      // ...
    }
  }
}

// Base Decorator - 다른 DataSource를 감싸는 역할
public abstract class DataSourceDecorator implements DataSource {
  protected DataSource wrappee;  // 감싸는 대상!

  DataSourceDecorator(DataSource source) {
    this.wrappee = source;
  }

  @Override
  public void writeData(String data) {
    wrappee.writeData(data);  // 위임
  }

  @Override
  public String readData() {
    return wrappee.readData();  // 위임
  }
}

// Concrete Decorator - 암호화 기능 추가
public class EncryptionDecorator extends DataSourceDecorator {

  public EncryptionDecorator(DataSource source) {
    super(source);
  }

  @Override
  public void writeData(String data) {
    super.writeData(encode(data));  // 암호화 후 저장!
  }

  @Override
  public String readData() {
    return decode(super.readData());  // 읽은 후 복호화!
  }

  private String encode(String data) { /* 암호화 로직 */ }
  private String decode(String data) { /* 복호화 로직 */ }
}

// Concrete Decorator - 압축 기능 추가
public class CompressionDecorator extends DataSourceDecorator {

  public CompressionDecorator(DataSource source) {
    super(source);
  }

  @Override
  public void writeData(String data) {
    super.writeData(compress(data));  // 압축 후 저장!
  }

  @Override
  public String readData() {
    return decompress(super.readData());  // 읽은 후 압축 해제!
  }

  private String compress(String data) { /* 압축 로직 */ }
  private String decompress(String data) { /* 압축 해제 로직 */ }
}
```

### 사용 예시

```java
String salaryRecords = "Name,Salary\nJohn,100000\nJane,120000";

// 1. 기본: 파일에 그냥 저장
DataSource source = new FileDataSource("output.txt");
source.writeData(salaryRecords);
// output.txt: Name,Salary\nJohn,100000\nJane,120000

// 2. 암호화해서 저장
DataSource encrypted = new EncryptionDecorator(
    new FileDataSource("encrypted.txt")
);
encrypted.writeData(salaryRecords);
// encrypted.txt: (암호화된 문자열)

// 3. 압축해서 저장
DataSource compressed = new CompressionDecorator(
    new FileDataSource("compressed.txt")
);
compressed.writeData(salaryRecords);
// compressed.txt: (압축된 데이터)

// ⭐ 4. 암호화 + 압축해서 저장 (Decorator 중첩!)
DataSource encryptedAndCompressed = new EncryptionDecorator(
    new CompressionDecorator(
        new FileDataSource("secure.txt")
    )
);
encryptedAndCompressed.writeData(salaryRecords);
// 실행 순서: 암호화 → 압축 → 파일 저장

// 읽을 때는 역순: 파일 읽기 → 압축 해제 → 복호화
String data = encryptedAndCompressed.readData();
```

### Decorator 중첩 이해하기

```
writeData("Hello") 호출 시:

EncryptionDecorator
    │ encode("Hello") → "Ifmmp"
    ▼
CompressionDecorator
    │ compress("Ifmmp") → "xyz..."
    ▼
FileDataSource
    │ 파일에 "xyz..." 저장
    ▼
output.txt: xyz...

readData() 호출 시 (역순):

FileDataSource
    │ 파일에서 "xyz..." 읽음
    ▼
CompressionDecorator
    │ decompress("xyz...") → "Ifmmp"
    ▼
EncryptionDecorator
    │ decode("Ifmmp") → "Hello"
    ▼
결과: "Hello"
```

### 왜 상속보다 나은가?

```
상속으로 구현하면:

DataSource
├── FileDataSource
├── EncryptedFileDataSource
├── CompressedFileDataSource
├── EncryptedCompressedFileDataSource  ← 조합 폭발!
├── CompressedEncryptedFileDataSource
└── ...

Decorator로 구현하면:
- FileDataSource
- EncryptionDecorator
- CompressionDecorator
→ 3개 클래스로 모든 조합 가능!
```

### 언제 사용하나?

- 객체에 **동적으로** 기능을 추가하고 싶을 때
- 상속으로 인한 **클래스 폭발**을 방지하고 싶을 때
- 기능을 **조합**해서 사용해야 할 때
- Java I/O Stream (`BufferedInputStream`, `DataInputStream` 등)

### 실제 Java에서의 Decorator

```java
// Java I/O는 Decorator 패턴의 대표적 예시!
InputStream is = new BufferedInputStream(
    new FileInputStream("file.txt")
);

// BufferedInputStream이 FileInputStream을 "데코레이트"
// → 버퍼링 기능 추가
```

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Component** | 공통 인터페이스 | `DataSource` |
| **Concrete Component** | 기본 기능 구현 | `FileDataSource` |
| **Base Decorator** | Component를 감싸는 추상 클래스 | `DataSourceDecorator` |
| **Concrete Decorator** | 실제 기능 추가 | `EncryptionDecorator`, `CompressionDecorator` |

### Decorator vs 다른 패턴

| 패턴 | 목적 |
|------|------|
| **Adapter** | 인터페이스를 **변환** |
| **Decorator** | 객체에 **기능을 추가** |
| **Composite** | 객체를 **트리 구조로 조합** |
| **Proxy** | 객체에 대한 **접근을 제어** |

---

## Facade

> 복잡한 하위 시스템에 대한 단순화된 인터페이스를 제공하는 패턴

### 핵심 개념

- 복잡한 서브시스템을 **단순한 인터페이스**로 감쌈
- 클라이언트와 서브시스템 간의 **결합도를 낮춤**
- 서브시스템의 복잡성을 **숨기고** 쉽게 사용할 수 있게 함
- 서브시스템을 직접 사용하는 것도 여전히 가능

### 쉬운 비유: 호텔 컨시어지

```
고객 (Client)
    │
    │ "비행기 예약, 호텔, 렌터카 다 해주세요"
    ▼
컨시어지 (Facade) ─────────────────────────────────┐
    │                                              │
    ├──→ 항공사 시스템 (복잡한 API)                │
    ├──→ 호텔 예약 시스템 (복잡한 API)             │
    └──→ 렌터카 시스템 (복잡한 API)                │
                                                   │
고객은 컨시어지에게만 말하면 됨!                   │
복잡한 시스템들은 컨시어지가 알아서 처리           │
───────────────────────────────────────────────────┘
```

### 구조

```
VideoConversionFacade (Facade)
    │
    │ convertVideo(fileName, format)
    │     ← 단순한 메서드 하나로 모든 작업 처리!
    │
    ├──→ VideoFile        (파일 정보 추출)
    ├──→ CodecFactory     (코덱 선택)
    ├──→ Codec            (MPEG4 / Ogg)
    ├──→ BitrateReader    (비트레이트 읽기/변환)
    └──→ AudioMixer       (오디오 믹싱)

클라이언트는 Facade만 사용하면 됨!
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/Facade/
├── VideoConversionFacade.java  // Facade (핵심!)
├── VideoFile.java              // 서브시스템
├── Codec.java                  // 서브시스템 (인터페이스)
├── MPEG4CompressionCodec.java  // 서브시스템
├── OggCompressionCodec.java    // 서브시스템
├── CodecFactory.java           // 서브시스템
├── BitrateReader.java          // 서브시스템
└── AudioMixer.java             // 서브시스템
```

### 핵심 코드

```java
// Facade - 복잡한 서브시스템을 단순하게 감싸는 클래스
public class VideoConversionFacade {

  // ⭐ 단 하나의 메서드로 복잡한 변환 과정 처리!
  public File convertVideo(String fileName, String format) {
    System.out.println("VideoConversionFacade: conversion started.");

    // 1. 비디오 파일 로드
    VideoFile file = new VideoFile(fileName);

    // 2. 소스 코덱 추출
    Codec sourceCodec = CodecFactory.extract(file);

    // 3. 대상 코덱 결정
    Codec destinationCodec;
    if (format.equals("mp4")) {
      destinationCodec = new MPEG4CompressionCodec();
    } else {
      destinationCodec = new OggCompressionCodec();
    }

    // 4. 비트레이트 읽기
    VideoFile buffer = BitrateReader.read(file, sourceCodec);

    // 5. 코덱 변환
    VideoFile intermediateResult = BitrateReader.convert(buffer, destinationCodec);

    // 6. 오디오 믹싱
    File result = (new AudioMixer()).fix(intermediateResult);

    System.out.println("VideoConversionFacade: conversion completed.");
    return result;
  }
}

// 서브시스템 - 비디오 파일
public class VideoFile {
  private String name;
  private String codecType;

  public VideoFile(String name) {
    this.name = name;
    this.codecType = name.substring(name.lastIndexOf(".") + 1);
  }

  public String getCodecType() { return codecType; }
  public String getName() { return name; }
}

// 서브시스템 - 코덱 팩토리
public class CodecFactory {
  public static Codec extract(VideoFile file) {
    String type = file.getCodecType();
    if (type.equals("mp4")) {
      return new MPEG4CompressionCodec();
    } else {
      return new OggCompressionCodec();
    }
  }
}

// 서브시스템 - 비트레이트 리더
public class BitrateReader {
  public static VideoFile read(VideoFile file, Codec codec) {
    System.out.println("BitrateReader: reading file...");
    return file;
  }

  public static VideoFile convert(VideoFile buffer, Codec codec) {
    System.out.println("BitrateReader: converting file...");
    return buffer;
  }
}

// 서브시스템 - 오디오 믹서
public class AudioMixer {
  public File fix(VideoFile videoFile) {
    System.out.println("AudioMixer: fixing audio...");
    return new File("tmp");
  }
}
```

### 사용 예시

```java
// ❌ Facade 없이 직접 사용하면?
VideoFile file = new VideoFile("video.ogg");
Codec sourceCodec = CodecFactory.extract(file);
Codec destinationCodec = new MPEG4CompressionCodec();
VideoFile buffer = BitrateReader.read(file, sourceCodec);
VideoFile intermediate = BitrateReader.convert(buffer, destinationCodec);
File result = new AudioMixer().fix(intermediate);
// → 복잡하고, 서브시스템 변경 시 클라이언트도 수정 필요

// ✅ Facade 사용하면?
VideoConversionFacade converter = new VideoConversionFacade();
File mp4 = converter.convertVideo("video.ogg", "mp4");
// → 단 한 줄! 서브시스템 변경되어도 클라이언트는 그대로
```

### Facade 없이 vs 있을 때

```
Facade 없이:
┌───────────────────────────────────────┐
│  Client                               │
│                                       │
│  VideoFile file = new VideoFile();    │
│  Codec codec = CodecFactory.extract();│
│  BitrateReader.read();                │
│  BitrateReader.convert();             │
│  AudioMixer.fix();                    │
│                                       │
│  → 모든 서브시스템을 알아야 함        │
│  → 서브시스템 변경 시 Client도 수정   │
└───────────────────────────────────────┘

Facade 있을 때:
┌───────────────────────────────────────┐
│  Client                               │
│                                       │
│  facade.convertVideo("video.ogg",     │
│                      "mp4");          │
│                                       │
│  → 서브시스템 몰라도 됨               │
│  → 서브시스템 변경해도 Client 그대로  │
└───────────────────────────────────────┘
```

### 언제 사용하나?

- 복잡한 서브시스템에 **단순한 인터페이스**가 필요할 때
- 서브시스템과 클라이언트 간의 **결합도를 낮추고** 싶을 때
- 서브시스템을 **계층화**하고 싶을 때
- 레거시 코드나 외부 라이브러리를 **래핑**할 때

### 실제 사용 예시

```java
// Spring의 JdbcTemplate - JDBC의 복잡함을 숨김
JdbcTemplate template = new JdbcTemplate(dataSource);
List<User> users = template.query("SELECT * FROM users", rowMapper);
// → Connection, Statement, ResultSet 등을 직접 다룰 필요 없음!

// SLF4J - 다양한 로깅 프레임워크에 대한 Facade
Logger logger = LoggerFactory.getLogger(MyClass.class);
logger.info("Hello");
// → Log4j, Logback 등 내부 구현을 몰라도 됨
```

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Facade** | 서브시스템에 대한 단순 인터페이스 | `VideoConversionFacade` |
| **Subsystem** | 실제 작업을 수행하는 클래스들 | `VideoFile`, `Codec`, `BitrateReader`, `AudioMixer` 등 |
| **Client** | Facade를 사용하는 코드 | `Main` |

### Facade vs 다른 패턴

| 패턴 | 목적 |
|------|------|
| **Adapter** | 인터페이스를 **변환** (호환성) |
| **Decorator** | 객체에 **기능을 추가** |
| **Facade** | 복잡한 시스템을 **단순화** |
| **Proxy** | 객체에 대한 **접근을 제어** |

### 주의사항

- Facade가 **God Object**가 되지 않도록 주의
  - 너무 많은 책임을 가지면 안 됨
  - 필요하다면 여러 Facade로 분리
- Facade는 서브시스템에 **추가적인 인터페이스**를 제공하는 것
  - 서브시스템을 완전히 숨기는 것이 아님
  - 필요하면 서브시스템을 직접 사용할 수도 있음

---

## Flyweight

> 공유를 통해 많은 수의 유사 객체를 효율적으로 지원하는 패턴

### 핵심 개념

- **공통 상태를 공유**하여 메모리 사용량을 줄임
- **내재적 상태(Intrinsic)**: 공유되는 불변 데이터 (Flyweight에 저장)
- **외재적 상태(Extrinsic)**: 각 객체마다 다른 데이터 (Context에 저장)
- 팩토리를 통해 Flyweight 객체를 **캐싱**하고 재사용

### 쉬운 비유: 글자 렌더링

```
문서에 "AAAAABBBBB" 10글자가 있다고 가정:

❌ Flyweight 없이:
- A 객체 5개 생성 (폰트, 크기, 색상 각각 저장)
- B 객체 5개 생성
- 총 10개 객체, 중복 데이터 많음

✅ Flyweight 사용:
- A 타입 1개 (폰트, 크기, 색상 공유)
- B 타입 1개
- 각 글자는 위치(x, y)만 따로 저장
- 총 2개 Flyweight + 10개 위치 정보
```

### 구조

```
│ TreeType (Flyweight) ──────────────────────────────┐
│ ├── name (공유)                                     │
│ ├── color (공유)                                    │
│ ├── otherTreeType (공유)                            │
│ └── draw(g, x, y) ← 외재적 상태는 파라미터로 받음         │
│                                                    │
│ TreeFactory (Flyweight Factory)                    │
│ ├── treeTypes: Map<String, TreeType>  ← 캐시!       │
│ └── getTreeType() → 있으면 반환, 없으면 생성            │
│                                                    │
│ Tree (Context)                                     │
│ ├── x, y (고유한 외재적 상태)                          │
│ └── type: TreeType (공유되는 Flyweight 참조)          │
│                                                    │
│ Forest (Client)                                    │
│ └── trees: List<Tree>                              │
─────────────────────────────────────────────────────┘
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/Flyweight/
├── TreeType.java      // Flyweight (공유 객체)
├── TreeFactory.java   // Flyweight Factory (캐싱)
├── Tree.java          // Context (외재적 상태 보관)
└── Forest.java        // Client
```

### 핵심 코드

```java
// Flyweight - 공유되는 내재적 상태
public class TreeType {
  private String name;        // 공유
  private Color color;        // 공유
  private String otherTreeType; // 공유

  public TreeType(String name, Color color, String otherTreeType) {
    this.name = name;
    this.color = color;
    this.otherTreeType = otherTreeType;
  }

  // 외재적 상태(x, y)는 파라미터로 받음!
  public void draw(Graphics g, int x, int y) {
    g.setColor(Color.BLACK);
    g.fillRect(x - 1, y, 3, 5);  // 나무 줄기
    g.setColor(color);
    g.fillOval(x - 5, y - 10, 10, 10);  // 나무 잎
  }
}

// Flyweight Factory - TreeType 캐싱 및 재사용
public class TreeFactory {
  static Map<String, TreeType> treeTypes = new HashMap<>();

  public static TreeType getTreeType(String name, Color color, String otherTreeType) {
    TreeType result = treeTypes.get(name);
    if (result == null) {
      // 없으면 새로 생성해서 캐시에 저장
      result = new TreeType(name, color, otherTreeType);
      treeTypes.put(name, result);
    }
    return result;  // 있으면 기존 것 반환
  }
}

// Context - 외재적 상태 + Flyweight 참조
public class Tree {
  private int x;          // 외재적 상태 (고유)
  private int y;          // 외재적 상태 (고유)
  private TreeType type;  // Flyweight 참조 (공유)

  public Tree(int x, int y, TreeType type) {
    this.x = x;
    this.y = y;
    this.type = type;
  }

  public void draw(Graphics g) {
    type.draw(g, x, y);  // Flyweight에게 그리기 위임
  }
}

// Client - 나무들을 관리
public class Forest extends JFrame {
  public List<Tree> trees = new ArrayList<>();

  public void plantTree(int x, int y, String name, Color color, String otherTreeType) {
    // Factory를 통해 TreeType 가져옴 (캐싱됨!)
    TreeType type = TreeFactory.getTreeType(name, color, otherTreeType);
    Tree tree = new Tree(x, y, type);
    trees.add(tree);
  }

  @Override
  public void paint(Graphics graphics) {
    for (Tree tree : trees) {
      tree.draw(graphics);
    }
  }
}
```

### 사용 예시

```java
Forest forest = new Forest();

// 1,000,000개의 나무를 심어도...
for (int i = 0; i < 1000000; i++) {
  int x = (int) (Math.random() * 500);
  int y = (int) (Math.random() * 500);

  // 나무 종류는 3가지뿐
  forest.plantTree(x, y, "Oak", Color.GREEN, "tall");
  forest.plantTree(x, y, "Pine", Color.DARK_GRAY, "thin");
  forest.plantTree(x, y, "Maple", Color.ORANGE, "wide");
}

// 실제로 생성되는 TreeType은 단 3개!
// Tree 객체는 많지만, 무거운 데이터(TreeType)는 공유됨
```

### 메모리 절약 이해하기

```
❌ Flyweight 없이 나무 1,000,000개:
┌──────────────────────────────────────────┐
│ Tree 1: x=10, y=20, name="Oak",          │
│         color=GREEN, other="tall"        │
├──────────────────────────────────────────┤
│ Tree 2: x=30, y=40, name="Oak",          │
│         color=GREEN, other="tall"        │ ← 중복!
├──────────────────────────────────────────┤
│ ... (998,998개 더)                       │
└──────────────────────────────────────────┘
→ 1,000,000개 × (name + color + other) = 엄청난 메모리

✅ Flyweight 사용:
┌─────────────────────────────┐
│ TreeType 캐시 (3개만!)      │
│ ├── "Oak": {GREEN, "tall"}  │
│ ├── "Pine": {GRAY, "thin"}  │
│ └── "Maple": {ORANGE,"wide"}│
└─────────────────────────────┘
         │ 참조
         ▼
┌────────────────────────────────┐
│ Tree 1: x=10, y=20, type→Oak  │
│ Tree 2: x=30, y=40, type→Oak  │
│ ... (가벼운 데이터만!)        │
└────────────────────────────────┘
→ 3개 TreeType + 1,000,000개 × (x + y + 참조) = 메모리 절약!
```

### 내재적 vs 외재적 상태

| 구분 | 내재적 상태 (Intrinsic) | 외재적 상태 (Extrinsic) |
|------|------------------------|------------------------|
| **저장 위치** | Flyweight (TreeType) | Context (Tree) |
| **특징** | 공유됨, 불변 | 개별 객체마다 다름 |
| **현재 코드** | name, color, otherTreeType | x, y |
| **메모리** | 한 번만 저장 | 객체마다 저장 |

### 언제 사용하나?

- 애플리케이션이 **매우 많은 수의 유사 객체**를 사용할 때
- 객체 수가 많아 **메모리 비용이 높을** 때
- 객체의 대부분의 상태를 **외재적으로 만들 수 있을** 때
- 공유로 인해 **동일한 객체를 여러 컨텍스트에서 사용** 가능할 때

### 실제 사용 예시

```java
// Java String Pool - 대표적인 Flyweight
String s1 = "Hello";
String s2 = "Hello";
System.out.println(s1 == s2);  // true! 같은 객체 공유

// Integer Cache (-128 ~ 127)
Integer i1 = Integer.valueOf(100);
Integer i2 = Integer.valueOf(100);
System.out.println(i1 == i2);  // true! 캐시된 객체 공유

// 게임에서 총알, 파티클 등 대량 객체
// 폰트 렌더링에서 글리프(glyph) 공유
```

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Flyweight** | 공유 가능한 내재적 상태 저장 | `TreeType` |
| **Flyweight Factory** | Flyweight 캐싱 및 관리 | `TreeFactory` |
| **Context** | 외재적 상태 저장, Flyweight 참조 | `Tree` |
| **Client** | Context 객체들을 관리 | `Forest` |

### Flyweight vs 다른 패턴

| 패턴 | 목적 |
|------|------|
| **Singleton** | 인스턴스가 **하나만** 존재 |
| **Flyweight** | 인스턴스를 **공유**하여 메모리 절약 |
| **Prototype** | 기존 객체를 **복제** |
| **Object Pool** | 객체를 **재사용** (생성 비용 절약) |

### 주의사항

- Flyweight는 **불변(immutable)**이어야 함
  - 공유 객체가 변경되면 모든 곳에 영향
- **스레드 안전성** 고려 필요
  - Factory의 캐시 접근 시 동기화
- 코드 **복잡도 증가**
  - 상태 분리로 인한 복잡성
  - 메모리 절약 효과가 있을 때만 사용

---

## Proxy

> 다른 객체에 대한 접근을 제어하는 대리인(대체물)을 제공하는 패턴

### 핵심 개념

- **실제 객체 대신 프록시 객체가 클라이언트의 요청을 처리**
- 실제 객체와 **같은 인터페이스**를 구현하여 투명하게 대체
- 접근 제어, 캐싱, 로깅, 지연 초기화 등 **부가 기능 추가**
- 클라이언트는 실제 객체인지 프록시인지 모름

### 쉬운 비유: 연예인 매니저

```
팬 (Client)
    │
    │ "사인해주세요!"
    ▼
매니저 (Proxy) ─────────────────────────────────┐
    │                                            │
    │ 스케줄 확인, 보안 체크, 요청 필터링        │
    │                                            │
    ├── ✅ 요청 승인 → 연예인(Real Subject)에게 전달
    └── ❌ 요청 거절 → 직접 처리                │
                                                 │
팬은 매니저를 통해서만 연예인에게 접근 가능      │
─────────────────────────────────────────────────┘
```

### 구조

```
ThirdPartyYouTubeLib (Subject 인터페이스)
├── popularVideos()
└── getVideo(videoId)
        │
        ├── ThirdPartyYouTubeClass (Real Subject)
        │   └── 실제 YouTube API 호출 (느림)
        │
        └── YouTubeCacheProxy (Proxy)
            ├── youtubeService (Real Subject 참조)
            ├── cachePopular (캐시)
            ├── cacheAll (캐시)
            └── 캐시에 있으면 바로 반환, 없으면 Real Subject 호출

YouTubeDownloader (Client)
└── api: ThirdPartyYouTubeLib ← 인터페이스로 참조 (Proxy든 Real이든 모름)
```

### 코드 위치

```
src/main/java/org/example/pattern/structural/Proxy/
├── some_cool_media_library/
│   ├── ThirdPartyYouTubeLib.java     // Subject 인터페이스
│   ├── ThirdPartyYouTubeClass.java   // Real Subject
│   └── Video.java                    // 데이터 모델
├── proxy/
│   └── YouTubeCacheProxy.java        // Proxy (핵심!)
└── downloader/
    └── YouTubeDownloader.java        // Client
```

### 핵심 코드

```java
// Subject 인터페이스 - Real Subject와 Proxy의 공통 인터페이스
public interface ThirdPartyYouTubeLib {
  HashMap<String, Video> popularVideos();
  Video getVideo(String videoId);
}

// Real Subject - 실제 YouTube API (느린 네트워크 호출)
public class ThirdPartyYouTubeClass implements ThirdPartyYouTubeLib {

  @Override
  public HashMap<String, Video> popularVideos() {
    connectToServer("http://www.youtube.com");  // 네트워크 지연!
    return getRandomVideos();
  }

  @Override
  public Video getVideo(String videoId) {
    connectToServer("http://www.youtube.com/" + videoId);  // 네트워크 지연!
    return getSomeVideo(videoId);
  }

  private void experienceNetworkLatency() {
    // 500ms ~ 1000ms 지연 시뮬레이션
    Thread.sleep(10);
  }
}

// ⭐ Proxy - 캐싱을 통한 접근 제어
public class YouTubeCacheProxy implements ThirdPartyYouTubeLib {
  private ThirdPartyYouTubeLib youtubeService;  // Real Subject 참조
  private HashMap<String, Video> cachePopular = new HashMap<>();
  private HashMap<String, Video> cacheAll = new HashMap<>();

  public YouTubeCacheProxy() {
    this.youtubeService = new ThirdPartyYouTubeClass();
  }

  @Override
  public HashMap<String, Video> popularVideos() {
    if (cachePopular.isEmpty()) {
      cachePopular = youtubeService.popularVideos();  // 첫 호출: Real Subject 호출
    } else {
      System.out.println("Using cached popular videos");  // 이후: 캐시 반환
    }
    return cachePopular;
  }

  @Override
  public Video getVideo(String videoId) {
    Video video = cacheAll.get(videoId);
    if (video == null) {
      video = youtubeService.getVideo(videoId);  // 캐시 미스: Real Subject 호출
      cacheAll.put(videoId, video);
    } else {
      System.out.println("Retrieved video '" + videoId + "' from cache.");  // 캐시 히트
    }
    return video;
  }

  public void reset() {
    cachePopular.clear();  // 캐시 초기화
    cacheAll.clear();
  }
}

// Client - Subject 인터페이스로 사용 (Proxy인지 Real인지 모름!)
public class YouTubeDownloader {
  private ThirdPartyYouTubeLib api;  // 인터페이스로 참조!

  public YouTubeDownloader(ThirdPartyYouTubeLib api) {
    this.api = api;
  }

  public void renderVideoPage(String videoId) {
    Video video = api.getVideo(videoId);
    System.out.println("ID: " + video.id);
    System.out.println("Title: " + video.title);
  }

  public void renderPopularVideos() {
    HashMap<String, Video> list = api.popularVideos();
    for (Video video : list.values()) {
      System.out.println("ID: " + video.id + " / Title: " + video.title);
    }
  }
}
```

### 사용 예시

```java
// ❌ Proxy 없이 - 매번 네트워크 호출 (느림)
YouTubeDownloader naiveDownloader = new YouTubeDownloader(
    new ThirdPartyYouTubeClass()
);
naiveDownloader.renderPopularVideos();  // 네트워크 호출 (느림)
naiveDownloader.renderPopularVideos();  // 또 네트워크 호출 (느림!)
naiveDownloader.renderVideoPage("catzzzzzzzzz");  // 네트워크 호출 (느림)
naiveDownloader.renderVideoPage("catzzzzzzzzz");  // 또 네트워크 호출 (느림!)

// ✅ Proxy 사용 - 캐시로 빠르게
YouTubeDownloader smartDownloader = new YouTubeDownloader(
    new YouTubeCacheProxy()
);
smartDownloader.renderPopularVideos();  // 첫 호출: 네트워크 (느림)
smartDownloader.renderPopularVideos();  // 두번째: 캐시 (빠름!)
smartDownloader.renderVideoPage("catzzzzzzzzz");  // 첫 호출: 네트워크 (느림)
smartDownloader.renderVideoPage("catzzzzzzzzz");  // 두번째: 캐시 (빠름!)
```

### Proxy의 동작 흐름

```
Client: popularVideos() 호출

[1차 호출]
YouTubeCacheProxy
    │ cachePopular 비어있음?  → YES
    │
    │ youtubeService.popularVideos() 호출
    ▼
ThirdPartyYouTubeClass
    │ connectToServer() → 네트워크 지연...
    │ getRandomVideos() → 데이터 반환
    ▼
YouTubeCacheProxy
    │ cachePopular에 저장
    └── 결과 반환

[2차 호출]
YouTubeCacheProxy
    │ cachePopular 비어있음?  → NO
    │ "Using cached popular videos"
    └── 캐시에서 바로 반환! (네트워크 호출 없음!)
```

### Proxy의 종류

```
1. 캐싱 프록시 (현재 구현)
   → 결과를 캐시하여 반복 요청 최적화

2. 가상 프록시 (Virtual Proxy)
   → 무거운 객체의 생성을 지연 (Lazy Initialization)

3. 보호 프록시 (Protection Proxy)
   → 접근 권한 체크 후 허용/거부

4. 로깅 프록시 (Logging Proxy)
   → 요청/응답을 기록

5. 원격 프록시 (Remote Proxy)
   → 원격 객체에 대한 로컬 대리인 (RMI, gRPC)
```

### 왜 유용한가?

```
┌──────────────────────────────────────────────┐
│  YouTubeDownloader (Client)                  │
│                                              │
│  api.popularVideos();   ← 한 줄 코드는 동일!     │
│  api.getVideo("abc");                        │
│                                              │
│  Real이든 Proxy든 동일하게 사용                   │
│  → 클라이언트 코드 변경 없이                       │
│    캐싱/로깅/보안 등 부가 기능 추가 가능!            │
└──────────────────────────────────────────────┘
```

### 언제 사용하나?

- **지연 초기화**: 무거운 객체를 실제 필요할 때만 생성
- **캐싱**: 동일한 요청의 결과를 재사용
- **접근 제어**: 특정 클라이언트만 서비스 접근 허용
- **로깅**: 요청 이력 기록
- **원격 서비스**: 네트워크 너머의 객체를 로컬처럼 사용

### 실제 사용 예시

```java
// Spring AOP - 프록시 기반 AOP
@Transactional  // 메서드 호출 전후에 트랜잭션 시작/커밋을 프록시가 처리
public void transferMoney(Account from, Account to, int amount) {
  from.withdraw(amount);
  to.deposit(amount);
}

// JPA Lazy Loading - 가상 프록시
@OneToMany(fetch = FetchType.LAZY)
private List<Order> orders;  // 실제 접근할 때까지 DB 조회 안 함

// Java Dynamic Proxy
Proxy.newProxyInstance(
    classLoader, interfaces, invocationHandler
);
```

### 구성 요소 정리

| 구성 요소 | 역할 | 현재 코드 |
|----------|------|----------|
| **Subject** | Real Subject와 Proxy의 공통 인터페이스 | `ThirdPartyYouTubeLib` |
| **Real Subject** | 실제 비즈니스 로직 수행 | `ThirdPartyYouTubeClass` |
| **Proxy** | Real Subject에 대한 접근 제어 | `YouTubeCacheProxy` |
| **Client** | Subject 인터페이스를 사용 | `YouTubeDownloader` |

### Proxy vs 다른 패턴

| 패턴 | 목적 |
|------|------|
| **Adapter** | 인터페이스를 **변환** (호환성) |
| **Decorator** | 객체에 **기능을 추가** (중첩 가능) |
| **Facade** | 복잡한 시스템을 **단순화** |
| **Proxy** | 객체에 대한 **접근을 제어** |

### Proxy vs Decorator

| Proxy | Decorator |
|-------|-----------|
| **접근 제어**가 주목적 | **기능 추가**가 주목적 |
| 보통 Real Subject를 **직접 관리** | 감싸는 대상을 **외부에서 주입** |
| 생명주기를 **프록시가 제어** | 생명주기는 **클라이언트가 제어** |
| 보통 **하나만** 사용 | **여러 개 중첩** 가능 |

---

# Behavioral Patterns (행동 패턴)

객체 간의 상호작용과 책임 분배를 다루는 패턴.

> *아직 작성된 패턴이 없습니다.*

---

## 패턴 비교 요약

| 패턴 | 목적 | 키워드 |
|------|------|--------|
| **Factory Method** | 서브클래스가 생성할 객체 결정 | 단일 제품, 상속 |
| **Abstract Factory** | 관련 객체들을 일괄 생성 | 제품군, 일관성 |
| **Builder** | 복잡한 객체를 단계별 조립 | 단계별, 복잡한 객체 |
| **Prototype** | 기존 객체를 복제해서 생성 | 복제, clone |
| **Singleton** | 인스턴스가 오직 하나만 존재 | 유일 인스턴스, 전역 접근 |
| **Adapter** | 호환되지 않는 인터페이스 연결 | 변환기, 래퍼 |
| **Bridge** | 추상화와 구현을 분리 | 독립 확장, 구성 |
| **Composite** | 개별/그룹 객체를 동일하게 처리 | 트리 구조, 부분-전체 |
| **Decorator** | 객체에 동적으로 기능 추가 | 래핑, 중첩 조합 |
| **Facade** | 복잡한 시스템을 단순화 | 단순 인터페이스, 서브시스템 |
| **Flyweight** | 공유로 메모리 절약 | 캐싱, 내재적/외재적 상태 |
| **Proxy** | 객체 접근을 제어 | 대리인, 캐싱, 지연 초기화 |