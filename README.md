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

## Set up SFTP for the consumers-and-producers examples

This applies to **SFTP to JMS** and **JMS to SFTP** in the Ikasan 3, 4 and 5 consumers-and-producers examples. Start the JMS provider configured by the example when exercising either complete flow.

### Use Studio's local SFTP harness

1. In the Studio canvas, right-click an SFTP Consumer or Producer and choose **SFTP test harness…**. Enable the consumer and producer you want to test. Select both if you plan to run both flows locally.
2. Click **Harness Start**, then launch the module with **Run** or **Debug** from the canvas. If the module is already running, stop it and launch it again to apply the selection.
3. Use **Show local test SFTP files** or **Browse remote files…** to find the component's directory. The consumer and producer use separate directories.

Studio supplies the local server's host key and temporary credentials. If startup reports a missing file under `C:\home\hidavi\.ikasan-studio-sftp-test`, the module is still using a saved Linux key path from the Ikasan 3 or 4 example. Check that the failing component is enabled for the local harness and that the harness is running before launch.

### Use your own SFTP server with an SSH key

1. Use a dedicated test key approved for the server. If your team allows you to generate one and the server and connector support Ed25519, run this in Windows PowerShell. Choose a different filename if this one already exists.

   ```powershell
   New-Item -ItemType Directory -Force "$HOME/.ssh" | Out-Null
   ssh-keygen -t ed25519 -f "$HOME/.ssh/ikasan-studio-sftp-test"
   ```

2. Have the server administrator authorize the `.pub` file for your test account and provide the trusted host key entry for your `known_hosts` file. Keep the private key (the file without `.pub`) outside the checkout.
3. In the SFTP component's Studio properties, set the remote host, port, username and directory. Clear the password when using key authentication, and set the private key and known-hosts filenames to absolute paths readable by the module. On Windows use paths such as `C:/Users/YOUR_USER/.ssh/ikasan-studio-sftp-test` and `C:/Users/YOUR_USER/.ssh/known_hosts`. If the key is encrypted, supply its passphrase using the connector's passphrase setting where supported.
4. Leave the local SFTP harness selection cleared for that component and launch the module again. Keep machine-specific paths and credentials out of commits. The example's `LOCAL_TEST_ENVIRONMENT.md` records setup information for developers and assistants. The running module reads the component configuration and any configured runtime overrides.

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
