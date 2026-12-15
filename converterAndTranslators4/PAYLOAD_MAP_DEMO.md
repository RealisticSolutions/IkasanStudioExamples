# Payload / JMS MapMessage round-trip demo

The two flows are prepared in [the Studio proposal](ai-proposals/payload-map-round-trip.studio-proposal.json).
The saved model and existing generated application have not been changed yet.

## Apply and run

1. Launch the updated plugin from feature/payload-to-map-converter (commits c265d96d and ec5d3052), and open this project.
2. Choose **Tools → Ikasan Studio → Import AI Proposal into Ikasan Studio…** and select the proposal. Review/apply if requested and wait for generation and Maven import.
3. Use **Run module**. Both new flows retain AUTOMATIC startup. They use the existing embedded broker and a dedicated queue, studio.payload.map.demo. No FTP/SMTP setup is needed for this new path; the existing email flow retains its SMTP prerequisite.

If Studio reports a stale proposal, request a fresh proposal against the current model; do not change its digest manually.

## What to show

**Payload To JMS Map Demo**

Every Five Seconds → Create File Payload → Payload To Map → Send Map Message

The scheduled consumer stays running between ticks. The new broker creates one Payload per tick, with content, ID, filename, referencePayload and relativePath. The standard PayloadToMapConverter produces a Java Map; Spring JMS transports it as a real JMS MapMessage.

**JMS Map To Payload Demo**

Receive Map Message → Require Map Message → Map Message To Payload → Log Restored Payload

The consumer keeps autoContentConversion=false. Require Map Message checks the message kind and fails clearly for an unexpected kind. The standard MapMessageToPayloadConverter restores the Payload. Its idAttributeName is explicitly id, rather than its default fileName, to preserve the original ID.

In Console (the module-local Blue Console), both new flows should remain running. Every five seconds, the Run log should show the source and restored payload:

```text
PAYLOAD MAP DEMO sending id=payload-map-demo-1 fileName=payload-map-demo-1.txt content=Payload/Map round trip 1
payload=DefaultPayload [id = [payload-map-demo-1], ... content = [Payload/Map round trip 1], ...]
```

Later ticks increment the suffix without restarting either flow. The test also checks filename, referencePayload and relativePath, which DefaultPayload.toString does not print. Both stock converters use the runtime default charset for text.

## Test after applying

Run PayloadMapRoundTripDemoTest in IntelliJ, or from the project root:

```sh
mvn -Dtest=PayloadMapRoundTripDemoTest -Dsurefire.failIfNoSpecifiedTests=false test
```

The test uses the real generated factories and flows, an isolated embedded broker, an in-memory database and a random HTTP port. It starts the two new flows, verifies first delivery, an idle interval, later delivery and explicit teardown. A second test rejects a JMS TextMessage. Test-only MANUAL startup does not change the saved application's AUTOMATIC setting.

The older shared flow-test support predates the new converter variants. Before running the existing tests against the extended model, use Studio's flow-test generation dialog to regenerate shared support with its normal backup/review, preserving existing business test scenarios. The new dedicated round-trip test does not replace or depend on that support.

## Evidence

Studio's current ModelProposal pipeline validated the proposal. An isolated Studio-rendered copy compiled against Ikasan 4.1.6 and passed both tests, including real JMS transport, preserved content/ID/filename/metadata, deliveries five seconds apart, running states between deliveries and normal application-context shutdown.

Application to the live canvas and the IDE's normal Run module check remain pending until Studio opens with the updated plugin. The two existing flows and their implementations are preserved.
