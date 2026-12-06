# ABAC Policy Engine

**Жоба тақырыбы:** №14 — ABAC саясат қозғалтқышы  
**Бағдарламалау тілі:** Java 17  
**Жоба түрі:** Ақпараттық қауіпсіздік және қол жеткізуді басқару

## 1. Жоба туралы

ABAC (Attribute-Based Access Control) — атрибуттарға негізделген қол жеткізуді басқару моделі. Жүйе пайдаланушының рөлін, құрылғысын, орналасқан жерін, уақытын, ресурсын және әрекетін тексеріп, `PERMIT` немесе `DENY` шешімін қабылдайды.

Бұл жоба JSON форматында сақталған саясаттарды оқитын Java консольдік бағдарламасынан және сол қозғалтқышты пайдаланатын Swing интерфейсінен тұрады. Интерфейсте мемлекеттік қызметтің оқу демонстрациясы ретінде анықтама беру сценарийі көрсетіледі.

Бұл ресми мемлекеттік жүйе емес. `CERT-...` нөмірі бар анықтама тек демонстрация үшін жасалады.

## 2. Жобаның мақсаты

- ABAC моделінің жұмыс принципін көрсету;
- саясаттарды JSON файлынан оқу;
- атрибуттар бойынша қол жеткізуді тексеру;
- `PERMIT` және `DENY` шешімдерін шығару;
- тыйым салынған жағдайларда қауіпсіз әдепкі шешім қолдану;
- анықтама беру қызметінің интерфейсін көрсету;
- JUnit 5 арқылы автоматты тесттер орындау.

## 3. ABAC атрибуттары

| Атрибут | Мағынасы | Мысал |
|---|---|---|
| `role` | Пайдаланушы рөлі | `employee`, `admin`, `teacher` |
| `device` | Қолданылатын құрылғы | `corporate`, `personal` |
| `location` | Орналасқан жер | `office`, `public` |
| `time` | Сұраныс уақыты | `10:00` |
| `resource` | Қорғалатын ресурс | `report`, `document`, `certificate` |
| `action` | Орындалатын әрекет | `read`, `write`, `issue` |

## 4. Жұмыс істеу принципі

1. `policies.json` файлынан ережелер оқылады.
2. Пайдаланушы сұранысы алты атрибутпен құрылады.
3. `PolicyLoader` JSON құрылымын және оның мәндерін тексереді.
4. `DefaultPolicyEngine` барлық сәйкес ережелерді бағалайды.
5. Сәйкес келген `DENY` ережесі болса, тыйым басым болады.
6. Рұқсат ережесі болмаса, қауіпсіз әдепкі шешім — `DENY`.
7. Рұқсат етілген сұранысқа `PERMIT` беріледі.

Саясат алгоритмі: `deny-overrides`.

## 5. Саясат мысалдары

Негізгі саясаттар [src/main/resources/policies.json](src/main/resources/policies.json) файлында орналасқан.

- `deny-personal` — жеке құрылғыдан бас тартады;
- `deny-public` — қоғамдық жерден бас тартады;
- `allow-staff-report` — қызметкерге немесе әкімшіге есепті оқуға рұқсат береді;
- `allow-admin-write` — әкімшіге есепке жазуға рұқсат береді;
- `allow-staff-certificate` — қызметкерге немесе әкімшіге анықтама беруге рұқсат береді;
- `allow-teacher-document` — README мысалы бойынша мұғалімге құжатты оқуға рұқсат береді.

README-дегі бастапқы мысал да жұмыс істейді:

```text
role: teacher
device: corporate
location: office
time: 10:00
resource: document
action: read

Decision: PERMIT
```

## 6. Қолданылатын технологиялар

| Технология | Қолданылуы |
|---|---|
| Java 17 | Негізгі бағдарламалау тілі |
| Maven | Жинау және тәуелділіктерді басқару |
| Jackson | JSON саясаттарын оқу |
| JUnit 5 | Автоматты тестілеу |
| Swing | Desktop интерфейсі |
| GitHub Actions | Maven тесттерін CI арқылы іске қосу |

JCA және криптография бұл оқу нұсқасында қолданылмайды.

## 7. Негізгі құрылым

```text
ABAC_Policy_Engine/
├── src/main/java/kz/abac/
│   ├── Main.java
│   ├── condition/
│   │   ├── Condition.java
│   │   ├── All.java
│   │   ├── Any.java
│   │   ├── Equal.java
│   │   └── TimeRange.java
│   ├── model/
│   ├── engine/
│   ├── loader/
│   ├── certificate/
│   │   ├── CertificateService.java
│   │   └── CertificateResult.java
│   └── ui/
│       └── CertificateWindow.java
├── src/main/resources/policies.json
├── src/test/java/kz/abac/
├── .github/workflows/ci.yml
├── docs/
├── run-gui.bat
├── run-gui.ps1
├── pom.xml
└── .gitignore
```

## 8. Негізгі кластар

### `AccessRequest`

Сұраныстың алты атрибутын сақтайды. `valid()` міндетті мәндерді және `HH:mm` уақыт форматын тексереді.

### `PolicyLoader`

JSON саясатын оқиды. Белгісіз операторларды, атрибуттарды, қайталанған ID-лерді, қайталанған JSON кілттерін және қате уақыттарды қабылдамайды.

### `PolicyEngine` және `DefaultPolicyEngine`

`PolicyEngine` — саясатты тексеруге арналған интерфейс. `DefaultPolicyEngine` осы интерфейсті іске асырып, `PERMIT` немесе `DENY` шешімін қайтарады.

### `All`, `Any`, `Equal`, `TimeRange`

Бұл кластар шарттарды тексереді. `All` барлық ішкі шарттарды, `Any` кемінде бір ішкі шартты, `Equal` атрибут теңдігін, ал `TimeRange` уақыт аралығын тексереді.

### `CertificateService`

ABAC қозғалтқышын анықтама беру мысалымен байланыстырады. Саясат рұқсат берсе, оқу мақсатындағы `CERT-...` нөмірін жасайды.

## 9. Қолданылатын жобалау тәсілдері

- Strategy тәсілі — `PolicyEngine` интерфейсі және `DefaultPolicyEngine` іске асыруы;
- Composite тәсілі — `All` және `Any` шарттар ағашы;
- fail-safe default — рұқсат табылмаса, автоматты түрде `DENY`;
- immutable records — модель объектілерін өзгермейтін түрде сақтау.

Factory Method, Chain of Responsibility, Builder, Singleton және криптография бұл нұсқада жеке іске асырылған компоненттер ретінде қолданылмайды.

## 10. Іске қосу

Жобаның ішкі папкасына өтіңіз:

```powershell
cd "C:\Users\ZACKLAYR\Downloads\Aqerke_ABAC_09-16\ABAC_Policy_Engine"
```

### Интерфейсті дайын JAR арқылы іске қосу

```powershell
java -jar ".\dist\abac.jar" --gui
```

### Maven арқылы жинау және іске қосу

```powershell
mvn clean package
java -jar ".\target\abac-policy-engine-0.1.0-SNAPSHOT.jar" --gui
```

Windows-та [run-gui.bat](run-gui.bat) файлын екі рет басуға немесе мына команданы орындауға болады:

```powershell
.\run-gui.bat
```

## 11. Интерфейс демонстрациясы

Интерфейсте мына мәндерді енгізіңіз:

| Өріс | Мән |
|---|---|
| ФИО заявителя | `Иванов Иван Иванович` |
| Роль сотрудника | `employee` |
| Устройство | `corporate` |
| Местоположение | `office` |
| Время HH:mm | `10:00` |
| Тип справки | `Справка о доходах` |

**Проверить доступ и выдать справку** батырмасын басыңыз.

Күтілетін нәтиже:

```text
Решение ABAC: PERMIT
Причина: MATCHED_PERMIT
Правила: [allow-staff-certificate]
Номер справки: CERT-XXXXXXXX
```

`Устройство` мәнін `personal` деп өзгертсеңіз:

```text
Решение ABAC: DENY
Причина: EXPLICIT_DENY
Правила: [deny-personal]
```

## 12. Консольдік режим

```powershell
java -jar ".\dist\abac.jar" employee corporate office 10:00 report read
```

Нәтиже:

```text
Decision: PERMIT
Reason:   MATCHED_PERMIT
Rules:    [allow-staff-report]
```

README мысалын тексеру:

```powershell
java -jar ".\dist\abac.jar" teacher corporate office 10:00 document read
```

Нәтиже:

```text
Decision: PERMIT
Reason:   MATCHED_PERMIT
Rules:    [allow-teacher-document]
```

## 13. Тестілеу

```powershell
mvn test
```

Күтілетін нәтиже:

```text
Tests run: 33, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Тесттер қозғалтқышты, JSON саясаттарын, консольдік режимді, анықтама сервисін және README мысалының жұмысын тексереді.

## 14. Қауіпсіздік

- қате сұранысқа автоматты түрде рұқсат берілмейді;
- белгісіз атрибут пен оператор қабылданбайды;
- саясаттағы қайталанған ID тексеріледі;
- жеке құрылғы мен қоғамдық орынға тыйым салынған;
- `deny-overrides` қағидасы қолданылады;
- парольдер, API кілттері және токендер жобаға енгізілмейді;
- `.gitignore` құпия және жинақ файлдарын қорғауға көмектеседі;
- анықтама нөмірі оқу мақсатында ғана жасалады.

## 15. Қорытынды

ABAC Policy Engine — JSON саясаттары арқылы қол жеткізуді тексеретін Java 17 жобасы. Ол консольдік режимді, Swing интерфейсін және анықтама беру демонстрациясын қолдайды. Жүйе рөл, құрылғы, орналасқан жер, уақыт, ресурс және әрекет атрибуттарын тексеріп, қауіпсіздік саясатына сәйкес `PERMIT` немесе `DENY` шешімін шығарады.

**Жоба тақырыбы:** №14 — ABAC саясат қозғалтқышы  
**Орындаушы:** Реймқұл Ақерке
