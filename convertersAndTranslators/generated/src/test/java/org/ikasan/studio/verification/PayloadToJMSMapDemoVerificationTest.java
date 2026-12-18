package org.ikasan.studio.verification;

import org.junit.Test;

/**
 * Generated structural and interface checks for Payload To JMS Map Demo.
 * Refresh explicitly; no developer completion is required.
 * Add runtime and business scenarios in user-flow-tests; these checks do not establish that coverage.
 */
public class PayloadToJMSMapDemoVerificationTest extends GeneratedVerificationSupport {
    @Test
    public void testFlowFactoryContract() throws Exception {
        assertFactory("org.ikasan.studio.boot.flow.payloadtojmsmapdemo.PayloadToJMSMapDemo",
                "getPayloadToJMSMapDemo", "org.ikasan.spec.flow.Flow");
    }

    @Test
    public void testComponentContracts() throws Exception {
        // Read Demo Files
        assertFactory("org.ikasan.studio.boot.flow.payloadtojmsmapdemo.ComponentFactoryPayloadToJMSMapDemo",
                "getReadDemoFiles", "org.ikasan.spec.component.endpoint.Consumer");
        // Payload To Map
        // Send Map Message
        assertFactory("org.ikasan.studio.boot.flow.payloadtojmsmapdemo.ComponentFactoryPayloadToJMSMapDemo",
                "getSendMapMessage", "org.ikasan.spec.component.endpoint.Producer");
    }

}
