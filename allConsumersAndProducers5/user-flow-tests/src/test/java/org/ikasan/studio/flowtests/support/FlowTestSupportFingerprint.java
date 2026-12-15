package org.ikasan.studio.flowtests.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Semantic fingerprint of shared test wiring; no source code, layout or version-only changes. */
public final class FlowTestSupportFingerprint {
    private FlowTestSupportFingerprint() { }

    public static String fingerprint(String model, Set<String> fields) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = wiringModel(mapper.readTree(model), mapper);
        // Legacy serialization omits an empty flow collection; empty modules still have valid wiring.
        if (root != null && root.isObject() && root.hasNonNull("name") && !root.has("flows"))
            ((ObjectNode) root).putArray("flows");
        if (root == null || !root.isObject() || !root.path("flows").isArray())
            throw new IOException("Expected a Studio module model with flows");
        ObjectNode selected = mapper.createObjectNode();
        for (String key : List.of("name", "applicationPackageName"))
            if (root.has(key)) selected.set(key, root.get(key));
        List<String> flows = new ArrayList<>();
        for (JsonNode flow : root.path("flows")) {
            ObjectNode entry = mapper.createObjectNode();
            entry.set("name", flow.path("name"));
            entry.set("consumer", component(flow.path("consumer"), fields, mapper));
            List<String> components = new ArrayList<>();
            for (JsonNode element : flow.path("flowElements"))
                components.add(component(element, fields, mapper).toString());
            Collections.sort(components);
            entry.set("components", mapper.valueToTree(components));
            flows.add(entry.toString());
        }
        Collections.sort(flows);
        selected.set("flows", mapper.valueToTree(flows));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(selected.toString().getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte value : digest) hex.append(String.format("%02x", value & 255));
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }

    /** Read shared test wiring from the native documents without a Studio runtime dependency. */
    private static JsonNode wiringModel(JsonNode root, ObjectMapper mapper) throws IOException {
        if (root == null || !root.has("modelFormat")) return root;
        if (!"ikasan-studio-documents".equals(root.path("modelFormat").asText()) || root.path("formatVersion").asInt() != 1)
            throw new IOException("Unsupported Studio model format; refresh the flow-test support utilities.");
        JsonNode module = root.path("module"), studio = root.path("studio");
        if (!module.path("flows").isArray() || !studio.path("properties").isObject() || !root.path("configuration").isArray())
            throw new IOException("Incomplete Ikasan model documents");
        ObjectNode result = studio.path("properties").deepCopy();
        result.set("name", module.path("name"));
        var flows = result.putArray("flows");
        for (JsonNode flow : module.path("flows")) {
            ObjectNode output = flows.addObject();
            output.set("name", flow.path("name"));
            JsonNode settings = studio.path("flows").path(flow.path("name").asText()).path("components");
            if (flow.path("consumer").isObject()) output.set("consumer", wiringComponent(flow.path("consumer"), settings, root, mapper));
            var elements = output.putArray("flowElements");
            for (JsonNode c : flow.path("flowElements")) {
                if (!c.path("componentName").equals(flow.path("consumer").path("componentName")))
                    elements.add(wiringComponent(c, settings, root, mapper));
            }
        }
        return result;
    }

    private static JsonNode wiringComponent(JsonNode component, JsonNode settings, JsonNode documents, ObjectMapper mapper) throws IOException {
        JsonNode extra = settings.path(component.path("componentName").asText());
        if (!extra.path("properties").isObject()) throw new IOException("Missing Studio component metadata");
        ObjectNode result = extra.path("properties").deepCopy();
        if (extra.path("pendingConfiguration").isObject()) result.setAll((ObjectNode) extra.path("pendingConfiguration"));
        JsonNode identity = variant(documents.path("studio").path("metaPack").asText(), extra.path("component").asText(), mapper);
        for (JsonNode record : documents.path("configuration")) {
            if (component.hasNonNull("configurationId") && component.path("configurationId").equals(record.path("configurationId")))
                for (JsonNode parameter : record.path("parameters")) {
                    String name = parameter.path("name").asText();
                    String property = identity.path("configurationMappings").path(name).asText(name);
                    result.set(property, parameter.path("value"));
                }
        }
        for (String field : List.of("componentName", "componentType", "implementingClass")) result.set(field, component.path(field));
        result.set("implementingClass", identity.path("implementingClass"));
        if (identity.hasNonNull("additionalKey")) result.set("additionalKey", identity.get("additionalKey"));
        if (extra.path("properties").has("requiresStub") && !extra.path("properties").path("requiresStub").asBoolean(true))
            result.set("userImplementedClassName", component.path("implementingClass"));
        return result;
    }

    private static JsonNode component(JsonNode component, Set<String> fields, ObjectMapper mapper) {
        ObjectNode result = mapper.createObjectNode();
        Set<String> keys = new TreeSet<>(fields);
        keys.addAll(List.of("componentName", "componentType", "implementingClass", "additionalKey", "userImplementedClassName"));
        for (String key : keys) {
            JsonNode value = component.get(key);
            if (value != null && !value.isNull() && !(value.isTextual() && value.asText().isBlank()))
                result.set(key, value.isValueNode() ? mapper.getNodeFactory().textNode(value.asText()) : canonical(value, mapper));
        }
        return result;
    }

    private static JsonNode variant(String pack, String key, ObjectMapper mapper) throws IOException {
        if ("Broker".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.spec.component.endpoint.Broker");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Channel Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "ChannelEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Converter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.spec.component.transformation.Converter.Custom");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("DB Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "DBEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Debug Transition".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.studio.ui.component.debug.DebugComponent").put("additionalKey", "DebugTransition");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Default List Splitter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.splitter.DefaultListSplitter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Default Message Filter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.filter.DefaultMessageFilter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Dev Null Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.builder.component.endpoint.DevNullProducerBuilderImpl");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Email Converter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.spec.component.transformation.Converter.Custom").put("additionalKey", "EmailConverter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Email Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "EmailEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Email Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.email.producer.EmailProducer");
            var mappings = identity.putObject("configurationMappings");
            mappings.put("mailHost", "mailhost");
            mappings.put("password", "mailPassword");
            mappings.put("runtimeEnvironment", "mailRuntimeEnvironment");
            mappings.put("subject", "mailSubject");
            mappings.put("mailFrom", "from");
            mappings.put("mailTransportProtocol", "transportProtocol");
            return identity;
        }
        if ("Event Generating Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.consumer.EventGeneratingConsumer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Exception Resolver".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.exceptionResolver.MatchingExceptionResolver");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("FTP Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.quartz.consumer.ScheduledConsumer").put("additionalKey", "FTP Consumer");
            var mappings = identity.putObject("configurationMappings");
            mappings.put("FTPS", "ftps");
            return identity;
        }
        if ("FTP Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "FTPEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("FTP Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.quartz.producer").put("additionalKey", "FTP Producer");
            var mappings = identity.putObject("configurationMappings");
            mappings.put("FTPS", "ftps");
            return identity;
        }
        if ("File Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "FileEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Flow".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Generic Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "").put("additionalKey", "Generic");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Generic Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "GenericEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Generic Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "").put("additionalKey", "Generic");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("JMS Map Message To Payload Converter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.converter.filetransfer.MapMessageToPayloadConverter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("JMS Object Message To Object Converter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.converter.jms.ObjectMessageToObjectConverter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Local File Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.quartz.consumer.ScheduledConsumer").put("additionalKey", "LocalFileConsumer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Logging Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.util.producer.LogProducer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Message Filter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.spec.component.filter.Filter.Custom");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Module".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Multi Recipient Router".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.router.multirecipient.RecipientListRouter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Object To XML String Converter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.converter.xml.ObjectToXMLStringConverter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Payload To Map Converter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.converter.filetransfer.PayloadToMapConverter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Router Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "RouterEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("SFTP Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.quartz.consumer.ScheduledConsumer").put("additionalKey", "SFTP Consumer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("SFTP Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "SFTPEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("SFTP Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.quartz.producer").put("additionalKey", "SFTP Producer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Scheduled Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.quartz.consumer.ScheduledConsumer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Scheduler Endpoint".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "SchedulerEndpoint");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Single Recipient Router".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.spec.component.routing.SingleRecipientRouter");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Splitter".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.splitter.Custom");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Spring JMS Consumer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.jms.spring.consumer.JmsContainerConsumer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Spring JMS Producer".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.component.endpoint.jms.spring.producer.ArjunaJmsTemplateProducer");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        if ("Translator".equals(key)) {
            var identity = mapper.createObjectNode()
                    .put("implementingClass", "org.ikasan.spec.component.transformation.Translator.Custom");
            var mappings = identity.putObject("configurationMappings");
            return identity;
        }
        throw new IOException("Unknown component variant; refresh shared flow-test support.");
    }

    private static JsonNode canonical(JsonNode value, ObjectMapper mapper) {
        if (value.isObject()) {
            ObjectNode sorted = mapper.createObjectNode();
            Set<String> names = new TreeSet<>();
            value.fieldNames().forEachRemaining(names::add);
            for (String name : names) sorted.set(name, canonical(value.get(name), mapper));
            return sorted;
        }
        if (value.isArray()) {
            var array = mapper.createArrayNode();
            for (JsonNode item : value) array.add(canonical(item, mapper));
            return array;
        }
        return value;
    }

    /** Check the saved model before opening Spring or connecting to any test service. */
    public static void verify(String expected, Set<String> fields) throws IOException {
        java.nio.file.Path directory = java.nio.file.Path.of("").toAbsolutePath();
        while (directory != null) {
            java.nio.file.Path model = directory.resolve("generated/src/main/model/model.json");
            if (java.nio.file.Files.isRegularFile(model)) {
                String actual = fingerprint(java.nio.file.Files.readString(model), fields);
                if (!expected.equals(actual)) throw new IllegalStateException(
                        "Generated flow-test wiring is out of date. Regenerate application code and rebuild generated resources. "
                        + "Business test names and expected results remain developer-owned. "
                        + "For migration comparisons, retain this failure evidence before regenerating.");
                return;
            }
            directory = directory.getParent();
        }
        throw new IOException("Cannot check shared flow-test support: generated/src/main/model/model.json was not found. "
                + "Run the test from the project root or user-flow-tests directory.");
    }
}
