package com.example.config;

import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

@Configuration
public class ElasticSearchConfiguration extends ElasticsearchConfiguration {

    @Value("${spring.elasticsearch.uris}")
    String[] urls;

    @Value("classpath:es/http_ca.crt")
    Resource certResource;

    @Value("${spring.elasticsearch.username}")
    String username;

    @Value("${spring.elasticsearch.password}")
    String password;

    @Override
    @SneakyThrows
    public ClientConfiguration clientConfiguration() {

        Certificate cert = CertificateFactory.getInstance("X.509")
                .generateCertificate(certResource.getInputStream());

        String keyStorePath = KeyStore.getDefaultType();
        KeyStore keyStore = KeyStore.getInstance(keyStorePath);
        keyStore.load(null, null);
        keyStore.setCertificateEntry("ca", cert);

        String algorithm = TrustManagerFactory.getDefaultAlgorithm();
        TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(algorithm);
        trustManagerFactory.init(keyStore);

        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustManagerFactory.getTrustManagers(), null);

        return ClientConfiguration.builder()
                .connectedTo(urls)
                .usingSsl(sslContext, (h, s) -> true)
                .withBasicAuth(username, password)
                .build();
    }
}
