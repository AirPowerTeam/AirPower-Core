package cn.hamm.airpower.core.http;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <h2>User-Agent 设备类型</h2>
 *
 * @author Hamm.cn
 * @apiNote code 为 {@link UserAgentUtil#getDevice(String)} 返回的英文标识，label 为对应中文名称
 */
@Getter
@AllArgsConstructor
public enum UserAgentDevice {
    /**
     * 台式电脑
     */
    DESKTOP("Desktop", "台式电脑"),

    /**
     * 笔记本
     */
    LAPTOP("Laptop", "笔记本"),

    /**
     * 手机
     */
    PHONE("Phone", "手机"),

    /**
     * 平板
     */
    TABLET("Tablet", "平板"),

    /**
     * 手表
     */
    WATCH("Watch", "手表"),

    /**
     * 电视
     */
    TV("TV", "电视"),

    /**
     * 游戏主机
     */
    CONSOLE("Console", "游戏主机"),

    /**
     * 音箱
     */
    SPEAKER("Speaker", "音箱"),

    /**
     * 机器人
     */
    ROBOT("Robot", "机器人"),

    /**
     * 可穿戴设备
     */
    WEARABLE("Wearable", "可穿戴设备"),

    /**
     * 相机
     */
    CAMERA("Camera", "相机"),

    /**
     * 打印机
     */
    PRINTER("Printer", "打印机"),

    /**
     * 车机
     */
    CAR("Car", "车机"),

    /**
     * VR/AR 头显
     */
    HEADSET("Headset", "VR/AR头显"),

    /**
     * 电子书阅读器
     */
    E_READER("EReader", "电子书阅读器"),

    /**
     * 无法识别
     */
    UNKNOWN("Unknown", "未知"),
    ;

    private final String code;
    private final String label;

    /**
     * 按英文标识查找设备类型
     *
     * @param code 英文标识
     * @return 设备类型，未匹配时返回 {@link #UNKNOWN}
     */
    public static UserAgentDevice of(String code) {
        for (UserAgentDevice device : values()) {
            if (device.code.equalsIgnoreCase(code)) {
                return device;
            }
        }
        return UNKNOWN;
    }

    /**
     * 按英文标识获取中文名称
     *
     * @param code 英文标识
     * @return 中文名称，未匹配时返回「未知」
     */
    public static String getLabel(String code) {
        return of(code).getLabel();
    }
}
