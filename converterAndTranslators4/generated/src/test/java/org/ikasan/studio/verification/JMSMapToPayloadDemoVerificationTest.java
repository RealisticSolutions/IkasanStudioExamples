package org.ikasan.studio.verification;

import org.junit.Test;

/**
 * Generated structural and interface checks for JMS Map To Payload Demo.
 * Refresh explicitly; no developer completion is required.
 * Add runtime and business scenarios in user-flow-tests; these checks do not establish that coverage.
 */
public class JMSMapToPayloadDemoVerificationTest extends GeneratedVerificationSupport {
    @Test
    public void testFlowFactoryContract() throws Exception {
        assertFactory("org.ikasan.studio.boot.flow.jmsmaptopayloaddemo.JMSMapToPayloadDemo",
                "getJMSMapToPayloadDemo", "org.ikasan.spec.flow.Flow");
    }

    @Test
    public void testComponentContracts() throws Exception {
        // Receive Map Message
        assertFactory("org.ikasan.studio.boot.flow.jmsmaptopayloaddemo.ComponentFactoryJMSMapToPayloadDemo",
                "getReceiveMapMessage", "org.ikasan.spec.component.endpoint.Consumer");
        // Require Map Message
        assertImplementation("org.example.cat4.jmsmaptopayloaddemo.RequireMapMessage", "org.ikasan.spec.component.transformation.Converter");
        // Map Message To Payload
        // Map Message To PayloadDebug
        assertImplementation("org.example.cat4.jmsmaptopayloaddemo.JMSMapToPayloadDemoMapMessageToPayloadDebug", "org.ikasan.spec.component.filter.Filter");
        // Log Restored Payload
        assertFactory("org.ikasan.studio.boot.flow.jmsmaptopayloaddemo.ComponentFactoryJMSMapToPayloadDemo",
                "getLogRestoredPayload", "org.ikasan.spec.component.endpoint.Producer");
    }

}
