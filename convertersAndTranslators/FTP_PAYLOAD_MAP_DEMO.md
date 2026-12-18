# FTP / JMS payload-map demo

The Studio proposal in ai-proposals/payload-map-round-trip.studio-proposal.json has been applied
and the project regenerated. The two original flows and their tests are retained.

## New flows

- **Payload To JMS Map Demo:** Read Demo Files (FTP) → Payload To Map → Send Map Message.
- **JMS Map To Payload Demo:** Receive Map Message → Require Map Message → Map Message To Payload → Log Restored Payload.

This project uses Ikasan 3.3.9 and javax.jms. Its dedicated JMS queue is
studio.payload.map.demo.v3. FTP supplies a genuine file-transfer Payload; Spring JMS turns
the resulting Java Map into a real JMS MapMessage. The receiver keeps autoContentConversion=false
and uses idAttributeName=id, preserving the original Payload ID separately from its filename.
Both new flows retain AUTOMATIC startup.

## Run the demo

Start Studio's Test FTP Server from the FTP consumer/endpoint, then use Show Test FTP Server
Details and confirm the consumer matches the actual address, account and root directory.
The proposal uses the catalogue's local FTP harness defaults. Use the normal Run module action.
The original email flow still needs its existing SMTP setup.

Upload demo-input/payload-map-demo-first.txt into the FTP root. Only payload-map-demo-*.txt
is selected, polling every five seconds with minAge=0 for the demo. Successful input remains
as .txt.done and cannot match the input pattern again. For gradual uploads, use .upload and
rename to .txt when complete. Observe the restored DefaultPayload content in the Run log.
Upload payload-map-demo-second.txt later without restarting either flow. Both flows should
stay running in Console (the module-local Blue Console) between inputs.
Use separate FTP server roots/endpoints if running several copies of this demo simultaneously.

## Tests

The new developer-owned tests are:

- PayloadToJMSMapDemoFlowTest: real FTP input, conversion and JMS producer; compares content
  and filename as Maps while ignoring the variable FTP ID in a comparison copy.
- JMSMapToPayloadDemoFlowTest: sends actual JMS MapMessages with content/id/fileName entries
  using sendMap, then compares the restored Payload content.

Run from IntelliJ, or from the project root using the appropriate 17 (Java 11 target):

```sh
mvn -pl user-flow-tests -am -Dtest=PayloadToJMSMapDemoFlowTest,JMSMapToPayloadDemoFlowTest -Dsurefire.failIfNoSpecifiedTests=false test
```

These tests use isolated local fixtures and leave saved module settings unchanged.
In user-flow-tests, module-test.properties directs the FTP flow's output to a
separate test queue so the receiving test reads only the messages it supplies. Unrelated
SMTP/SFTP test servers are disabled only for these scenarios. Existing helper logic was preserved;
missing sendMap support and the two component fingerprint entries were added with backups in
demo-input/. The message-kind guard lives in jar/src/main/java/.

## Verification

The proposal passed Studio's current validation pipeline and applied successfully. An isolated
Studio-rendered application passed four checks: both per-flow scenarios, the full real FTP/JMS
round trip with two separately published files, and rejection of a wrong JMS message kind.
The round-trip check verified payload metadata, .done archiving, idle readiness, later delivery
without restart, explicit teardown and normal context shutdown. Verification used Java 17 (Java 11 target).

Both new per-flow tests also passed against the actual Studio-generated project (two tests, no failures).
The IDE's normal Run module interaction with its manually started FTP harness still needs a
manual check; the automated runs use isolated fixture servers rather than the IDE harness.
