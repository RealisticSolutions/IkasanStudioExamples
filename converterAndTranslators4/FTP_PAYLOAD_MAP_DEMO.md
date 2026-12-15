# FTP source for the Payload / Map demo

This replaces the timer source in the existing Payload To JMS Map Demo with a real FTP consumer:

Read Demo Files (FTP) → Payload To Map → Send Map Message

JMS Map To Payload Demo remains unchanged. FTP emits org.ikasan.filetransfer.Payload directly;
the local file consumer emits List<File> and would need extra conversion.

## Apply and run

1. In Studio, choose **Tools → Ikasan Studio → Review Latest AI Proposal**, or import
   ai-proposals/payload-map-ftp-consumer.studio-proposal.json. Review/apply when prompted.
   This replaces Every Five Seconds and removes Create File Payload from the flow, while
   retaining its unused developer-owned implementation. Wait for generation and Maven import.
2. Right-click Read Demo Files or its endpoint: **Start Test FTP Server**, then
   **Show Test FTP Server Details**. Confirm the actual settings before Run module.
   The proposal uses the local harness catalogue defaults: loopback, port 2121, default
   harness account and directory /. Different server details require matching consumer settings.
3. Use **Run module**. Both demo flows retain AUTOMATIC startup and should remain running.
   The original email flow retains its separate SMTP prerequisite.
4. Upload demo-input/payload-map-demo-1.txt into the FTP root. Polling is every five seconds,
   minAge is zero for this local demo, and only payload-map-demo-*.txt is selected.
   For gradual uploads, upload under .upload and rename to .txt once complete.
5. Observe the restored DefaultPayload in the Run log, containing "Payload/Map round trip 1".
   Successful input remains on the server as payload-map-demo-1.txt.done, so it is not consumed
   repeatedly. The FTP-generated payload ID is preserved separately from the filename.
6. Upload demo-input/payload-map-demo-2.txt later, without restarting either flow, and observe
   the second restored payload. Both flows should stay running between inputs.

The JMS consumer retains autoContentConversion=false and the message-kind guard. The reverse
converter retains idAttributeName=id. Both stock converters use the runtime default charset.

## Verification and test update

Studio's ModelProposal pipeline validated this proposal. An isolated Studio-rendered copy
compiled against Ikasan 4.1.6 and passed two tests: real FTP → Payload → Map → JMS MapMessage
→ Payload delivery, plus rejection of an unexpected JMS TextMessage. The delivery test checked
two separately published files, preserved content/ID/filename/metadata, idle readiness, later
delivery, .done archiving and explicit teardown with normal application shutdown.

PayloadMapRoundTripDemoTest has now been updated to the tested FTP version with the developer's
approval. The previous timer-based test is backed up under demo-input/ as
PayloadMapRoundTripDemoTest.timer-20261025-140017.java.backup. The proposed version remains there for reference.
Apply the FTP proposal in Studio before running this test against the project.

After Studio generation and Maven import, run PayloadMapRoundTripDemoTest in IntelliJ or:

```sh
mvn -Dtest=PayloadMapRoundTripDemoTest -Dsurefire.failIfNoSpecifiedTests=false test
```

The test uses isolated FTP/JMS servers, a random HTTP port and an in-memory database. Test-only
MANUAL startup does not change the saved application's AUTOMATIC setting. Live IDE Run module
verification remains pending until the proposal is applied and the FTP harness is started.
