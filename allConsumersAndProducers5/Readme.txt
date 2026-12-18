allConsumersAndProducers5  |  Ikasan 5.1.0  |  JDK 25

Open this folder as a Maven project in IntelliJ IDEA. Use JDK 25 for the
project and Maven. After import, select Tools > Ikasan Studio > Open Ikasan Studio.
For local services and fixtures, see LOCAL_TEST_ENVIRONMENT.md and
user-flow-tests/README.md.

Run mvn clean verify here to build the application, create the ZIP in
distribution/target/ and run the generated checks and business flow tests.

Studio maintains generated/ and saves the design in generated/src/main/model/model.json.
Edit application code in jar/src/main/java/. Maven compiles the two source trees
into one application JAR. Keep business flow tests in user-flow-tests/.

Shared settings live in config/allConsumersAndProducers5.properties. Local runs also use
jar/src/test/resources/allConsumersAndProducers5-override.properties.
Put private overrides in config/local/local-execution-overrides.properties.
