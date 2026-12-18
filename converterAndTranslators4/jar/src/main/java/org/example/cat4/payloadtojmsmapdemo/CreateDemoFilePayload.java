package org.example.cat4.payloadtojmsmapdemo;

import java.nio.charset.Charset;
import java.util.concurrent.atomic.AtomicLong;
import org.ikasan.filetransfer.Payload;
import org.ikasan.filetransfer.component.DefaultPayload;
import org.ikasan.spec.component.endpoint.Broker;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Creates one fresh payload per Quartz tick; the scheduled consumer stays running between ticks. */
@Component("org.example.cat4.payloadtojmsmapdemo.CreateDemoFilePayload")
public class CreateDemoFilePayload implements Broker<JobExecutionContext, Payload> {
    private static final Logger LOG = LoggerFactory.getLogger(CreateDemoFilePayload.class);
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Payload invoke(JobExecutionContext tick) {
        long number = sequence.incrementAndGet();
        String id = "payload-map-demo-" + number;
        String content = "Payload/Map round trip " + number;
        // Match the two standard converters, which use the runtime default charset for text.
        Payload payload = new DefaultPayload(id, content.getBytes(Charset.defaultCharset()));
        payload.setAttribute("fileName", id + ".txt");
        payload.setAttribute("referencePayload", "studio-map-demo");
        payload.setAttribute("relativePath", "demo");
        LOG.info("PAYLOAD MAP DEMO sending id={} fileName={} content={}",
                id, payload.getAttribute("fileName"), content);
        return payload;
    }
}
