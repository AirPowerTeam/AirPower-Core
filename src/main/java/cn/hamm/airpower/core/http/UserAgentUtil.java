package cn.hamm.airpower.core.http;

import cn.hamm.airpower.core.StringUtil;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;

/**
 * <h2>User-Agent 解析工具</h2>
 *
 * @author Hamm.cn
 * @apiNote 从请求头 User-Agent 解析设备类型与操作系统，无法识别时统一返回 {@code Unknown}；
 * 设备类型按「专用设备 → 移动/平板 → 笔记本/台式」优先级匹配，先用更具体的特征避免被通用系统关键字误判
 */
public final class UserAgentUtil {
    /**
     * 无法识别时的占位值
     */
    public static final String UNKNOWN = "Unknown";

    /**
     * 设备识别规则：专用设备关键字通常伴随 Windows / Android / Mac OS X，必须排在通用规则之前
     */
    private static final List<DeviceRule> DEVICE_RULES = List.of(
            // VR/AR 头显：Quest / Vision Pro / HoloLens 等 UA 常带 Android 或 Mac OS X
            rule(UserAgentDevice.HEADSET, "quest", "oculus", "hololens", "vision\\s*pro", "visionos",
                    "psvr", "\\bvive\\b", "\\bpico\\b", "\\bvr\\b"),
            // 车机
            rule(UserAgentDevice.CAR, "carplay", "android auto", "tesla", "automotive", "car os", "caros",
                    "car-ui", "vehicle", "\\bmbux\\b", "\\bsync3\\b", "\\bbmw\\b", "\\bmercedes\\b",
                    "\\bvolvo\\b", "\\btoyota\\b", "\\bhonda\\b", "\\bporsche\\b"),
            // 游戏主机：Xbox UA 含 Windows NT，PlayStation 含 Sony，必须优先匹配
            rule(UserAgentDevice.CONSOLE, "playstation", "\\bps[345]\\b", "xbox", "nintendo",
                    "\\bwii\\b", "\\b3ds\\b", "steamdeck", "steam deck"),
            // 手表：含 Watch 或 Wear OS 特征，先于通用可穿戴设备与手机
            rule(UserAgentDevice.WATCH, "watch", "wearos", "android wear", "tizen wearable"),
            // 电视：Android TV / Tizen / webOS 等先于 Android 与 Linux
            rule(UserAgentDevice.TV, "smart-?tv", "appletv", "apple tv", "roku", "webos", "tizen",
                    "android tv", "google ?tv", "fire ?tv", "hbbtv", "netcast", "viera", "bravia",
                    "\\bcrkey\\b", "\\btv\\b"),
            // 可穿戴设备（除手表外）
            rule(UserAgentDevice.WEARABLE, "wearable", "fitbit", "garmin", "mi band", "xiaomi band",
                    "amazfit", "\\bwhoop\\b", "\\boura\\b"),
            // 智能音箱
            rule(UserAgentDevice.SPEAKER, "alexa", "amazon echo", "echo dot", "google home",
                    "\\bnest\\b", "sonos", "homepod", "speaker"),
            // 机器人 / 扫地机
            rule(UserAgentDevice.ROBOT, "robot", "roomba", "roborock", "vacuum", "robotic"),
            // 打印机
            rule(UserAgentDevice.PRINTER, "printer", "laserjet", "deskjet", "officejet", "ipp/",
                    "\\bepson\\b", "\\bxerox\\b", "\\blexmark\\b", "\\bkyocera\\b", "\\bricoh\\b",
                    "\\bkonica\\b", "\\bbrother\\b", "canon\\s+lbp"),
            // Kindle Fire 属于平板，须先于 Kindle 阅读器匹配
            rule(UserAgentDevice.TABLET, "kindle fire", "\\bkf[a-z0-9]{2,}\\b"),
            // 电子书阅读器
            rule(UserAgentDevice.READER, "kindle", "ereader", "e-reader", "\\bnook\\b", "\\bkobo\\b",
                    "\\bboox\\b", "onyx", "pocketbook", "remarkable", "paperwhite"),
            // 索尼 Xperia 属于手机，须先于相机品牌词匹配
            rule(UserAgentDevice.PHONE, "xperia"),
            // 相机
            rule(UserAgentDevice.CAMERA, "camera", "dslr", "\\beos\\b", "gopro", "nikon", "canon",
                    "fujifilm", "olympus", "panasonic", "leica", "\\bsony\\b"),
            // 平板：iPad / Android 无 Mobile 标记的平板
            rule(UserAgentDevice.TABLET, "ipad", "tablet", "galaxy tab", "\\bsm-t", "nexus 7",
                    "nexus 9", "nexus 10", "\\bxoom\\b", "playbook", "surface",
                    "android(?![\\s\\S]*mobile)"),
            // 手机：iPhone / 带 Mobile 的 Android 与其他移动 UA
            rule(UserAgentDevice.PHONE, "iphone", "ipod", "mobile", "\\bphone\\b", "\\bandroid\\b",
                    "windows phone", "iemobile", "blackberry", "symbian", "\\bharmony", "\\bnokia\\b"),
            // 明确的 Mac 台式机，先于通用的 Mac 笔记本规则
            rule(UserAgentDevice.DESKTOP, "imac", "mac pro", "mac mini", "power mac", "powerpc", "\\bdesktop\\b"),
            // 笔记本：显式笔记本关键字，以及无法区分 MacBook/iMac 时的 Mac 默认判定
            rule(UserAgentDevice.LAPTOP, "laptop", "notebook", "macbook", "chromebook", "thinkpad",
                    "elitebook", "latitude", "\\bvaio\\b", "\\bxps\\b", "powerbook",
                    "macintosh", "mac os x"),
            // 台式机：Windows / Linux 等通用桌面系统兜底
            rule(UserAgentDevice.DESKTOP, "windows", "win64", "wow64", "linux", "x11", "unix",
                    "freebsd", "x86_64", "amd64", "\\bintel\\b", "\\bamd\\b")
    );

    @Contract(pure = true)
    private UserAgentUtil() {
    }

    /**
     * 构造不区分大小写的设备识别规则
     *
     * @param device   设备类型
     * @param keywords 关键字或正则表达式
     * @return 设备识别规则
     */
    @Contract("_, _ -> new")
    private static @NotNull DeviceRule rule(@NotNull UserAgentDevice device, String... keywords) {
        return new DeviceRule(device.getCode(), Pattern.compile(String.join("|", keywords), Pattern.CASE_INSENSITIVE));
    }

    /**
     * 解析设备类型
     *
     * @param userAgent User-Agent 请求头
     * @return 设备类型英文标识（见 {@link UserAgentDevice}），无法识别时返回 {@link #UNKNOWN}
     */
    public static String getDevice(String userAgent) {
        if (!StringUtil.hasText(userAgent)) {
            return UNKNOWN;
        }
        String ua = userAgent.toLowerCase();
        for (DeviceRule rule : DEVICE_RULES) {
            if (rule.matches(ua)) {
                return rule.device();
            }
        }
        return UNKNOWN;
    }

    /**
     * 解析设备类型中文名称
     *
     * @param userAgent User-Agent 请求头
     * @return 设备类型中文名称（如「手机」「笔记本」），无法识别时返回「未知」
     */
    public static String getDeviceLabel(String userAgent) {
        return UserAgentDevice.getLabel(getDevice(userAgent));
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

    /**
     * 单条设备识别规则
     */
    private record DeviceRule(String device, Pattern pattern) {
        /**
         * 判断 User-Agent 是否命中该规则
         *
         * @param ua 小写后的 User-Agent
         * @return 命中返回 true
         */
        boolean matches(String ua) {
            return pattern.matcher(ua).find();
        }
    }
}
