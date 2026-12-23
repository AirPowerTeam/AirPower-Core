package cn.hamm.airpower.core.http;

import cn.hamm.airpower.core.StringUtil;

/**
 * <h2>User-Agent 解析工具</h2>
 *
 * @author Hamm.cn
 * @apiNote 从请求头 User-Agent 解析设备类型与操作系统，无法识别时统一返回 {@code Unknown}
 */
public final class UserAgentUtil {
    /** 无法识别时的占位值 */
    public static final String UNKNOWN = "Unknown";

    private UserAgentUtil() {
    }

    /**
     * 解析设备类型
     *
     * @param userAgent User-Agent 请求头
     * @return 设备类型（Desktop / Mobile / Tablet / Unknown）
     */
    public static String getDevice(String userAgent) {
        if (!StringUtil.hasText(userAgent)) {
            return UNKNOWN;
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("ipad") || ua.contains("tablet")) {
            return "Tablet";
        }
        if (ua.contains("mobile") || ua.contains("iphone") || ua.contains("ipod")) {
            return "Mobile";
        }
        if (ua.contains("android")) {
            return "Tablet";
        }
        if (ua.contains("windows") || ua.contains("macintosh") || ua.contains("mac os x") || ua.contains("linux")) {
            return "Desktop";
        }
        return UNKNOWN;
    }

    /**
     * 解析操作系统
     *
     * @param userAgent User-Agent 请求头
     * @return 操作系统（Windows / macOS / Linux / Android / iOS / Unknown）
     */
    public static String getOs(String userAgent) {
        if (!StringUtil.hasText(userAgent)) {
            return UNKNOWN;
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("windows")) {
            return "Windows";
        }
        if (ua.contains("android")) {
            return "Android";
        }
        if (ua.contains("iphone") || ua.contains("ipad") || ua.contains("ipod")) {
            return "iOS";
        }
        if (ua.contains("mac os x") || ua.contains("macintosh")) {
            return "macOS";
        }
        if (ua.contains("linux")) {
            return "Linux";
        }
        return UNKNOWN;
    }
}
