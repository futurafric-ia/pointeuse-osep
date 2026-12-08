package com.futurafric.pointeuse;

import com.futurafric.pointeuse.config.LocalHttpsConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;

import static org.assertj.core.api.Assertions.assertThat;

class LocalHttpsConfigTest {

    @Test
    void addsValidHttpsConnectorOnConfiguredPort() {
        LocalHttpsConfig config = new LocalHttpsConfig();
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();

        config.localHttpsConnectorCustomizer(8443).customize(factory);

        assertThat(factory.getAdditionalConnectors()).hasSize(1);
        var connector = factory.getAdditionalConnectors().get(0);
        assertThat(connector.getScheme()).isEqualTo("https");
        assertThat(connector.getPort()).isEqualTo(8443);
        assertThat(connector.getSecure()).isTrue();
    }
}

