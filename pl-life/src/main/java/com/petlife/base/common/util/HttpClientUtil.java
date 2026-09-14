package com.petlife.base.common.util;


import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;



@Slf4j
public class HttpClientUtil {

    // 默认超时配置（单位：毫秒）
    private static final int DEFAULT_CONNECT_TIMEOUT = 5000;
    private static final int DEFAULT_SOCKET_TIMEOUT = 10000;
    private static final int DEFAULT_CONNECTION_REQUEST_TIMEOUT = 2000;


    public static String get(String url) {
        return get(url, null, null);
    }


    public static String get(String url, Map<String, String> params) {
        return get(url, params, null);
    }


    public static String get(String url, Map<String, String> params, Map<String, String> headers) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;

        try {
            // 构建URI
            URIBuilder uriBuilder = new URIBuilder(url);
            if (params != null) {
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    uriBuilder.addParameter(entry.getKey(), entry.getValue());
                }
            }
            URI uri = uriBuilder.build();

            // 创建GET请求
            HttpGet httpGet = new HttpGet(uri);

            // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpGet.addHeader(entry.getKey(), entry.getValue());
                }
            }

            // 设置超时配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(DEFAULT_CONNECT_TIMEOUT)
                    .setSocketTimeout(DEFAULT_SOCKET_TIMEOUT)
                    .setConnectionRequestTimeout(DEFAULT_CONNECTION_REQUEST_TIMEOUT)
                    .build();
            httpGet.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpGet);

            // 处理响应
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                HttpEntity entity = response.getEntity();
                return EntityUtils.toString(entity, StandardCharsets.UTF_8);
            } else {
                log.error("GET请求失败，状态码：{}，URL：{}", response.getStatusLine().getStatusCode(), url);
                throw new RuntimeException("HTTP请求失败，状态码：" + response.getStatusLine().getStatusCode());
            }

        } catch (Exception e) {
            log.error("GET请求异常，URL：{}", url, e);
            throw new RuntimeException("HTTP请求异常：" + e.getMessage(), e);
        } finally {
            closeResources(httpClient, response);
        }
    }


    public static String postForm(String url, Map<String, String> params) {
        return postForm(url, params, null);
    }



    public static String postForm(String url, Map<String, String> params, Map<String, String> headers) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;

        try {
            HttpPost httpPost = new HttpPost(url);

            // 设置表单参数
            if (params != null && !params.isEmpty()) {
                List<NameValuePair> paramList = new ArrayList<>();
                for (Map.Entry<String, String> entry : params.entrySet()) {
                    paramList.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
                httpPost.setEntity(new UrlEncodedFormEntity(paramList, StandardCharsets.UTF_8));
            }

            // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPost.addHeader(entry.getKey(), entry.getValue());
                }
            }

            // 设置超时配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(DEFAULT_CONNECT_TIMEOUT)
                    .setSocketTimeout(DEFAULT_SOCKET_TIMEOUT)
                    .setConnectionRequestTimeout(DEFAULT_CONNECTION_REQUEST_TIMEOUT)
                    .build();
            httpPost.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpPost);

            // 处理响应
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                HttpEntity entity = response.getEntity();
                return EntityUtils.toString(entity, StandardCharsets.UTF_8);
            } else {
                log.error("POST表单请求失败，状态码：{}，URL：{}", response.getStatusLine().getStatusCode(), url);
                throw new RuntimeException("HTTP请求失败，状态码：" + response.getStatusLine().getStatusCode());
            }

        } catch (Exception e) {
            log.error("POST表单请求异常，URL：{}", url, e);
            throw new RuntimeException("HTTP请求异常：" + e.getMessage(), e);
        } finally {
            closeResources(httpClient, response);
        }
    }



    public static String postJson(String url, String json) {
        return postJson(url, json, null);
    }




    public static String postJson(String url, String json, Map<String, String> headers) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;

        try {
            HttpPost httpPost = new HttpPost(url);

            // 设置JSON请求体
            if (json != null) {
                StringEntity stringEntity = new StringEntity(json, ContentType.APPLICATION_JSON);
                httpPost.setEntity(stringEntity);
            }

            // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPost.addHeader(entry.getKey(), entry.getValue());
                }
            } else {
                // 默认设置JSON内容类型
                httpPost.setHeader("Content-Type", "application/json;charset=UTF-8");
            }

            // 设置超时配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(DEFAULT_CONNECT_TIMEOUT)
                    .setSocketTimeout(DEFAULT_SOCKET_TIMEOUT)
                    .setConnectionRequestTimeout(DEFAULT_CONNECTION_REQUEST_TIMEOUT)
                    .build();
            httpPost.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpPost);

            // 处理响应
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                HttpEntity entity = response.getEntity();
                return EntityUtils.toString(entity, StandardCharsets.UTF_8);
            } else {
                log.error("POST JSON请求失败，状态码：{}，URL：{}", response.getStatusLine().getStatusCode(), url);
                throw new RuntimeException("HTTP请求失败，状态码：" + response.getStatusLine().getStatusCode());
            }

        } catch (Exception e) {
            log.error("POST JSON请求异常，URL：{}", url, e);
            throw new RuntimeException("HTTP请求异常：" + e.getMessage(), e);
        } finally {
            closeResources(httpClient, response);
        }
    }



    public static String putJson(String url, String json) {
        return putJson(url, json, null);
    }



    public static String putJson(String url, String json, Map<String, String> headers) {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        CloseableHttpResponse response = null;

        try {
            HttpPut httpPut = new HttpPut(url);

            // 设置JSON请求体
            if (json != null) {
                StringEntity stringEntity = new StringEntity(json, ContentType.APPLICATION_JSON);
                httpPut.setEntity(stringEntity);
            }

            // 设置请求头
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    httpPut.addHeader(entry.getKey(), entry.getValue());
                }
            } else {
                // 默认设置JSON内容类型
                httpPut.setHeader("Content-Type", "application/json;charset=UTF-8");
            }

            // 设置超时配置
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(DEFAULT_CONNECT_TIMEOUT)
                    .setSocketTimeout(DEFAULT_SOCKET_TIMEOUT)
                    .setConnectionRequestTimeout(DEFAULT_CONNECTION_REQUEST_TIMEOUT)
                    .build();
            httpPut.setConfig(requestConfig);

            // 执行请求
            response = httpClient.execute(httpPut);

            // 处理响应
            if (response.getStatusLine().getStatusCode() == HttpStatus.SC_OK) {
                HttpEntity entity = response.getEntity();
                return EntityUtils.toString(entity, StandardCharsets.UTF_8);
            } else {
                log.error("PUT JSON请求失败，状态码：{}，URL：{}", response.getStatusLine().getStatusCode(), url);
                throw new RuntimeException("HTTP请求失败，状态码：" + response.getStatusLine().getStatusCode());
            }

        } catch (Exception e) {
            log.error("PUT JSON请求异常，URL：{}", url, e);
            throw new RuntimeException("HTTP请求异常：" + e.getMessage(), e);
        } finally {
            closeResources(httpClient, response);
        }
    }



    private static void closeResources(CloseableHttpClient httpClient, CloseableHttpResponse response) {
        try {
            if (response != null) {
                response.close();
            }
            if (httpClient != null) {
                httpClient.close();
            }
        } catch (IOException e) {
            log.error("关闭HTTP资源异常", e);
        }
    }



    public static String amapGeocode(String address, String key) {
        return amapGeocode(address, key, null);
    }



    public static String amapGeocode(String address, String key, String city) {
        Map<String, String> params = new java.util.HashMap<>();
        params.put("key", key);
        params.put("address", address);
        if (city != null && !city.trim().isEmpty()) {
            params.put("city", city);
        }
        params.put("output", "JSON");

        return get("https://restapi.amap.com/v3/geocode/geo", params);
    }




    public static String amapRegeocode(String location, String key) {
        Map<String, String> params = new java.util.HashMap<>();
        params.put("key", key);
        params.put("location", location);
        params.put("output", "JSON");
        params.put("extensions", "base");

        return get("https://restapi.amap.com/v3/geocode/regeo", params);
    }




    public static String amapDrivingRoute(String origin, String destination, String key) {
        Map<String, String> params = new java.util.HashMap<>();
        params.put("key", key);
        params.put("origin", origin);
        params.put("destination", destination);
        params.put("output", "JSON");
        params.put("strategy", "0"); // 0：速度优先

        return get("https://restapi.amap.com/v3/direction/driving", params);
    }




    public static String amapIpLocation(String ip, String key) {
        Map<String, String> params = new java.util.HashMap<>();
        params.put("key", key);
        params.put("ip", ip);
        params.put("output", "JSON");

        return get("https://restapi.amap.com/v3/ip", params);
    }
}
