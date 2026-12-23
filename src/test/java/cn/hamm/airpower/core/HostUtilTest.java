package cn.hamm.airpower.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * <h2>HostUtil 单元测试</h2>
 *
 * <p>主机名按 {@code InetAddress} → {@code hostname} 系统属性 → 环境变量逐级降级，
 * 三个来源都与运行环境相关，测试只能锁定源码自身保证的契约：</p>
 * <ul>
 *     <li>调用不抛异常（{@code UnknownHostException} 与安全策略异常都在内部吞掉）</li>
 *     <li>返回 {@code null} 或含有效字符，绝不会是空白串</li>
 *     <li>只解析一次并缓存，多次调用返回同一个实例</li>
 * </ul>
 *
 * @author Hamm.cn
 */
@DisplayName("HostUtil 主机名工具类单元测试")
class HostUtilTest {

    @Nested
    @DisplayName("getHostName 获取主机名")
    class GetHostNameTest {

        @Test
        @DisplayName("正常路径：不应抛出异常")
        void testGetHostNameDoesNotThrow() {
            assertDoesNotThrow(HostUtil::getHostName,
                    "getHostName 内部已兜底处理 UnknownHostException，不应向外抛出");
        }

        @Test
        @DisplayName("返回值要么为 null，要么含有效字符")
        void testHostNameIsNeverBlank() {
            String hostName = HostUtil.getHostName();
            // 三个来源全部取不到时按契约返回 null；但凡返回就必然过了 isValidHostname 校验，
            // 不可能是空白串
            if (hostName != null) {
                assertTrue(StringUtil.hasText(hostName), "返回的主机名不应为空白串，实际为：" + hostName);
            }
        }

        @Test
        @DisplayName("稳定性：多次调用返回同一个缓存实例")
        void testGetHostNameIsCached() {
            String first = HostUtil.getHostName();
            String second = HostUtil.getHostName();
            assertSame(first, second,
                    "主机名只解析一次并缓存：每次调用重走一遍降级链会拖慢所有打点调用");
        }

        @Test
        @DisplayName("并发安全性：多线程并发调用均不抛异常且结果一致")
        void testGetHostNameIsThreadSafe() throws InterruptedException {
            String expected = HostUtil.getHostName();
            String[] actual = new String[4];
            Thread[] threads = new Thread[actual.length];
            for (int i = 0; i < threads.length; i++) {
                int index = i;
                threads[i] = new Thread(() -> actual[index] = HostUtil.getHostName(), "host-util-test-" + i);
                threads[i].setDaemon(true);
                threads[i].start();
            }
            for (Thread thread : threads) {
                thread.join(2000L);
            }
            for (String value : actual) {
                assertSame(expected, value, "并发读取必须命中同一份缓存，不得重复解析");
            }
        }
    }

    @Nested
    @DisplayName("工具类约束")
    class UtilContractTest {

        @Test
        @DisplayName("final 类与私有构造器：禁止外部实例化")
        void testFinalAndPrivateConstructor() throws Exception {
            assertTrue(Modifier.isFinal(HostUtil.class.getModifiers()), "HostUtil 应为 final 类");
            Constructor<HostUtil> constructor = HostUtil.class.getDeclaredConstructor();
            assertTrue(Modifier.isPrivate(constructor.getModifiers()), "HostUtil 构造器应为 private");
        }
    }

    /**
     * 补齐此前未覆盖的私有判定与 null 缓存分支。
     */
    @Nested
    @DisplayName("内部判定与缓存边界")
    class InternalBoundaryTest {

        @Test
        @DisplayName("isValidHostname 只判断 trim 后非空，不改写原串")
        void isValidHostnameChecksTrimmedValue() throws Exception {
            java.lang.reflect.Method method =
                    HostUtil.class.getDeclaredMethod("isValidHostname", String.class);
            method.setAccessible(true);

            assertAll("主机名有效性判定",
                    () -> assertEquals(false, method.invoke(null, new Object[]{null}),
                            "null 不是有效主机名"),
                    () -> assertEquals(false, method.invoke(null, ""),
                            "空串不是有效主机名"),
                    () -> assertEquals(false, method.invoke(null, "   "),
                            "纯空白不是有效主机名"),
                    () -> assertEquals(true, method.invoke(null, "  host  "),
                            "前后带空格但非空白的串当前判定为有效")
            );
        }

        @Test
        @DisplayName("null 解析结果也会被缓存，不会重新走降级链")
        void nullResultIsCached() throws Exception {
            java.lang.reflect.Field cachedField = HostUtil.class.getDeclaredField("cachedHostName");
            java.lang.reflect.Field resolvedField = HostUtil.class.getDeclaredField("hostNameResolved");
            cachedField.setAccessible(true);
            resolvedField.setAccessible(true);

            Object originalCached = cachedField.get(null);
            boolean originalResolved = resolvedField.getBoolean(null);
            String originalProperty = System.getProperty("hostname");
            try {
                cachedField.set(null, null);
                resolvedField.set(null, true);
                System.setProperty("hostname", "should-not-be-used");

                assertAll("缓存 null 的契约",
                        () -> assertNull(HostUtil.getHostName(), "已缓存 null 时应直接返回 null"),
                        () -> assertNull(HostUtil.getHostName(), "即使系统属性已有值也不应重新解析")
                );
            } finally {
                cachedField.set(null, originalCached);
                resolvedField.set(null, originalResolved);
                if (originalProperty == null) {
                    System.clearProperty("hostname");
                } else {
                    System.setProperty("hostname", originalProperty);
                }
            }
        }
    }
}
