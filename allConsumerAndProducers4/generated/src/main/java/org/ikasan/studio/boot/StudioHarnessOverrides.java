package org.ikasan.studio.boot;

import org.springframework.core.env.Environment;

import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Generated harness adapter. Enable through Studio; never edit connection values here.
 */
public final class StudioHarnessOverrides {
    private StudioHarnessOverrides() {
    }

    public static boolean isEnabled(String id) {
        String selected = System.getProperty("studio.harness.components", "");
        return Arrays.asList(selected.split(",")).contains(id);
    }

    public static <T> T apply(Environment studioHarnessEnvironment,
                              T endpoint, String id, String kind, boolean consumer) {
        if (!isEnabled(id)) return endpoint;
        try {
            Object configuration = endpoint.getClass().getMethod("getConfiguration").invoke(endpoint);
            String session = System.getProperty("studio.harness.session");
            if (session == null) throw new IllegalStateException("Launch harness overrides through IntelliJ");
            endpoint.getClass().getMethod("setConfiguredResourceId", String.class).invoke(endpoint,
                    "studio-harness-" + session + "-" + id + (consumer ? "-consumer" : "-producer"));
            if (kind.equals("JMS")) {
                studioHarnessSet(configuration, "DestinationJndiName", String.class,
                        studioHarnessEnvironment.getRequiredProperty("studio.harness." + id + ".destination"));
            } else if (kind.equals("Email")) {
                String host = studioHarnessEnvironment.getRequiredProperty("studio.harness.email.host");
                studioHarnessSet(configuration, "MailHost", String.class, host);
                studioHarnessSet(configuration, "MailSmtpHost", String.class, host);
                studioHarnessSet(configuration, "MailSmtpPort", int.class,
                        studioHarnessEnvironment.getRequiredProperty("studio.harness.email.port", Integer.class));
                studioHarnessSet(configuration, "MailTransportProtocol", String.class, "smtp");
                studioHarnessSet(configuration, "User", String.class, null);
                studioHarnessSet(configuration, "MailSmtpUser", String.class, null);
                studioHarnessSet(configuration, "Password", String.class, null);
                // A customer session map can otherwise retain SMTP authentication, TLS or a remote host.
                studioHarnessSet(configuration, "ExtendedMailSessionProperties", Map.class,
                        new HashMap<String, String>());
            } else {
                boolean sftp = kind.equals("SFTP");
                String prefix = sftp ? "studio.test.sftp." : "studio.harness.ftp.";
                studioHarnessSet(configuration, "RemoteHost", String.class, sftp ? "127.0.0.1" :
                        studioHarnessEnvironment.getRequiredProperty(prefix + "host"));
                studioHarnessSet(configuration, "RemotePort", Integer.class, sftp ?
                        Integer.valueOf(System.getProperty(prefix + "port")) :
                        studioHarnessEnvironment.getRequiredProperty(prefix + "port", Integer.class));
                studioHarnessSet(configuration, "Username", String.class, sftp ? "ikasan" :
                        studioHarnessEnvironment.getRequiredProperty(prefix + "username"));
                studioHarnessSet(configuration, "Password", String.class, sftp ?
                        System.getProperty(prefix + "password") : studioHarnessEnvironment.getRequiredProperty(prefix + "password"));
                if (sftp) {
                    studioHarnessSet(configuration, "PrivateKeyFilename", String.class, "");
                    studioHarnessSet(configuration, "PrivateKeyPassphrase", String.class, "");
                    studioHarnessSet(configuration, "KnownHostsFilename", String.class, System.getProperty(prefix + "knownHosts"));
                    studioHarnessSet(configuration, "PreferredKeyExchangeAlgorithm", String.class, null);
                } else {
                    studioHarnessSet(configuration, "PasswordFilePath", String.class, null);
                }
                // Alternate failover must stay on the local harness too.
                for (Method method : configuration.getClass().getMethods()) {
                    if (method.getParameterCount() == 1 && method.getName().startsWith("setAlternate")) {
                        String primary = "get" + method.getName().substring("setAlternate".length());
                        try {
                            Object value = configuration.getClass().getMethod(primary).invoke(configuration);
                            method.invoke(configuration, value);
                        } catch (NoSuchMethodException unused) {
                            // There is no equivalent primary setting to mirror.
                        }
                    }
                }
                String directory = "component-" + id;
                String home = System.getProperty(sftp ? "studio.test.sftp.home" : "studio.harness.ftp.home");
                if (home == null) throw new IllegalStateException("Start the local file harness before launching");
                Files.createDirectories(Path.of(home).resolve(directory));
                studioHarnessSet(configuration, consumer ? "SourceDirectory" : "OutputDirectory", String.class, "/" + directory);
                if (consumer) {
                    for (Method method : configuration.getClass().getMethods()) {
                        if (method.getName().equals("setSourceDirectoryURLFactory") && method.getParameterCount() == 1)
                            method.invoke(configuration, new Object[]{null});
                    }
                    studioHarnessSet(configuration, "MinAge", Long.class, 0L);
                }
            }
            return endpoint;
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot apply " + kind + " harness override for " + id, failure);
        }
    }

    private static void studioHarnessSet(Object configuration, String name, Class<?> type, Object value) throws Exception {
        configuration.getClass().getMethod("set" + name, type).invoke(configuration, value);
    }

}
