package com.oldfriends.Util;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

public class AccountGenerator {

    private static final SecureRandom random = new SecureRandom();
    private static final Set<String> usedAccounts = new HashSet<>();

    /**
     * 生成唯一账号
     * 格式：2个字母 + 13位以内数字
     * 例如：ab1234567890
     */
    public static String generateUniqueAccount() {
        String account;
        do {
            // 生成2个小写字母
            char letter1 = (char) ('a' + random.nextInt(26));
            char letter2 = (char) ('a' + random.nextInt(26));

            // 生成5-13位数字
            int digitLength = 5 + random.nextInt(9); // 5-13位
            StringBuilder digits = new StringBuilder();
            for (int i = 0; i < digitLength; i++) {
                digits.append(random.nextInt(10));
            }

            account = String.valueOf(letter1) + letter2 + digits.toString();
        } while (usedAccounts.contains(account));

        usedAccounts.add(account);
        return account;
    }

    /**
     * 检查账号是否唯一
     */
    public static boolean isAccountUnique(String account, Set<String> existingAccounts) {
        return !existingAccounts.contains(account);
    }
}
