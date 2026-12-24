package com.dhivakar.ai.test;

public class TestMask {

    public static void main(String[] args) {
        System.out.println(maskAccountNumber("1234567890"));
    }

    public static String maskAccountNumber(String accountNumber) {

    if (accountNumber == null || accountNumber.length() <= 4) {
        return "****";
    }

    return "*".repeat(accountNumber.length() - 6)
            + accountNumber.substring(accountNumber.length() - 6);
}

}

