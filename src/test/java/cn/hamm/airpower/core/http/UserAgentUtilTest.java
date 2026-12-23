package cn.hamm.airpower.core.http;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
    @DisplayName("桌面 UA 解析为 Desktop 及对应操作系统")
    void testDesktop() {
        assertEquals("Desktop", UserAgentUtil.getDevice(MAC_CHROME), "macOS Chrome 应识别为 Desktop");
        assertEquals("macOS", UserAgentUtil.getOs(MAC_CHROME), "macOS Chrome 应识别为 macOS");
        assertEquals("Desktop", UserAgentUtil.getDevice(WINDOWS_EDGE), "Windows Edge 应识别为 Desktop");
        assertEquals("Windows", UserAgentUtil.getOs(WINDOWS_EDGE), "Windows Edge 应识别为 Windows");
        assertEquals("Desktop", UserAgentUtil.getDevice(LINUX_FIREFOX), "Linux Firefox 应识别为 Desktop");
        assertEquals("Linux", UserAgentUtil.getOs(LINUX_FIREFOX), "Linux Firefox 应识别为 Linux");
    }

    @Test
    @DisplayName("移动 UA 解析为 Mobile / Tablet 及对应操作系统")
    void testMobileAndTablet() {
        assertEquals("Mobile", UserAgentUtil.getDevice(IPHONE_SAFARI), "iPhone 应识别为 Mobile");
        assertEquals("iOS", UserAgentUtil.getOs(IPHONE_SAFARI), "iPhone 应识别为 iOS");
        assertEquals("Tablet", UserAgentUtil.getDevice(IPAD_SAFARI), "iPad 应识别为 Tablet");
        assertEquals("iOS", UserAgentUtil.getOs(IPAD_SAFARI), "iPad 应识别为 iOS");
        assertEquals("Mobile", UserAgentUtil.getDevice(ANDROID_PHONE), "Android 手机应识别为 Mobile");
        assertEquals("Android", UserAgentUtil.getOs(ANDROID_PHONE), "Android 手机应识别为 Android");
        assertEquals("Tablet", UserAgentUtil.getDevice(ANDROID_TABLET), "Android 平板应识别为 Tablet");
        assertEquals("Android", UserAgentUtil.getOs(ANDROID_TABLET), "Android 平板应识别为 Android");
    }

    @Test
    @DisplayName("未知或空 UA 统一返回 Unknown")
    void testUnknown() {
        for (String ua : new String[]{null, "", "   ", "curl/8.7.1", "SomeCustomAgent/1.0"}) {
            assertEquals(UserAgentUtil.UNKNOWN, UserAgentUtil.getDevice(ua), "无法识别的设备应返回 Unknown");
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
