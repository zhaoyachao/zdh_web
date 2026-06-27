package com.zyc.zdh.util;

import java.security.SecureRandom;

/**
 * 6位短链编码生成工具
 * 字符集：2345679ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz
 */
public class ShortCodeUtil {
    // 排除易混淆字符 0 O 1 l 8 B
    private static final String CHAR_POOL = "2345679ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
    private static final int CODE_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 生成6位短链码
     * @return 6位随机字符串
     */
    public static String generate6ShortCode() {
        char[] codeArr = new char[CODE_LENGTH];
        int poolLen = CHAR_POOL.length();
        for (int i = 0; i < CODE_LENGTH; i++) {
            int randomIndex = RANDOM.nextInt(poolLen);
            codeArr[i] = CHAR_POOL.charAt(randomIndex);
        }
        return new String(codeArr);
    }
}