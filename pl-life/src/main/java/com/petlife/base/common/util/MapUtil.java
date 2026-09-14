package com.petlife.base.common.util;


import cn.hutool.json.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


@Slf4j
public class MapUtil {

    private static final String API_KEY = "abdcfe7d6a2e02362a01025a94e59fe6";

    /**
     * 获取用户地址的经纬度
     * @param address 用户地址
     * @return 经纬度数组 [经度, 纬度]
     */
    private Double[] getUserCoordinates(String address) throws JsonProcessingException {
        String  response= HttpClientUtil.amapGeocode(address, API_KEY);
        log.info("高德地图api返回结果：{}", response);
        //1.2解析json
        ObjectMapper mapper = new ObjectMapper();
        JSONObject jsonObject = mapper.readValue(response, JSONObject.class);

        // 检查API返回状态
        if (!"1".equals(jsonObject.get("status"))) {
            log.error("高德地图API调用失败：{}", jsonObject.get("info"));
            throw new RuntimeException("地址解析失败：" + jsonObject.get("info"));
        }

        // 获取geocodes数组的第一个元素
        List<?> geocodes = (List<?>) jsonObject.get("geocodes");
        if (geocodes == null || geocodes.isEmpty()) {
            log.error("高德地图API返回无地理编码结果");
            throw new RuntimeException("地址解析失败：未找到对应的地理位置");
        }
        log.info("高德地图API返回结果：{}", geocodes);

        Map<?, ?> firstGeocode = (Map<?, ?>) geocodes.get(0);
        log.info("经纬度字符串：{}", firstGeocode);
        String locationStr = firstGeocode.get("location").toString();
        log.info("经纬度字符串：{}", locationStr);

        // 解析经纬度字符串（格式："经度,纬度"）
        String[] coordinates = locationStr.split(",");
        if (coordinates.length != 2) {
            log.error("经纬度格式错误：{}", locationStr);
            throw new RuntimeException("地址解析失败：经纬度格式错误");
        }
        return new Double[]{Double.parseDouble(coordinates[0]), Double.parseDouble(coordinates[1])};
    }

    /**
     * 根据地址获取经纬度
     * @param address
     * @return 经纬度数组 [经度, 纬度]
     * @throws JsonProcessingException
     */
    public static BigDecimal[] getCoordinatesByAddress(String address) throws JsonProcessingException {
        String  response= HttpClientUtil.amapGeocode(address, API_KEY);
        log.info("高德地图api返回结果：{}", response);
        //1.2解析json
        ObjectMapper mapper = new ObjectMapper();
        JSONObject jsonObject = mapper.readValue(response, JSONObject.class);

        // 检查API返回状态
        if (!"1".equals(jsonObject.get("status"))) {
            log.error("高德地图API调用失败：{}", jsonObject.get("info"));
            throw new RuntimeException("地址解析失败：" + jsonObject.get("info"));
        }

        // 获取geocodes数组的第一个元素
        List<?> geocodes = (List<?>) jsonObject.get("geocodes");
        if (geocodes == null || geocodes.isEmpty()) {
            log.error("高德地图API返回无地理编码结果");
            throw new RuntimeException("地址解析失败：未找到对应的地理位置");
        }
        log.info("高德地图API返回结果：{}", geocodes);

        Map<?, ?> firstGeocode = (Map<?, ?>) geocodes.get(0);
        log.info("经纬度字符串：{}", firstGeocode);
        String locationStr = firstGeocode.get("location").toString();
        log.info("经纬度字符串：{}", locationStr);

        // 解析经纬度字符串（格式："经度,纬度"）
        String[] coordinates = locationStr.split(",");
        if (coordinates.length != 2) {
            log.error("经纬度格式错误：{}", locationStr);
            throw new RuntimeException("地址解析失败：经纬度格式错误");
        }
        return new BigDecimal[]{
                new BigDecimal(coordinates[0].trim()),
                new BigDecimal(coordinates[1].trim())
        };
    }
}
