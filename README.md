# Workshop Registration System – EX3 Spring Evolution

## Project structure

```
root                  aggregator + top parent (this folder)
|-- core              aggregator + parent of the implementation modules
|   |-- model-impl    Person, Instructor, Student, Workshop and Team (plain objects, not beans)
|   `-- logic-impl    the Spring configuration, the facade, the managers, the repository and the bridge
`-- app               workshop-cli: Main, log4j2.xml, students.csv -> workshop-cli.jar
lib                   the API jars and the tester we received (not on Maven Central)
```

All versions are properties in the root pom and managed there in `dependencyManagement` /
`pluginManagement`. The child poms never write a version.

## Spring

The objects of the system are created and connected by the Spring container (Spring core only,
without Spring Boot). The classes of logic-impl, under `patmal.workshops.student.impl`:

```
WorkshopSystemFactory                   the bridge: create() starts a new container and returns its WorkshopSystem
config.WorkshopSystemConfig             @Configuration: scans logic and repository, loads application.properties
logic.WorkshopSystemImpl                the facade: no rules and no data, it passes every call to a manager
logic.*Manager, logic.PersonValidator   the rules, the logging and the building of the objects
repository.WorkshopRepository           the only place that stores and finds data, and hands out the ids
repository.InMemoryWorkshopRepository   its implementation, with maps
```

The facade, the managers and the repository are beans (`@Component`, `@Repository`). Each one gets
what it needs as parameters of its `@Autowired` constructor, and the managers know only the
`WorkshopRepository` interface. None of them is created with `new`.

`Main` starts the container with `AnnotationConfigApplicationContext` and closes it at the end with
try-with-resources. Code that does not know Spring, like the tester, calls
`WorkshopSystemFactory.create()` instead: every call starts a new container, so every system it
returns is empty and independent of the others.

## Settings

The limits of the system are in `core/logic-impl/src/main/resources/application.properties`:

| Setting | Value | Meaning |
|---|---|---|
| `team.min-students` | 1 | the smallest team |
| `team.max-students` | 3 | the biggest team |
| `instructor.max-students` | 5 | the students of one instructor, counted over all their workshops |

`TeamManager` gets them with `@Value` and checks them in a `@PostConstruct` method. When they do not
make sense (they must keep 0 < min <= max <= instructor max) the container does not start. In addition,
a team can register only to a workshop that already has an instructor; this is a fixed rule.

A setting can be changed without touching any file, with a JVM system property:

```bash
java -Dteam.max-students=2 -jar app/target/workshop-cli.jar
java -Dteam.max-students=2 -cp "lib/workshop-tester-3.0.jar:app/target/workshop-cli.jar" patmal.workshops.main.Main
```

The first command logs `a team has 1 to 2 students`. In the second, the tester builds its reference
data with a team of 3 students, and the team is rejected: `A team must have 1 to 2 students, but this
one has 3`.

This works because `@Value` does not read the properties file itself. It asks Spring's `Environment`,
which looks for the key in a list of property sources, in order. The JVM system properties are the
first source in that list, and `@PropertySource` adds `application.properties` at the end, so a system
property with the same name wins.

## One-time setup: install the API jars

The API jars and the tester are not on Maven Central, so they have to be installed into the
local repository (`~/.m2`) once on every computer. Run these commands from the root folder:

```bash
mvn install:install-file -Dfile=lib/model-2.0.jar -DgroupId=patmal.workshops -DartifactId=model -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=lib/logic-2.0.jar -DgroupId=patmal.workshops -DartifactId=logic -Dversion=2.0 -Dpackaging=jar -DgeneratePom=true
mvn install:install-file -Dfile=lib/workshop-tester-3.0.jar -DgroupId=patmal.workshops -DartifactId=workshop-tester -Dversion=3.0 -Dpackaging=jar -DgeneratePom=true
```

In PowerShell put every `-D...` argument in quotes, for example `"-Dfile=lib/model-2.0.jar"`.

`-DgeneratePom=true` is needed because each jar contains a pom of its own whose parent
(`patmal.workshops:workshops-aggregator`) does not exist anywhere. Without the flag Maven installs
that pom and warns that it is invalid. With the flag it writes a simple pom with exactly the
coordinates above. Such a pom has no dependencies, so every module that uses the `logic` API
lists `model` as well.

## Build

```bash
mvn clean install
```

This builds all the modules in the right order and creates `app/target/workshop-cli.jar`.
In the `verify` phase the build runs the tester against the implementation, and a failing tester
fails the build. To build without it: `mvn clean install -Dexec.skip`.

## Run

```bash
java -jar app/target/workshop-cli.jar
```

The application creates demo data and writes `instructors.json`, `students.json` and `teams.json`
to the current folder. The students are read from `students.csv` inside the jar, or from another
CSV file given as an argument:

```bash
java -jar app/target/workshop-cli.jar my-students.csv
```

The log shows every bean that Spring creates, the settings that were read and, when the container
closes, how many students, teams and workshops were in the system (a `@PreDestroy` method of the
repository).

The log level of our classes is `info` and can be changed, for example
`java -Dworkshop.log.level=warn -jar app/target/workshop-cli.jar`. Spring's messages about the beans
are at `debug` level; hide them with `-Dspring.log.level=info`.

## Run the tester by hand

```bash
java -cp "lib/workshop-tester-3.0.jar:app/target/workshop-cli.jar" patmal.workshops.main.Main
```

(On Windows use `;` instead of `:`.) The expected result is `RESULT: ALL OK`.

## Libraries

| Library | Module | Scope | Used for |
|---|---|---|---|
| spring-context 6.2.19 | logic-impl, app | compile | the Spring container and its annotations |
| jakarta.annotation-api 2.1.1 | logic-impl | compile | `@PostConstruct` and `@PreDestroy` |
| log4j-api 2.26.1 | logic-impl, app | compile | logging calls in the code |
| log4j-core 2.26.1 | app | runtime | the logging implementation, needed only when the application runs |
| commons-validator 1.11.0 | logic-impl | compile | e-mail validation (`EmailValidator`) |
| jackson-databind 2.23.0 | logic-impl | compile | JSON export |
| commons-csv 1.14.1 | logic-impl | compile | CSV import |
| workshop-tester 3.0 | app | test | runs in the build, so it is not packed into the jar |

Spring, Log4j and Jackson versions come from their BOMs (`spring-framework-bom`, `log4j-bom`,
`jackson-bom`), imported in the root pom. Spring 6.2.19 is the latest 6.x release, and
jakarta.annotation-api 2.1.1 belongs to Jakarta EE 10, which Spring 6 is built for. I chose Log4j 2 because it does not need SLF4J, and Jackson because it is the most
widely used JSON library. commons-validator and commons-csv were recommended in the exercise.
All of them are stable releases from Maven Central.

The uber jar is built with `maven-shade-plugin`, which also sets the main class and
`Multi-Release: true` in the manifest (Log4j has classes for newer Java versions). Every Spring jar
has its own `spring.handlers`, `spring.schemas`, `spring.tooling` and `spring/aot.factories` in
`META-INF`, for XML configuration, IDE tools and ahead-of-time compilation. We use none of them, so
they are left out of the uber jar.

## Transitive dependencies

Output of `mvn dependency:tree` for logic-impl (without our own modules and the API jars):

```
+- org.springframework:spring-context:jar:6.2.19:compile
|  +- org.springframework:spring-aop:jar:6.2.19:compile
|  +- org.springframework:spring-beans:jar:6.2.19:compile
|  +- org.springframework:spring-core:jar:6.2.19:compile
|  |  \- org.springframework:spring-jcl:jar:6.2.19:compile
|  +- org.springframework:spring-expression:jar:6.2.19:compile
|  \- io.micrometer:micrometer-observation:jar:1.15.12:compile
|     \- io.micrometer:micrometer-commons:jar:1.15.12:compile
+- jakarta.annotation:jakarta.annotation-api:jar:2.1.1:compile
+- org.apache.logging.log4j:log4j-api:jar:2.26.1:compile
+- commons-validator:commons-validator:jar:1.11.0:compile
|  +- commons-beanutils:commons-beanutils:jar:1.11.0:compile
|  +- commons-digester:commons-digester:jar:2.1:compile
|  \- commons-collections:commons-collections:jar:3.2.2:compile
+- com.fasterxml.jackson.core:jackson-databind:jar:2.23.0:compile
|  +- com.fasterxml.jackson.core:jackson-annotations:jar:2.23:compile
|  \- com.fasterxml.jackson.core:jackson-core:jar:2.23.0:compile
\- org.apache.commons:commons-csv:jar:1.14.1:compile
   +- commons-io:commons-io:jar:2.20.0:compile
   \- commons-codec:commons-codec:jar:1.19.0:compile
```

- spring-beans (the bean factory and the dependency injection), spring-core (basic utilities such as
  resources and type conversion), spring-aop (proxies), spring-expression (the Spring Expression
  Language) and micrometer-observation (metrics, if a monitoring system is added; not used here) were
  brought by spring-context.
- spring-jcl was brought by spring-core. It is Spring's version of the Commons Logging API, and it
  sends the messages to Log4j. commons-validator brings the original commons-logging, which has the
  same classes, so it is excluded in the logic-impl pom.
- commons-beanutils, commons-digester and commons-collections were brought by commons-validator
  (they are used by its form validation part, not by `EmailValidator`).
- jackson-core (the streaming parser/generator) and jackson-annotations were brought by
  jackson-databind.
- commons-io and commons-codec were brought by commons-csv.
