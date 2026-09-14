package com.petlife.base.common.util;

import org.locationtech.spatial4j.context.SpatialContext;
import org.locationtech.spatial4j.shape.Point;
import org.springframework.stereotype.Component;


@Component
public class SpatialDistanceUtil {

    private final SpatialContext spatialContext = SpatialContext.GEO;
    /**
     * 计算两点间距离（单位：公里）
     * @param lat1 点1纬度
     * @param lng1 点1经度
     * @param lat2 点2纬度
     * @param lng2 点2经度
     * @return 距离（公里）
     */
    public double calculateDistance(double lat1, double lng1, double lat2, double lng2) {

        Point point1 = spatialContext.getShapeFactory().pointLatLon(lat1, lng1);
        Point point2 = spatialContext.getShapeFactory().pointLatLon(lat2, lng2);

        // 计算两点间距离，Spatial4j的calcDistance返回的是度量单位，需要乘以地球半径转换为公里
        // 地球平均半径约为6371公里
        return spatialContext.calcDistance(point1, point2)* 6371;
    }
    public String getDistance(double lat1, double lng1, double lat2, double lng2) {
        double distance = calculateDistance(lat1, lng1, lat2, lng2);
        // 小于1公里，单位：米
        if(distance<1){
            return String.format("%.2f", distance*1000)+"米";
        }
        return String.format("%.2f", distance)+"公里";
    }



}