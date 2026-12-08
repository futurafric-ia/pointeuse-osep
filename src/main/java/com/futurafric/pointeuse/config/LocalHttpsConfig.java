package com.futurafric.pointeuse.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.Connector;
import org.apache.coyote.http11.Http11NioProtocol;
import org.apache.tomcat.util.net.SSLHostConfig;
import org.apache.tomcat.util.net.SSLHostConfigCertificate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.security.KeyStore;

/**
 * Ajoute un connecteur HTTPS secondaire (port 8443 par défaut) pour tester en local
 * les terminaux ZKTeco SenseFace 3A qui imposent TLS/HTTPS, tout en conservant HTTP (8080) pour Swagger.
 * En production derrière Nginx, désactiver via APP_LOCAL_HTTPS_ENABLED=false.
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.local-https.enabled", havingValue = "true")
public class LocalHttpsConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> localHttpsConnectorCustomizer(
            @Value("${app.local-https.port:8443}") int httpsPort) {
        return factory -> factory.addAdditionalConnectors(createHttpsConnector(httpsPort));
    }

    private Connector createHttpsConnector(int httpsPort) {
        try {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            try (InputStream is = new ClassPathResource("local-https.p12").getInputStream()) {
                keyStore.load(is, "changeit".toCharArray());
            }

            Connector connector = new Connector(Http11NioProtocol.class.getName());
            connector.setScheme("https");
            connector.setSecure(true);
            connector.setPort(httpsPort);

            Http11NioProtocol protocol = (Http11NioProtocol) connector.getProtocolHandler();
            protocol.setSSLEnabled(true);

            SSLHostConfig sslHostConfig = new SSLHostConfig();
            sslHostConfig.setProtocols("TLSv1.2+TLSv1.3");

            SSLHostConfigCertificate cert = new SSLHostConfigCertificate(
                    sslHostConfig, SSLHostConfigCertificate.Type.RSA);
            cert.setCertificateKeystore(keyStore);
            cert.setCertificateKeystorePassword("changeit");
            cert.setCertificateKeyPassword("changeit");
            cert.setCertificateKeyAlias("pointeuse-local");

            sslHostConfig.addCertificate(cert);
            protocol.addSslHostConfig(sslHostConfig);

            log.info("Connecteur HTTPS local activé sur le port {} (HTTP conservé sur le port principal)", httpsPort);
            return connector;
        } catch (Exception ex) {
            throw new IllegalStateException("Impossible d'initialiser le connecteur HTTPS local", ex);
        }
    }
}

