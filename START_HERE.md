# ABAC саясат қозғалтқышы

**Алғашқы қадам.** Windows-та ZIP файлын оң жақпен басып, **Extract All… → Extract** таңда. Ішінен `pom.xml`, `src` және осы файл көрінсе, чатқа **болды** деп жаз. Бірге орындау үшін осында тоқтай аласың.

## Қолда қандай нұсқа бар?

GitHub-тағы бастапқы нұсқа — `6241ba2`. Оның 18 коммиті, екі README файлы, лицензиясы, Maven баптауы және үш Java файлы бар. ZIP сол нұсқаны толықтырады. 09/11 тапсырмасы — коммиттер. 16/11 тапсырмасы — құпия файлдарды тексеру. Бұл жинақта сол жұмыстарды көрсететін материал және UML-ге сай іске қосылатын негізгі код бар. 23/11 криптографиясы мен 30/11 қорғауы келесі кезеңдерге жатады.

## Жылдам демонстрация

VS Code-та **File → Open Folder…** арқылы `pom.xml` тұрған папканы аш. **Terminal → New Terminal** таңда. Java 17 бар болса, ZIP құрамындағы дайын JAR бірден іске қосылады.

```powershell
java -jar dist/abac.jar employee corporate office 10:00 report read
java -jar dist/abac.jar employee personal office 10:00 report read
```

Бірінші жолда қызметкер кеңседе жұмыс құрылғысымен сағат 10:00-де есепті оқи алады. Екінші жолда тек құрылғы өзгерді. Жеке құрылғыға тыйым ережесі сәйкес келіп, нәтиже DENY болады.

## Кодты өзің жинау

`javac -version` және `mvn -v` командалары JDK 17 мен Maven орнатылғанын көрсетеді. Maven-нің бірінші жинауына интернет қажет. Егер PowerShell `mvn` таба алмаса, дайын JAR арқылы демонстрацияны көрсете аласың. Тесттерді өз компьютеріңде жүргізу үшін Apache Maven орнатып, оның `bin` папкасын өз пайдаланушыңның PATH тізіміне қосып, VS Code-ты қайта аш.

```powershell
mvn clean package
java -jar target/abac-policy-engine-0.1.0-SNAPSHOT.jar
```

`src/main/resources/policies.json` файлын өзгерткен соң қайта жинауға болады. Өзгертілген файлды бірден тексеру үшін:

```powershell
java -jar dist/abac.jar --policy src/main/resources/policies.json employee corporate office 10:00 report read
```

## Апайға қай файлды көрсетемін?

| VS Code-та ашатын файл | Айтуға болатын сөйлем |
|---|---|
| `README.md`, 9.2 және 9.3 бөлімдері | «Бір диаграмма кластардың байланысын, екіншісі ереженің ішкі шарттарын көрсетеді». |
| `src/main/resources/policies.json` | «Мына allow-staff-report ережесінде рөл, құрылғы, орын, уақыт, ресурс және әрекет бірге тексеріледі». |
| `src/main/java/kz/abac/model/AccessRequest.java` | «Осында сұраныс атрибуттары сақталады. valid() міндетті мәндер мен уақыттың дұрыстығын қарайды». |
| `src/main/java/kz/abac/loader/PolicyLoader.java` | «parse() JSON мәтінінен Rule объектілерін жасайды. all, any, eq және timeBetween шартқа айналады». |
| `src/main/java/kz/abac/engine/DefaultPolicyEngine.java` | «evaluate() шарттарды тексереді. Бір тыйым сәйкес келсе де DENY шығады. Еш ереже сәйкес келмесе де DENY шығады». |
| `src/main/java/kz/abac/Main.java` | «Мына үш жол экранға шешімді, себебін және сәйкес ережелерді шығарады». |
| `.gitignore` және `docs/SECURITY.md` | «Бұл ереже .env пен жеке кілттерді Git-ке қосудан сақтайды. Бұрын қосылған файлдарды бөлек тексердім». |

## GitHub-қа өзің жібергенде

Архив — файлдардың көшірмесі. Коммит үшін тарихы бар репозиторий қажет. VS Code-та **Ctrl+Shift+P → Git: Clone** таңдап, `https://github.com/Aqerke2011/ABAC_Policy_Engine.git` енгіз. Бұрыннан осы репозиторийдің клоны болса, соны аш. Бастамас бұрын `git status --short --branch`, `git remote -v` командаларымен папканы тексер. Өзге жергілікті түзетулер бар болса немесе GitHub-та жаңа өзгерістер болса, файлдарды көшіру алдында салыстыр. Клонға тек коммит кестесіндегі файлдарды тиісті жолдарымен көшір. ZIP-тегі `dist/` демонстрацияға арналған.

**Басқа аккаунт ашық болса.** Git авторы коммитте көрсетіледі. GitHub аккаунты серверге жіберуге құқық береді. Өз клоныңның терминалында төмендегі үлгідегі аты-жөн мен email орнына өз GitHub профиліңдегі мәліметтерді қой. Email-ды GitHub → Settings → Emails ішіндегі noreply мекенжайынан ала аласың.

```powershell
git config --local user.name "Өз атың"
git config --local user.email "Өз GitHub noreply email мекенжайың"
git config --local --get user.name
git config --local --get user.email
git config --local credential.useHttpPath true
```

Windows-та Git Credential Manager аккаунт таңдауды ашса, осы репозиторийге жазу құқығы бар аккаунтты таңда. Егер дәл Aqerke2011 аккаунтымен кіретін болсаң, осы клонға аккаунт атауын алдын ала көрсете аласың:

```powershell
git remote set-url origin https://Aqerke2011@github.com/Aqerke2011/ABAC_Policy_Engine.git
```

Браузерде **Continue as…** жолындағы логинді тексер. Қажет болса сол аккаунттың браузер профилінде кір. VS Code-тағы басқа жобалардың Git авторына бұл жергілікті командалар әсер етпейді. Коммитке арналған файлдар мен командалар [кестеде](docs/COMMITS.md).
