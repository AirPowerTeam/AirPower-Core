package cn.hamm.airpower.core.http;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * <h2>User-Agent 解析工具测试</h2>
 *
 * @author Hamm.cn
 */
class UserAgentUtilTest {
    private static final String MAC_CHROME =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final String WINDOWS_EDGE =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36 Edg/120.0.0.0";
    private static final String IPHONE_SAFARI =
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1";
    private static final String IPAD_SAFARI =
            "Mozilla/5.0 (iPad; CPU OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1";
    private static final String ANDROID_PHONE =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36";
    private static final String ANDROID_TABLET =
            "Mozilla/5.0 (Linux; Android 14; SM-X900) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private static final String LINUX_FIREFOX =
            "Mozilla/5.0 (X11; Linux x86_64; rv:121.0) Gecko/20100101 Firefox/121.0";

    @Test
    @DisplayName("桌面 UA 解析为 Desktop / Laptop 及对应操作系统")
    void testDesktopAndLaptop() {
        assertEquals("Laptop", UserAgentUtil.getDevice(MAC_CHROME), "Macintosh 应识别为 Laptop");
        assertEquals("macOS", UserAgentUtil.getOs(MAC_CHROME), "macOS Chrome 应识别为 macOS");
        assertEquals("Desktop", UserAgentUtil.getDevice(WINDOWS_EDGE), "Windows Edge 应识别为 Desktop");
        assertEquals("Windows", UserAgentUtil.getOs(WINDOWS_EDGE), "Windows Edge 应识别为 Windows");
        assertEquals("Desktop", UserAgentUtil.getDevice(LINUX_FIREFOX), "Linux Firefox 应识别为 Desktop");
        assertEquals("Linux", UserAgentUtil.getOs(LINUX_FIREFOX), "Linux Firefox 应识别为 Linux");
        assertEquals("Desktop", UserAgentUtil.getDevice(
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 iMac/19,1"),
                "iMac 应识别为 Desktop");
        assertEquals("Laptop", UserAgentUtil.getDevice(
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) ThinkPad/X1 Laptop Safari/537.36"),
                "ThinkPad 应识别为 Laptop");
    }

    @Test
    @DisplayName("移动 UA 解析为 Phone / Tablet 及对应操作系统")
    void testPhoneAndTablet() {
        assertEquals("Phone", UserAgentUtil.getDevice(IPHONE_SAFARI), "iPhone 应识别为 Phone");
        assertEquals("iOS", UserAgentUtil.getOs(IPHONE_SAFARI), "iPhone 应识别为 iOS");
        assertEquals("Tablet", UserAgentUtil.getDevice(IPAD_SAFARI), "iPad 应识别为 Tablet");
        assertEquals("iOS", UserAgentUtil.getOs(IPAD_SAFARI), "iPad 应识别为 iOS");
        assertEquals("Phone", UserAgentUtil.getDevice(ANDROID_PHONE), "Android 手机应识别为 Phone");
        assertEquals("Android", UserAgentUtil.getOs(ANDROID_PHONE), "Android 手机应识别为 Android");
        assertEquals("Tablet", UserAgentUtil.getDevice(ANDROID_TABLET), "Android 平板应识别为 Tablet");
        assertEquals("Android", UserAgentUtil.getOs(ANDROID_TABLET), "Android 平板应识别为 Android");
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "Headset, Mozilla/5.0 (Linux; Android 12; Quest 3) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36",
            "Headset, Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 Version/17.0 VisionPro/1.0",
            "Car, Mozilla/5.0 (Linux; Android 11; Tesla) AppleWebKit/537.36 Chrome/110.0.0.0 Safari/537.36",
            "Car, Mozilla/5.0 (iPhone; CPU iPhone OS 16_0 like Mac OS X) AppleWebKit/605.1.15 AppleCarPlay/1.0",
            "Console, Mozilla/5.0 (Windows NT 10.0; Win64; x64; Xbox Series X) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36",
            "Console, Mozilla/5.0 (PlayStation 5 4.03) AppleWebKit/605.1.15 Safari/605.1.15",
            "Watch, Mozilla/5.0 (Linux; Android 13; Galaxy Watch6) AppleWebKit/537.36 Chrome/120.0.0.0 Mobile Safari/537.36",
            "Watch, Mozilla/5.0 (Tizen Wearable 5.5) AppleWebKit/537.36 Safari/537.36",
            "TV, Mozilla/5.0 (Linux; Android 11; Android TV) AppleWebKit/537.36 Chrome/120.0.0.0 Safari/537.36",
            "TV, Mozilla/5.0 (Web0S; Linux/SmartTV) AppleWebKit/537.36 Chrome/79.0 Safari/537.36",
            "Wearable, Mozilla/5.0 (Fitbit Sense) AppleWebKit/537.36 Safari/537.36",
            "Speaker, Mozilla/5.0 (Linux; Android 9; Echo Dot) AppleWebKit/537.36 Amazon Alexa/1.0",
            "Robot, Mozilla/5.0 (Linux; Android 10; Roborock S7) AppleWebKit/537.36 Safari/537.36",
            "Printer, Mozilla/5.0 (Linux; U; HP LaserJet Pro MFP) Safari/537.36",
            "Tablet, Mozilla/5.0 (Linux; U; en-us; KFAPWI Build/JDQ39) AppleWebKit/535.19 Silk/3.13",
            "EReader, Mozilla/5.0 (Linux; U; en-us; Kindle Paperwhite) AppleWebKit/537.36 Safari/537.36",
            "Camera, Mozilla/5.0 (Nikon Z8) AppleWebKit/537.36 Safari/537.36",
            "Phone, Mozilla/5.0 (Linux; Android 13; Sony Xperia 1 V) AppleWebKit/537.36 Mobile Safari/537.36",
    })
    @DisplayName("15 类设备关键字与优先级识别")
    void testDeviceTypes(String expected, String userAgent) {
        assertEquals(expected, UserAgentUtil.getDevice(userAgent), "UA 应识别为 " + expected);
        assertEquals(UserAgentDevice.of(expected).getLabel(), UserAgentUtil.getDeviceLabel(userAgent),
                "中文设备名称应与枚举一致");
    }

    @Test
    @DisplayName("UserAgentDevice 枚举覆盖全部 15 类设备与中文标签")
    void testDeviceEnum() {
        assertEquals(16, UserAgentDevice.values().length, "应包含 15 类设备加 Unknown");
        assertEquals("台式电脑", UserAgentDevice.DESKTOP.getLabel(), "Desktop 中文标签");
        assertEquals("笔记本", UserAgentDevice.LAPTOP.getLabel(), "Laptop 中文标签");
        assertEquals("手机", UserAgentDevice.PHONE.getLabel(), "Phone 中文标签");
        assertEquals("平板", UserAgentDevice.TABLET.getLabel(), "Tablet 中文标签");
        assertEquals("手表", UserAgentDevice.WATCH.getLabel(), "Watch 中文标签");
        assertEquals("电视", UserAgentDevice.TV.getLabel(), "TV 中文标签");
        assertEquals("游戏主机", UserAgentDevice.CONSOLE.getLabel(), "Console 中文标签");
        assertEquals("音箱", UserAgentDevice.SPEAKER.getLabel(), "Speaker 中文标签");
        assertEquals("机器人", UserAgentDevice.ROBOT.getLabel(), "Robot 中文标签");
        assertEquals("可穿戴设备", UserAgentDevice.WEARABLE.getLabel(), "Wearable 中文标签");
        assertEquals("相机", UserAgentDevice.CAMERA.getLabel(), "Camera 中文标签");
        assertEquals("打印机", UserAgentDevice.PRINTER.getLabel(), "Printer 中文标签");
        assertEquals("车机", UserAgentDevice.CAR.getLabel(), "Car 中文标签");
        assertEquals("VR/AR头显", UserAgentDevice.HEADSET.getLabel(), "Headset 中文标签");
        assertEquals("电子书阅读器", UserAgentDevice.E_READER.getLabel(), "EReader 中文标签");
        assertEquals(UserAgentDevice.UNKNOWN, UserAgentDevice.of("Mobile"), "旧 Mobile 标识应归为 Unknown");
        assertEquals("未知", UserAgentDevice.getLabel(null), "空标识应返回未知");
    }

    @Test
    @DisplayName("未知或空 UA 统一返回 Unknown")
    void testUnknown() {
        for (String ua : new String[]{null, "", "   ", "curl/8.7.1", "SomeCustomAgent/1.0"}) {
            assertEquals(UserAgentUtil.UNKNOWN, UserAgentUtil.getDevice(ua), "无法识别的设备应返回 Unknown");
            assertEquals("未知", UserAgentUtil.getDeviceLabel(ua), "无法识别的中文设备应返回未知");
            assertEquals(UserAgentUtil.UNKNOWN, UserAgentUtil.getOs(ua), "无法识别的操作系统应返回 Unknown");
        }
    }

    @Test
    @DisplayName("工具类约束：final 类与私有构造器")
    void testUtilContract() throws Exception {
        assertTrue(Modifier.isFinal(UserAgentUtil.class.getModifiers()), "UserAgentUtil 应为 final 类");
        Constructor<UserAgentUtil> constructor = UserAgentUtil.class.getDeclaredConstructor();
        assertTrue(Modifier.isPrivate(constructor.getModifiers()), "UserAgentUtil 构造器应为 private");
    }
}
