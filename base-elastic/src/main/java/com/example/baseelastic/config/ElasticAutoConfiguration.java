package com.example.baseelastic.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.example.baseelastic.service.ElasticIndexService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(ElasticProperties.class)
public class ElasticAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestClient restClient(ElasticProperties properties) {
        List<HttpHost> hosts = properties.getUris().stream()
            .map(uri -> {
                URI parsed = URI.create(uri);
                return new HttpHost(parsed.getHost(), parsed.getPort(), parsed.getScheme());
            }).toList();
        RestClientBuilder builder = RestClient.builder(hosts.toArray(new HttpHost[0]));
        builder.setRequestConfigCallback(config -> config
            .setConnectTimeout(properties.getConnectTimeoutMs())
            .setSocketTimeout(properties.getSocketTimeoutMs()));
        if (properties.getUsername() != null && !properties.getUsername().isBlank()) {
            builder.setHttpClientConfigCallback(clientBuilder -> clientBuilder
                .setDefaultCredentialsProvider(ElasticClientFactory.credentials(
                    properties.getUsername(), properties.getPassword())));
        }
        return builder.build();
    }

    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchTransport elasticsearchTransport(RestClient client, ObjectMapper mapper) {
        return new RestClientTransport(client, new JacksonJsonpMapper(mapper));
    }

    @Bean
    @ConditionalOnMissingBean
    public ElasticsearchClient elasticsearchClient(ElasticsearchTransport transport) {
        return new ElasticsearchClient(transport);
    }

    @Bean
    @ConditionalOnMissingBean
    public ElasticIndexService elasticIndexService(ElasticsearchClient client, ElasticProperties properties,
                                                   ObjectMapper mapper) {
        return new ElasticIndexService(client, properties, mapper);
    }
}
