# Ikasan Studio Examples

Nine Maven projects show how to build, run and test Ikasan flows in the Ikasan Studio IntelliJ IDEA plugin. The examples cover consumers and producers, payload conversion, and routing. Each folder opens as a separate project.

## Choose an example

| Example | Ikasan 3.3.9 · Java 11 | Ikasan 4.1.6 · Java 17 | Ikasan 5.1.0 · Java 25 |
| --- | --- | --- | --- |
| **Consumers and producers** — event generation, scheduled input, local files, FTP, SFTP, JMS, email, logging and a discard sink | [allConsumerAndProducers](allConsumerAndProducers/) | [allConsumerAndProducers4](allConsumerAndProducers4/) | [allConsumersAndProducers5](allConsumersAndProducers5/) |
| **Converters and translators** — create an order, transform it through Java, XML and string representations, and convert payloads to and from JMS map messages | [convertersAndTranslators](convertersAndTranslators/) | [converterAndTranslators4](converterAndTranslators4/) | [converterAndTranslators5](converterAndTranslators5/)¹ |
| **Routes and branches** — split a payload, filter messages and route them to different branches | [routesAndBranches](routesAndBranches/) | [routesAndBranches4](routesAndBranches4/) | [routesAndBranches5](routesAndBranches5/) |

¹ The saved `converterAndTranslators5` model targets Ikasan 5.1.0, but its root POM still declares Ikasan 5.0.1-SNAPSHOT and Java 26. Align its Maven build with the model before using it as a 5.1.0 example. For a 5.1.0 starting point with matching model and POM versions, use [routesAndBranches5](routesAndBranches5/).

## Open and run in IntelliJ IDEA

1. Install **Ikasan Studio Community** from **Settings → Plugins** and install the JDK for your example. See the [supported IDE and runtime versions](https://github.com/RealisticSolutions/IkasanStudio/blob/main/docs/SupportedVersions.md).
2. Clone or download this repository. In IntelliJ, open the chosen example folder, which contains its own `pom.xml`. Let Maven import finish, then open Studio from the squid icon or **Tools → Ikasan Studio → Open Ikasan Studio**.
3. If Studio offers a bundled meta-pack revision update, review it before applying it and regenerating the project.
4. For a first run, try **Scheduled to Logging Flow** in one of the consumers-and-producers examples. Use **Run** in the canvas **Module** toolbar, wait for startup, and watch the Run console for events. For transport examples, review the local test environment guide and start the relevant harnesses before exercising the flow.

The saved models use bundled pack revisions `0.1.4-SNAPSHOT` for V3.3.9 and V4.1.6, and `1.0.13` for V5.1.0. The revisions identify the Studio packs. The Ikasan runtime versions are listed in the table.

## Build and test with Maven

From the chosen example folder, use Maven with the required JDK. Confirm the active Java version with `mvn -version`.

```bash
mvn clean verify
```

To run the business flow-test module and its prerequisites:

```bash
mvn -pl user-flow-tests -am test
```

Each example has a `LOCAL_TEST_ENVIRONMENT.md` and a `user-flow-tests/README.md` with details on test services, fixtures, and expectations. Review those settings before running transport tests. Some scenarios need local services or completed fixtures and assertions.

## Where to look in each example

| Path | What it contains |
| --- | --- |
| `generated/src/main/model/model.json` | Saved Studio module and flow design |
| `generated/src/main/java/` and `generated/src/main/resources/` | Generated application code and configuration |
| `user/src/` | Developer-owned implementations and resources |
| `user-flow-tests/src/test/` | Business flow tests, fixtures and test configuration |

These examples use the root-level application layout. For new projects with a `jar/` application reactor and a `distribution/` module, see the [Studio project layout guide](https://github.com/RealisticSolutions/IkasanStudio/blob/main/docs/ProjectLayout.md).
