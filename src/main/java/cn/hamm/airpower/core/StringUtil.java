package cn.hamm.airpower.core;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * <h2>字符串工具类</h2>
 *
 * @author Hamm.cn
 */
public final class StringUtil {
    @Contract(pure = true)
    private StringUtil() {
    }

    /**
     * 字符串是否为空
     *
     * @param str 字符串
     * @return 状态
     */
    @Contract("null -> true")
    public static boolean isEmpty(@Nullable CharSequence str) {
        return str == null || str.isEmpty();
    }

    /**
     * 字符串是否为空
     *
     * @param str 字符串
     * @return 状态
     */
    @Contract("null -> true")
    public static boolean isEmpty(@Nullable String str) {
        return isEmpty((CharSequence) str);
    }

    /**
     * 字符串是否包含有效字符
     *
     * @param str 字符串
     * @return 状态
     */
    @Contract("null -> false")
    public static boolean hasText(@Nullable CharSequence str) {
        if (str != null) {
            int strLen = str.length();
            if (strLen != 0) {
                for (int i = 0; i < strLen; ++i) {
                    char c = str.charAt(i);
                    // 必须同时排除 isWhitespace 与 isSpaceChar：
                    // Character.isWhitespace 不认 U+00A0(NBSP)、U+202F 等「不可断空格」，
                    // 于是 32 个不间断空格会被判为「有文本」，配合长度下限校验
                    // 就构成一个零熵的「密钥」——能通过非空与长度两道检查
                    if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) {
                        return true;
                    }
                }

            }
        }
        return false;
    }

    /**
     * 字符串是否包含有效字符
     *
     * @param str 字符串
     * @return 状态
     */
    @Contract("null -> false")
    public static boolean hasText(@Nullable String str) {
        return hasText((CharSequence) str);
    }

    /**
     * 字符串是否包含空白字符
     *
     * @param str 字符串
     * @return 是否包含空白字符
     */
    public static boolean containsWhitespace(@Nullable CharSequence str) {
        if (!isEmpty(str)) {
            int strLen = str.length();

            for (int i = 0; i < strLen; ++i) {
                if (Character.isWhitespace(str.charAt(i))) {
                    return true;
                }
            }

        }
        return false;
    }

    /**
     * 字符串是否包含空白字符
     *
     * @param str 字符串
     * @return 是否包含空白字符
     */
    public static boolean containsWhitespace(@Nullable String str) {
        return containsWhitespace((CharSequence) str);
    }

    /**
     * 去除字符串中的所有空白字符
     *
     * @param str 字符串
     * @return 去除空白后的字符串，入参为 null 时返回 null
     * @apiNote 删的是<b>所有位置</b>的空白，不只是首尾
     */
    public static CharSequence trimAllWhitespace(@Nullable CharSequence str) {
        if (isEmpty(str)) {
            return str;
        } else {
            int len = str.length();
            StringBuilder sb = new StringBuilder(str.length());

            for (int i = 0; i < len; ++i) {
                char c = str.charAt(i);
                if (!Character.isWhitespace(c)) {
                    sb.append(c);
                }
            }

            return sb;
        }
    }

    /**
     * 字符串首字母大写
     *
     * @param str 源字符串
     * @return 首字母大写后的字符串，入参为空时原样返回
     */
    public static String capitalize(String str) {
        return changeFirstCharacterCase(str, true);
    }

    /**
     * 字符串首字母小写
     *
     * @param str 源字符串
     * @return 首字母小写后的字符串，入参为空时原样返回
     */
    public static String uncapitalize(String str) {
        return changeFirstCharacterCase(str, false);
    }

    /**
     * 字符串首字母大小写转换
     *
     * @param str        源字符串
     * @param capitalize 是否大写
     * @return 转换后的字符串
     * @apiNote 只处理第一个字符，其余字符原样保留
     */
    private static String changeFirstCharacterCase(String str, boolean capitalize) {
        if (isEmpty(str)) {
            return str;
        } else {
            char baseChar = str.charAt(0);
            char updatedChar;
            if (capitalize) {
                updatedChar = Character.toUpperCase(baseChar);
            } else {
                updatedChar = Character.toLowerCase(baseChar);
            }

            if (baseChar == updatedChar) {
                return str;
            } else {
                char[] chars = str.toCharArray();
                chars[0] = updatedChar;
                return new String(chars);
            }
        }
    }

    /**
     * 以常量时间比较两个字符串是否相等
     *
     * @param a 字符串 A
     * @param b 字符串 B
     * @return 是否相等
     */
    @Contract("null, null -> true")
    public static boolean equalsConstantTime(@Nullable String a, @Nullable String b) {
        if (a == null || b == null) {
            //noinspection StringEquality
            return a == b;
        }
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 以常量时间比较两个字符串是否相等（忽略大小写）
     *
     * @param a 字符串 A
     * @param b 字符串 B
     * @return 是否相等
     */
    @Contract("null, null -> true")
    public static boolean equalsIgnoreCaseConstantTime(@Nullable String a, @Nullable String b) {
        if (a == null || b == null) {
            //noinspection StringEquality
            return a == b;
        }
        return equalsConstantTime(a.toUpperCase(Locale.ROOT), b.toUpperCase(Locale.ROOT));
    }
}
