package com.lite.framework.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

/**
 * IP 归属地查询工具（调用 ip9.com.cn 免费接口）
 */
public class IpAddressUtils {

    private static final Logger log = LoggerFactory.getLogger(IpAddressUtils.class);

    private static final String QUERY_URL = "https://ip9.com.cn/get?ip=";

    private static final RestTemplate REST_TEMPLATE = new RestTemplate();

    /**
     * 查询 IP 归属地
     * @return 成功返回 "省份 城市"，失败返回 ""
     */
    public static String getRealAddressByIP(String ip) {
        if (ip == null || ip.isEmpty() || isInternalIp(ip)) {
            return "内网";
        }
        try {
            String result = REST_TEMPLATE.getForObject(QUERY_URL + ip, String.class);
            if (result == null) return "";
            JSONObject json = JSON.parseObject(result);
            Integer code = json.getInteger("ret");
            if (code != null && code == 200) {
                JSONObject data = json.getJSONObject("data");
                if (data != null) {
                    String province = data.getString("prov");
                    String city = data.getString("city");
                    if (province != null && city != null) {
                        return province + " " + city;
                    }
                    return data.getString("location") != null ? data.getString("location") : "";
                }
            }
        } catch (Exception e) {
            log.warn("IP归属地查询失败: {}", e.getMessage());
        }
        return "";
    }

    private static boolean isInternalIp(String ip) {
        return ip.equals("127.0.0.1") || ip.equals("0:0:0:0:0:0:0:1")
                || ip.startsWith("192.168.") || ip.startsWith("10.")
                || ip.startsWith("172.16.") || ip.startsWith("172.17.")
                || ip.startsWith("172.18.") || ip.startsWith("172.19.")
                || ip.startsWith("172.20.") || ip.startsWith("172.21.")
                || ip.startsWith("172.22.") || ip.startsWith("172.23.")
                || ip.startsWith("172.24.") || ip.startsWith("172.25.")
                || ip.startsWith("172.26.") || ip.startsWith("172.27.")
                || ip.startsWith("172.28.") || ip.startsWith("172.29.")
                || ip.startsWith("172.30.") || ip.startsWith("172.31.");
    }
}
