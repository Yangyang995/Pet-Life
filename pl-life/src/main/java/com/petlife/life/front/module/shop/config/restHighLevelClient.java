package com.petlife.life.front.module.shop.config;


/**
 * <p>
 * restHighLevelClient   <br>
 * 配置 ES 连接并创建客户端  <br>
 * ES 配置类，用于配置和初始化 Elasticsearch 客户端。
 * </p>
 *
 * @author han
 * @since 2025/11/19
 */
/*
 * Elasticsearch 客户端配置类
 * 提供高性能、可配置的 RestHighLevelClient
 */
/*@Configuration
public class restHighLevelClient {
    @Value("${elasticsearch.hosts:localhost:9200}")
    private String hosts;

    @Value("${elasticsearch.connection-timeout:5000}")
    private int connectionTimeout;

    @Value("${elasticsearch.socket-timeout:30000}")
    private int socketTimeout;

    @Bean(destroyMethod = "close")
    public RestHighLevelClient restHighLevelClient() {
        // 解析主机地址
        String[] hostArray = hosts.split(",");
        HttpHost[] httpHosts = new HttpHost[hostArray.length];

        for (int i = 0; i < hostArray.length; i++) {
            String host = hostArray[i].trim();
            String[] parts = host.split(":");
            String hostname = parts[0];
            int port = parts.length > 1 ? Integer.parseInt(parts[1]) : 9200;
            httpHosts[i] = new HttpHost(hostname, port, "http");
        }

        // 配置 RestClientBuilder
        RestClientBuilder builder = RestClient.builder(httpHosts)
                .setRequestConfigCallback(requestConfigBuilder -> requestConfigBuilder
                        .setConnectTimeout(connectionTimeout)
                        .setSocketTimeout(socketTimeout));

        return new RestHighLevelClient(builder);
    }

}*/

