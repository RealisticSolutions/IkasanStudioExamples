package org.ikasan.studio.verification;

import org.junit.Test;

/**
 * Generated structural and interface checks for Generic to FTP Flow.
 * Refresh explicitly; no developer completion is required.
 * Add runtime and business scenarios in user-flow-tests; these checks do not establish that coverage.
 */
public class GenericToFTPFlowVerificationTest extends GeneratedVerificationSupport {
    @Test
    public void testFlowFactoryContract() throws Exception {
        assertFactory("org.ikasan.studio.boot.flow.generictoftpflow.GenericToFTPFlow",
                "getGenericToFTPFlow", "org.ikasan.spec.flow.Flow");
    }

    @Test
    public void testComponentContracts() throws Exception {
        // My generic Consumer
        assertImplementation("org.ikasan.studio.demo.cat.generictoftpflow.MyGenericConsumer", "org.ikasan.spec.component.endpoint.Consumer");
        // Gen to ftp converter
        assertImplementation("org.ikasan.studio.demo.cat.generictoftpflow.GenToFtpCnverter", "org.ikasan.spec.component.transformation.Converter");
        // my FTP Producer
        assertFactory("org.ikasan.studio.boot.flow.generictoftpflow.ComponentFactoryGenericToFTPFlow",
                "getMyFTPProducer", "org.ikasan.spec.component.endpoint.Producer");
    }

}
