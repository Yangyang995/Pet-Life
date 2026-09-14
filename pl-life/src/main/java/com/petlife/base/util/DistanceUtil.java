package com.petlife.base.util;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * 距离计算工具类
 * 提供经纬度距离计算功能
 */
@Slf4j
public class DistanceUtil {

    // 地球半径（单位：米）
    private static final double EARTH_RADIUS = 6371000.0; // 6371公里

    /**
     * 使用Haversine公式计算两个经纬度之间的距离（单位：米）
     * 
     * @param lat1 第一个点的纬度
     * @param lng1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lng2 第二个点的经度
     * @return 距离（米）
     */
    public static double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        // 将角度转换为弧度
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double radLng1 = Math.toRadians(lng1);
        double radLng2 = Math.toRadians(lng2);

        // 计算差值
        double deltaLat = radLat2 - radLat1;
        double deltaLng = radLng2 - radLng1;

        // Haversine公式
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
                   Math.cos(radLat1) * Math.cos(radLat2) *
                   Math.sin(deltaLng / 2) * Math.sin(deltaLng / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS * c;
    }

    /**
     * 使用Haversine公式计算两个经纬度之间的距离（BigDecimal版本）
     */
    public static BigDecimal calculateDistance(BigDecimal lat1, BigDecimal lng1, 
                                               BigDecimal lat2, BigDecimal lng2) {
        if (lat1 == null || lng1 == null || lat2 == null || lng2 == null) {
            return BigDecimal.ZERO;
        }
        
        double distance = calculateDistance(
            lat1.doubleValue(), lng1.doubleValue(),
            lat2.doubleValue(), lng2.doubleValue()
        );
        
        return BigDecimal.valueOf(distance);
    }

    /**
     * 计算距离并返回指定单位的数值
     * 
     * @param lat1 纬度1
     * @param lng1 经度1
     * @param lat2 纬度2
     * @param lng2 经度2
     * @param unit 单位：m(米), km(公里), mile(英里)
     * @return 距离值
     */
    public static double calculateDistance(double lat1, double lng1, 
                                          double lat2, double lng2, String unit) {
        double distanceMeters = calculateDistance(lat1, lng1, lat2, lng2);
        
        switch (unit.toLowerCase()) {
            case "km":
                return distanceMeters / 1000.0;
            case "mile":
                return distanceMeters / 1609.344; // 1英里 = 1609.344米
            case "m":
            default:
                return distanceMeters;
        }
    }

    /**
     * 计算距离并返回格式化字符串
     */
    public static String getFormattedDistance(double lat1, double lng1, 
                                             double lat2, double lng2) {
        double distance = calculateDistance(lat1, lng1, lat2, lng2);
        
        if (distance < 1000) {
            return String.format("%.0f米", distance);
        } else {
            return String.format("%.2f公里", distance / 1000.0);
        }
    }

    /**
     * 检查两个点是否在指定距离范围内
     * 
     * @param lat1 纬度1
     * @param lng1 经度1
     * @param lat2 纬度2
     * @param lng2 经度2
     * @param maxDistance 最大距离（米）
     * @return 是否在范围内
     */
    public static boolean isWithinDistance(double lat1, double lng1, 
                                          double lat2, double lng2, double maxDistance) {
        double distance = calculateDistance(lat1, lng1, lat2, lng2);
        return distance <= maxDistance;
    }

    /**
     * 计算边界框（用于附近搜索优化）
     * 
     * @param lat 中心点纬度
     * @param lng 中心点经度
     * @param distance 距离（米）
     * @return [minLat, maxLat, minLng, maxLng]
     */
    public static double[] calculateBoundingBox(double lat, double lng, double distance) {
        // 1度纬度约等于111公里
        double deltaLat = distance / 111000.0;
        
        // 1度经度随纬度变化
        double deltaLng = distance / (111000.0 * Math.cos(Math.toRadians(lat)));
        
        return new double[]{
            lat - deltaLat, // minLat
            lat + deltaLat, // maxLat
            lng - deltaLng, // minLng
            lng + deltaLng  // maxLng
        };
    }

    /**
     * Vincenty公式（更精确，但计算量更大）
     * 适用于需要高精度的场景
     */
    public static double calculateDistanceVincenty(double lat1, double lng1, 
                                                   double lat2, double lng2) {
        // WGS84椭球参数
        final double a = 6378137.0; // 长半轴
        final double b = 6356752.314245; // 短半轴
        final double f = 1.0 / 298.257223563; // 扁率

        double L = Math.toRadians(lng2 - lng1);
        double U1 = Math.atan((1 - f) * Math.tan(Math.toRadians(lat1)));
        double U2 = Math.atan((1 - f) * Math.tan(Math.toRadians(lat2)));
        
        double sinU1 = Math.sin(U1), cosU1 = Math.cos(U1);
        double sinU2 = Math.sin(U2), cosU2 = Math.cos(U2);

        double lambda = L;
        double lambdaP;
        int iterLimit = 100;
        
        double sinLambda, cosLambda, sinSigma, cosSigma, sigma, sinAlpha, cosSqAlpha, cos2SigmaM;
        
        do {
            sinLambda = Math.sin(lambda);
            cosLambda = Math.cos(lambda);
            sinSigma = Math.sqrt((cosU2 * sinLambda) * (cosU2 * sinLambda) +
                                (cosU1 * sinU2 - sinU1 * cosU2 * cosLambda) * 
                                (cosU1 * sinU2 - sinU1 * cosU2 * cosLambda));
            
            if (sinSigma == 0) return 0; // 重合点
            
            cosSigma = sinU1 * sinU2 + cosU1 * cosU2 * cosLambda;
            sigma = Math.atan2(sinSigma, cosSigma);
            sinAlpha = cosU1 * cosU2 * sinLambda / sinSigma;
            cosSqAlpha = 1 - sinAlpha * sinAlpha;
            cos2SigmaM = cosSigma - 2 * sinU1 * sinU2 / cosSqAlpha;
            
            if (Double.isNaN(cos2SigmaM)) cos2SigmaM = 0; // 赤道线
            
            double C = f / 16 * cosSqAlpha * (4 + f * (4 - 3 * cosSqAlpha));
            lambdaP = lambda;
            lambda = L + (1 - C) * f * sinAlpha * 
                     (sigma + C * sinSigma * 
                     (cos2SigmaM + C * cosSigma * (-1 + 2 * cos2SigmaM * cos2SigmaM)));
        } while (Math.abs(lambda - lambdaP) > 1e-12 && --iterLimit > 0);

        if (iterLimit == 0) {
            log.warn("Vincenty公式计算未收敛，使用Haversine公式");
            return calculateDistance(lat1, lng1, lat2, lng2);
        }

        double uSq = cosSqAlpha * (a * a - b * b) / (b * b);
        double A = 1 + uSq / 16384 * (4096 + uSq * (-768 + uSq * (320 - 175 * uSq)));
        double B = uSq / 1024 * (256 + uSq * (-128 + uSq * (74 - 47 * uSq)));
        
        double deltaSigma = B * sinSigma * (cos2SigmaM + B / 4 * 
                          (cosSigma * (-1 + 2 * cos2SigmaM * cos2SigmaM) - 
                           B / 6 * cos2SigmaM * (-3 + 4 * sinSigma * sinSigma) * 
                           (-3 + 4 * cos2SigmaM * cos2SigmaM)));

        return b * A * (sigma - deltaSigma);
    }

    /**
     * 测试方法
     */
    public static void main(String[] args) {
        // 示例：北京天安门 (39.909604, 116.397228) 到上海外滩 (31.230416, 121.473701)
        double beijingLat = 39.909604;
        double beijingLng = 116.397228;
        double shanghaiLat = 31.230416;
        double shanghaiLng = 121.473701;

        double distanceHaversine = calculateDistance(beijingLat, beijingLng, shanghaiLat, shanghaiLng);
        double distanceVincenty = calculateDistanceVincenty(beijingLat, beijingLng, shanghaiLat, shanghaiLng);

        System.out.println("北京到上海距离：");
        System.out.println("Haversine公式: " + String.format("%.2f", distanceHaversine / 1000) + " 公里");
        System.out.println("Vincenty公式: " + String.format("%.2f", distanceVincenty / 1000) + " 公里");
        System.out.println("格式化显示: " + getFormattedDistance(beijingLat, beijingLng, shanghaiLat, shanghaiLng));
        
        // 附近搜索示例
        double[] bbox = calculateBoundingBox(beijingLat, beijingLng, 5000); // 5公里范围
        System.out.println("\n5公里边界框：");
        System.out.println("纬度范围: [" + bbox[0] + ", " + bbox[1] + "]");
        System.out.println("经度范围: [" + bbox[2] + ", " + bbox[3] + "]");
    }
}