# ABAC Policy Engine

**Жоба атауы:** ABAC Policy Engine — атрибуттарға негізделген қол жеткізуді басқару жүйесі  
**Тілі:** Java 17  
**Құрастыру құралы:** Maven  
**Интерфейстері:** командалық жол (CLI), Java Swing GUI және браузерлік веб-интерфейс  
**Саясат форматы:** JSON

## 1. Жоба туралы

ABAC (Attribute-Based Access Control) — пайдаланушының рөлі, қолданатын құрылғысы, орналасқан жері, уақыты, сұралған ресурсы және әрекеті сияқты атрибуттарға сүйеніп, қол жеткізуге рұқсат беретін немесе тыйым салатын модель.

Бұл жоба JSON файлындағы саясат ережелерін оқиды, пайдаланушы сұранысының атрибуттарын сол ережелермен салыстырады және `PERMIT` немесе `DENY` шешімін шығарады. Жоба нәтижені командалық жолда, графикалық терезеде немесе браузердегі веб-бетте көрсетуге арналған.

> Ескерту: жобадағы сертификат беру қызметі — ABAC тексеруін көрсетуге арналған демонстрациялық мысал. Ол заңды күші бар ресми құжат жасамайды.

## 2. Жобаның мақсаты мен міндеттері

**Мақсаты:** Java тілінде атрибуттарға негізделген қол жеткізуді басқару механизмін іске асыру және оны веб-интерфейс арқылы тексеруге мүмкіндік беру.

**Міндеттері:**
- сұраныстың міндетті атрибуттарын қабылдау және тексеру;
- JSON файлынан саясат ережелерін оқу;
- `all`, `any`, `eq` және `timeBetween` шарттарын бағалау;
- `PERMIT` немесе `DENY` шешімін қалыптастыру;
- сәйкес келген ережелердің идентификаторларын көрсету;
- веб-интерфейс арқылы сұранысты тексеру;
- JUnit 5 көмегімен негізгі функцияларды тестілеу.

## 3. ABAC сұранысының атрибуттары

| Атрибут | Мағынасы | Мысал |
|---|---|---|
| `role` | Пайдаланушы рөлі | `employee`, `admin`, `teacher` |
| `device` | Құрылғы түрі | `corporate`, `personal` |
| `location` | Орналасқан жері | `office`, `public` |
| `time` | Сұраныс уақыты, `HH:mm` | `10:00` |
| `resource` | Қорғалатын ресурс | `report`, `certificate`, `document` |
| `action` | Орындалатын әрекет | `read`, `write`, `issue` |

Барлық алты атрибут толтырылуы керек. Уақыт `00:00`–`23:59` аралығындағы `HH:mm` пішімінде беріледі.

## 4. Қол жеткізу саясаты

Саясаттар `src/main/resources/policies.json` файлында сақталған. Қолданылатын алгоритм — **deny-overrides**: егер сәйкес келген ережелердің арасында `DENY` болса, соңғы шешім `DENY` болады. Егер тыйым болмаса, кемінде бір `PERMIT` ережесі сәйкес келсе, `PERMIT` беріледі. Ешбір ереже сәйкес келмесе, әдепкі шешім — `DENY`.

### Қазіргі саясаттағы ережелер

| Ереже ID | Шарт | Нәтиже |
|---|---|---|
| `deny-personal` | Құрылғы `personal` | DENY |
| `deny-public` | Орналасқан жер `public` | DENY |
| `allow-staff-report` | `employee` немесе `admin`; `corporate`; `office`; `report`; `read`; уақыт 09:00-ден бастап 18:00-ге дейінгі аралықта | PERMIT |
| `allow-admin-write` | `admin`; `corporate`; `office`; `report`; `write`; 09:00–18:00 | PERMIT |
| `allow-staff-certificate` | `employee` немесе `admin`; `corporate`; `office`; `certificate`; `issue`; 09:00–18:00 | PERMIT |
| `allow-teacher-document` | `teacher`; `corporate`; `office`; `document`; `read`; 09:00–18:00 | PERMIT |

Уақыт аралығының төменгі шегі кіреді, жоғарғы шегі кірмейді: `09:00 <= time < 18:00`. Сондықтан дәл `18:00` уақытында осы рұқсат ережелері сәйкес келмейді.

**Мысал:** `employee + corporate + office + 10:00 + report + read` сұранысы `PERMIT` алады. Ал `personal` құрылғысы немесе `public` орналасқан жері болса, сәйкес тыйым ережесі басым болады.

## 5. Жүйенің жұмыс алгоритмі

1. Жүйе `policies.json` файлын `PolicyLoader` арқылы оқиды.
2. Пайдаланушы алты атрибуттан тұратын сұраныс жібереді.
3. `AccessRequest` атрибуттардың толықтығын және уақыт пішімін тексереді.
4. `DefaultPolicyEngine` барлық саясат ережелерін бағалайды.
5. Әр ереженің шарты `Condition` интерфейсінің іске асырылымдары арқылы тексеріледі.
6. `deny-overrides` қағидасы бойынша `Decision` жасалады.
7. Нәтиже `PERMIT` немесе `DENY`, себеп коды және сәйкес келген ережелермен бірге көрсетіледі.

## 6. Веб-интерфейс

Веб-интерфейс `src/main/resources/web/index.html` файлында орналасқан. Java-дағы `WebServer` кіріктірілген `HttpServer` арқылы жергілікті HTTP серверін іске қосады.

Веб-бетте пайдаланушы мына өрістерді таңдайды:
- пайдаланушы рөлі;
- құрылғы;
- орналасқан жері;
- уақыт;
- ресурс;
- әрекет.

**«Қол жеткізуді тексеру»** батырмасы басылғанда браузер `POST /evaluate` сұранысын жібереді. Сервер ABAC қозғалтқышын шақырып, JSON форматында шешім қайтарады. Веб-бетте рұқсат немесе тыйым, себеп және сәйкес келген ережелер көрсетіледі.

Сервер әдепкіде `127.0.0.1:8080` мекенжайында іске қосылады. Бұл конфигурация веб-интерфейсті тек осы компьютерден ашуға арналған; жоба автоматты түрде интернетке жарияланбайды.

## 7. Қолданылған технологиялар

| Технология | Қолданылуы |
|---|---|
| Java 17 | Негізгі бағдарлама және сервер логикасы |
| Maven | Тәуелділіктерді басқару және жобаны жинақтау |
| Jackson Databind | JSON саясаттарын оқу және талдау |
| JUnit 5 | Автоматты тестілеу |
| Java `HttpServer` | Браузерден келетін HTTP сұраныстарын өңдеу |
| HTML, CSS, JavaScript | Веб-интерфейс |
| Git және GitHub | Нұсқаларды басқару және жобаны сақтау |
| GitHub Actions | Push және Pull Request кезінде тесттерді автоматты орындау |

## 8. Жоба құрылымы

```text
ABAC_Policy_Engine/
├── .github/
│   └── workflows/
│       └── ci.yml
├── src/
│   ├── main/
│   │   ├── java/kz/abac/
│   │   │   ├── Main.java
│   │   │   ├── WebServer.java
│   │   │   ├── certificate/
│   │   │   │   ├── CertificateResult.java
│   │   │   │   └── CertificateService.java
│   │   │   ├── condition/
│   │   │   │   ├── Condition.java
│   │   │   │   ├── All.java
│   │   │   │   ├── Any.java
│   │   │   │   ├── Equal.java
│   │   │   │   └── TimeRange.java
│   │   │   ├── engine/
│   │   │   │   ├── PolicyEngine.java
│   │   │   │   └── DefaultPolicyEngine.java
│   │   │   ├── loader/
│   │   │   │   └── PolicyLoader.java
│   │   │   ├── model/
│   │   │   │   ├── AccessRequest.java
│   │   │   │   ├── Decision.java
│   │   │   │   ├── Effect.java
│   │   │   │   └── Rule.java
│   │   │   └── ui/
│   │   │       └── CertificateWindow.java
│   │   └── resources/
│   │       ├── policies.json
│   │       └── web/
│   │           └── index.html
│   └── test/java/kz/abac/
│       ├── CertificateServiceTest.java
│       ├── MainTest.java
│       ├── PolicyEngineTest.java
│       ├── PolicyLoaderTest.java
│       └── ReadmeCompatibilityTest.java
├── pom.xml
├── README.md
├── run-gui.bat
├── run-gui.ps1
├── run-website.bat
└── run-website-mac.command
```

## 9. UML диаграммалары

### 9.1 Use Case Diagram — қолдану жағдайлары

```mermaid
flowchart LR
    U[Пайдаланушы / Әкімші] --> W((Атрибуттарды енгізу))
    U --> C((Қол жеткізуді тексеру))
    C --> P((Шешімді көру))
    A[Әзірлеуші] --> R((policies.json ережелерін өзгерту))
    A --> T((Тесттерді іске қосу))
    W --> C
    C --> E[ABAC Policy Engine]
    E --> P
```

### 9.2 Class Diagram — кластар диаграммасы

```mermaid
classDiagram
    direction TB
    class Main {
      +main(String[] args) void
      +run(String[] args, PrintStream out, PrintStream err) int
    }
    class WebServer {
      +start(int port) void
    }
    class AccessRequest {
      +Map~String,String~ attributes
      +get(String name) String
      +valid() boolean
      +role() String
      +device() String
      +location() String
      +time() LocalTime
      +resource() String
      +action() String
    }
    class Decision {
      +Effect effect
      +String reason
      +List~String~ matchedRules
    }
    class Effect {
      <<enumeration>>
      PERMIT
      DENY
    }
    class Rule {
      +String id
      +Effect effect
      +Condition condition
    }
    class PolicyEngine {
      <<interface>>
      +evaluate(AccessRequest request) Decision
    }
    class DefaultPolicyEngine {
      -List~Rule~ rules
      +evaluate(AccessRequest request) Decision
    }
    class PolicyLoader {
      +load(Path path) List~Rule~
      +parse(String json) List~Rule~
    }
    class Condition {
      <<interface>>
      +matches(AccessRequest request) boolean
    }
    class All
    class Any
    class Equal
    class TimeRange
    class CertificateService {
      -PolicyEngine policyEngine
      +issue(AccessRequest request, String applicantName, String certificateType) CertificateResult
    }
    class CertificateResult {
      +Decision decision
      +String applicantName
      +String certificateType
      +String certificateNumber
      +issued() boolean
    }
    Main ..> PolicyLoader
    Main ..> DefaultPolicyEngine
    Main ..> WebServer
    WebServer ..> AccessRequest
    WebServer ..> PolicyEngine
    PolicyEngine <|.. DefaultPolicyEngine
    DefaultPolicyEngine o-- Rule
    Rule --> Effect
    Rule --> Condition
    PolicyLoader ..> Rule : creates
    Condition <|.. All
    Condition <|.. Any
    Condition <|.. Equal
    Condition <|.. TimeRange
    Condition ..> AccessRequest : checks
    PolicyEngine ..> AccessRequest : input
    PolicyEngine ..> Decision : output
    Decision --> Effect
    CertificateService --> PolicyEngine
    CertificateService ..> CertificateResult
    CertificateResult --> Decision
```

### 9.3 Sequence Diagram — веб-сұраныстың орындалуы

```mermaid
sequenceDiagram
    actor User as Пайдаланушы
    participant Browser as Браузер (index.html)
    participant Server as WebServer
    participant Request as AccessRequest
    participant Engine as DefaultPolicyEngine
    participant Rules as policies.json ережелері

    User->>Browser: Атрибуттарды енгізеді
    User->>Browser: «Қол жеткізуді тексеру» батырмасын басады
    Browser->>Server: POST /evaluate (6 атрибут)
    Server->>Request: AccessRequest құрады
    Server->>Engine: evaluate(request)
    Engine->>Request: valid() тексереді
    Engine->>Rules: Ережелерді ретімен бағалайды
    Rules-->>Engine: Сәйкес ережелер
    Engine-->>Server: Decision (PERMIT немесе DENY)
    Server-->>Browser: JSON нәтиже
    Browser-->>User: Шешім мен себепті көрсетеді
```

### 9.4 Activity Diagram — қол жеткізуді тексеру алгоритмі

```mermaid
flowchart TD
    A([Бастау]) --> B[Сұраныс атрибуттарын енгізу]
    B --> C{Барлық атрибут дұрыс па?}
    C -->|Жоқ| D[DENY: INVALID_REQUEST]
    C -->|Иә| E[Саясат ережелерін тексеру]
    E --> F{Сәйкес DENY ережесі бар ма?}
    F -->|Иә| G[DENY: EXPLICIT_DENY]
    F -->|Жоқ| H{Сәйкес PERMIT ережесі бар ма?}
    H -->|Иә| I[PERMIT: MATCHED_PERMIT]
    H -->|Жоқ| J[DENY: DEFAULT_DENY]
    D --> K([Нәтижені көрсету])
    G --> K
    I --> K
    J --> K
    K --> L([Аяқтау])
```

## 10. Жобаны іске қосу

### Қажетті бағдарламалар

- JDK 17 немесе одан жоғары;
- Apache Maven;
- Git (GitHub репозиторийінен жүктеген жағдайда).

### macOS — веб-сайтты іске қосу

Жоба түбіріндегі терминалда:

```bash
chmod +x run-website-mac.command
./run-website-mac.command
```

Немесе Maven арқылы:

```bash
mvn clean package
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar --web
```

Содан кейін Safari немесе Chrome браузерінде ашыңыз:

```text
http://localhost:8080
```

Серверді тоқтату үшін терминалда `Ctrl+C` басыңыз.

### Windows — веб-сайтты іске қосу

Жоба түбіріндегі `run-website.bat` файлын іске қосыңыз. Немесе терминалда:

```bash
mvn clean package
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar --web
```

Браузерде `http://localhost:8080` мекенжайын ашыңыз.

### CLI режимі

```bash
mvn clean package
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar
```

Нақты атрибуттарды аргумент ретінде беру үлгісі:

```bash
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar employee corporate office 10:00 report read
```

### GUI режимі

```bash
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar --gui
```

## 11. Тестілеу

Барлық автоматты тесттерді орындау:

```bash
mvn test
```

Жобаны тесттермен бірге жинақтау:

```bash
mvn clean package
```

GitHub Actions конфигурациясы `.github/workflows/ci.yml` ішінде орналасқан. Ол репозиторийге `push` немесе `pull request` жасалғанда Java 17 ортасында `mvn --batch-mode test` командасын орындайды.

## 12. Негізгі артықшылықтары

- саясат ережелері кодтан бөлек JSON файлында сақталады;
- бірнеше атрибут бірге тексеріледі;
- тыйым ережесі рұқсаттан басым (`deny-overrides`);
- ереже сәйкес келмегенде әдепкіде қол жеткізу берілмейді;
- CLI, GUI және браузерлік интерфейс бар;
- саясатты тексеру логикасы жеке кластарға бөлінген;
- автоматты тестілеу қарастырылған.

## 13. Шектеулер

- веб-сервер әдепкіде тек жергілікті компьютердің `127.0.0.1` адресінде тыңдайды;
- жоба пайдаланушыларды тіркеу, парольмен кіру немесе дерекқор сақтау функцияларын қамтымайды;
- саясат ережелері `policies.json` файлында алдын ала анықталған;
- сертификат қызметі тек демонстрациялық мақсатта жасалған және ресми сертификат бермейді.

## 14. Авторлық жоба

**ABAC Policy Engine** — Java тілінде жасалған оқу жобасы. Жоба ABAC моделінің атрибуттар арқылы қол жеткізуді басқару принципін, саясаттарды JSON форматында сақтау мен бағалауды және веб-интерфейстен тексеруді көрсетуге арналған.
