# Ikasan Studio Examples

Nine Maven projects show how to build, run and test Ikasan flows in the Ikasan Studio IntelliJ IDEA plugin. The examples cover consumers and producers, payload conversion, and routing. Each folder opens as a separate project.

## Choose an example

| Example | Ikasan 3.3.9 · Java 11 | Ikasan 4.1.6 · Java 17 | Ikasan 5.1.0 · Java 25 |
| --- | --- | --- | --- |
| **Consumers and producers** — event generation, scheduled input, local files, FTP, SFTP, JMS, email, logging and a discard sink | [allConsumerAndProducers](allConsumerAndProducers/) | [allConsumerAndProducers4](allConsumerAndProducers4/) | [allConsumersAndProducers5](allConsumersAndProducers5/) |
| **Converters and translators** — create an order, transform it through Java, XML and string representations, and convert payloads to and from JMS map messages | [convertersAndTranslators](convertersAndTranslators/) | [converterAndTranslators4](converterAndTranslators4/) | [converterAndTranslators5](converterAndTranslators5/) |
| **Routes and branches** — split a payload, filter messages and route them to different branches | [routesAndBranches](routesAndBranches/) | [routesAndBranches4](routesAndBranches4/) | [routesAndBranches5](routesAndBranches5/) |

## Open and run in IntelliJ IDEA

1. Install **Ikasan Studio Community** from **Settings → Plugins** and install the JDK for your example. See the [supported IDE and runtime versions](https://github.com/RealisticSolutions/IkasanStudio/blob/main/docs/SupportedVersions.md).
2. Clone or download this repository. In IntelliJ, open the chosen example folder, which contains its own `pom.xml`. If the example was already open before the layout changed, use **Reload All Maven Projects** in the Maven tool window. Let the import finish, then open Studio from the squid icon or **Tools → Ikasan Studio → Open Ikasan Studio**.
3. If Studio offers a bundled meta-pack revision update, review it before applying it and regenerating the project.
4. For a first run, try **Scheduled to Logging Flow** in one of the consumers-and-producers examples. Use **Run** in the canvas **Module** toolbar, wait for startup, and watch the Run console for events. For transport examples, review the local test environment guide and start the relevant harnesses before exercising the flow.

The saved models pin pack revision `0.1.4-SNAPSHOT` for V3.3.9 and V4.1.6, and `1.0.13` for V5.1.0. Newer Studio installations may offer **Adopt Installed Meta-Pack Revision…**. Review that change separately from the project layout. The table lists Ikasan runtime versions.

## Set up SFTP for the consumers-and-producers examples

This applies to **SFTP to JMS** and **JMS to SFTP** in the Ikasan 3, 4 and 5 consumers-and-producers examples. Start the JMS provider configured by the example when exercising either complete flow.

### Use Studio's local SFTP harness

1. In the Studio canvas, right-click an SFTP Consumer or Producer and choose **SFTP test harness…**. Enable the consumer and producer you want to test. Select both if you plan to run both flows locally.
2. Click **Harness Start**, then launch the module with **Run** or **Debug** from the canvas. If the module is already running, stop it and launch it again to apply the selection.
3. Use **Show local test SFTP files** or **Browse remote files…** to find the component's directory. The consumer and producer use separate directories.

Studio supplies the local server's host key and temporary credentials. If startup reports a missing file under `C:\home\hidavi\.ikasan-studio-sftp-test`, the module is still using a saved Linux key path from the Ikasan 3 or 4 example. Check that the failing component is enabled for the local harness and that the harness is running before launch.

### Use your own SFTP server with an SSH key

Use a dedicated test key approved for the server. If your team allows you to generate one and the server and connector support Ed25519, follow the steps for your OS. If the key filename already exists, choose a different filename to preserve the existing key.

#### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force "$HOME/.ssh" | Out-Null
ssh-keygen -t ed25519 -f "$HOME/.ssh/ikasan-studio-sftp-test"
```

In Studio, use absolute paths such as `C:/Users/YOUR_USER/.ssh/ikasan-studio-sftp-test` for the private key and `C:/Users/YOUR_USER/.ssh/known_hosts` for the trusted host entries.

#### Unix (Linux and macOS)

```sh
mkdir -p -m 700 "$HOME/.ssh"
ssh-keygen -t ed25519 -f "$HOME/.ssh/ikasan-studio-sftp-test"
```

In Studio, enter the full paths. On Linux these might be `/home/YOUR_USER/.ssh/ikasan-studio-sftp-test` and `/home/YOUR_USER/.ssh/known_hosts`. On macOS the home directory is typically `/Users/YOUR_USER`.

#### Authorize the key and configure Studio

1. Have the server administrator authorize the `ikasan-studio-sftp-test.pub` public key for your test account and provide the trusted host key entry for your `known_hosts` file. Keep the private key (the file without `.pub`) outside the checkout.
2. In each SFTP component that uses the external server, set the remote host, port, username and directory. Clear the password when using key authentication, then set the private key and known-hosts filenames to the absolute paths above. If the key is encrypted, supply its passphrase using the connector's passphrase setting where supported.
3. Clear the local SFTP harness selection for those components, then relaunch the module. Keep machine-specific paths and credentials out of commits. The example's `LOCAL_TEST_ENVIRONMENT.md` records setup information for developers and assistants. The running module reads the component configuration and any configured runtime overrides.

## Build and test with Maven

From the chosen example folder, use Maven with the required JDK. Confirm the active Java version with `mvn -version`.

```bash
mvn clean verify
```

To run just the application and business flow tests, use the following command.

```bash
mvn -pl user-flow-tests -am test
```

Each example has a `LOCAL_TEST_ENVIRONMENT.md` and a `user-flow-tests/README.md` with details on test services, fixtures, and expectations. Review those settings before running transport tests. Some scenarios need local services or completed fixtures and assertions.

## Where to look in each example

| Path | What it contains |
| --- | --- |
| `ikasan-studio.properties` | Shared Studio configuration. Commit it alongside the model. Local history in `.ikasan-studio/` stays out of Git. |
| `generated/src/main/model/model.json` | Saved Studio module and flow design |
| `generated/src/main/java/` and `generated/src/main/resources/` | Generated application code and configuration |
| `jar/src/` | Developer-owned implementations, resources and tests |
| `jar/pom.xml` | Compiles both source trees into one application JAR |
| `config/<project>.properties` | Settings shared across environments |
| `jar/src/test/resources/<project>-override.properties` | Test defaults for local runs |
| `config/local/` | Private overrides for local runs, ignored by Git |
| `bin/` and `distribution/` | Launcher scripts and Maven packaging. The ZIP is built under `distribution/target/` |
| `user-flow-tests/src/test/` | Business flow tests, fixtures and test configuration |

Open the example root so IntelliJ imports `jar`, `distribution` and `user-flow-tests` together. Studio maintains `generated/` alongside `jar/`. The Ikasan 3 examples use Studio Standalone packaging. The Ikasan 4 and 5 examples use Ikasan Shell. Opening an older checkout preserves its original layout. See the [Studio project layout guide](https://github.com/RealisticSolutions/IkasanStudio/blob/main/docs/ProjectLayout.md).
