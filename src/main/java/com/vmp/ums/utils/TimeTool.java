package com.vmp.ums.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.stream.IntStream;

public class TimeTool {
    public String getNowTimeStr() {
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long d = date.getTime();
        return dateFormat.format(d);
    }
    public static Long getNowTimestamp() {
        Date date = new Date();
        //SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        long d = date.getTime();
        return d;
    }
    /**
     * 将毫秒时间戳转换为指定格式的日期字符串
     *
     * @param timestamp 毫秒时间戳
     * @param format    日期格式，例如 "yyyy-MM-dd HH:mm:ss"
     * @return 格式化后的日期字符串
     */
    public static String timestampToString(long timestamp, String format) {
        if (format == null || format.isEmpty()) {
            format = "yyyy-MM-dd HH:mm:ss"; // 默认格式
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(new Date(timestamp));
    }

    public static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder();
        String characters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        int charLength = characters.length();
        SecureRandom random = new SecureRandom();

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(charLength);
            sb.append(characters.charAt(index));
        }

        return sb.toString();
    }

    public static String encryptMD5(String input) {
        try {
            // 创建MD5加密对象
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 执行加密操作
            byte[] messageDigest = md.digest(input.getBytes());
            // 将字节数组转换为16进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : messageDigest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            // 返回加密后的字符串
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isValidPhoneNumber(String phone){
        String regex = "^1[3-9]\\d{9}$";
        return phone.matches(regex);
    }

    public static String timestampToString(Timestamp t){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String dataString = sdf.format(t);
        return dataString;
    }

    public static String timestampToStringDate(Timestamp t){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String dataString = sdf.format(t);
        return dataString;
    }

    public static Timestamp timestampFromString(String dateString){
        Timestamp sqlTimestamp = null;
        try {
            // 定义时间格式
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            // 字符串转换为日期
//            String dateString = "2023-01-01 10:20:30";
            Date date = dateFormat.parse(dateString);

            // 日期转换为Timestamp
            sqlTimestamp = new Timestamp(date.getTime());

            // 输出转换后的Timestamp
            System.out.println("SQL Timestamp: " + sqlTimestamp);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sqlTimestamp;
    }


    public static Timestamp timestampForMySQL(long timeInMillis) throws ParseException {
        timeInMillis = timeInMillis/1000;
        Timestamp timestamp = new Timestamp(timeInMillis);
        return timestamp;
    }

    public static boolean isValidNumber(String number){
        String regex = "^\\d+$";
        return number.matches(regex);
    }

    public static boolean isChineseCharacter(String name){
        String regex = "^[\\u4e00-\\u9fff]+$";
        return name.matches(regex);
    }

    public static boolean isNumberInArray(int[]array,int number){
        return IntStream.of(array).anyMatch(x->x == number);
    }

    /**
     * 验证活动时间并返回状态码。
     *
     * @param startTimeStr 活动开始时间字符串 (yyyy-MM-dd HH:mm:ss)
     * @param endTimeStr   活动结束时间字符串 (yyyy-MM-dd HH:mm:ss)
     * @return 1: 未开始, 2: 进行中, 4: 已结束, -1: 格式错误或开始时间晚于结束时间
     */
    public static int validateActivityTime(String startTimeStr, String endTimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime startTime;
        LocalDateTime endTime;
        LocalDateTime now = LocalDateTime.now();

        try {
            startTime = LocalDateTime.parse(startTimeStr, formatter);
            endTime = LocalDateTime.parse(endTimeStr, formatter);
        } catch (DateTimeParseException e) {
            // 字符串解析错误，返回-1
            return -1;
        }

        if (startTime.isAfter(endTime)) {
            // 开始时间晚于结束时间，返回-1
            return -1;
        }

        if (now.isBefore(startTime)) {
            // 当前时间小于开始时间，未开始
            return 1;
        } else if (now.isAfter(endTime)) {
            // 当前时间大于结束时间，已结束
            return 4;
        } else {
            // 当前时间大于开始时间小于结束时间，进行中
            return 2;
        }
    }

    /**
     * 生成纯数字的时间戳字符串。
     *
     * @return 纯数字的时间戳字符串
     */
    public static String generateNumericTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }
    /**
     * 将 Timestamp 对象格式化为 "YYYY-MM-DD" 形式的字符串。
     *
     * @param timestamp 要格式化的 Timestamp 对象。
     * @return 格式化后的日期字符串，如果 timestamp 为 null，则返回 null。
     */
    public static String formatTimestampToStandardYMD(Timestamp timestamp) {
        if (timestamp == null) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(timestamp);
    }
    /**
     * 获取当前时间戳（秒），并返回java.sql.Timestamp类型。
     *
     * @return 当前时间戳的Timestamp对象，精确到秒。
     */
    public static Timestamp getCurrentTimestampInSeconds() {
        // 获取当前时间戳，单位为毫秒
        long currentTimeMillis = System.currentTimeMillis();

        // 将毫秒转换为秒
        long currentTimeSeconds = currentTimeMillis / 1000;

        // 将秒转换为毫秒（用于Timestamp构造函数）
        long timestampMillis = currentTimeSeconds * 1000;

        // 创建并返回Timestamp对象
        return new Timestamp(timestampMillis);
    }

    /**
     * Checks if a given timestamp is within 5 minutes of the current time.
     *
     * @param timestamp The timestamp to check, typically in milliseconds since the epoch.
     * @return 1 if the timestamp is within 5 minutes of the current time, 5 otherwise.
     */
    public static int checkTimestampWithinFiveMinutes(long timestamp) {
        // Convert the input timestamp (milliseconds) to an Instant
        Instant targetInstant = Instant.ofEpochMilli(timestamp);

        // Get the current instant
        Instant currentInstant = Instant.now();

        // Calculate the duration between the target instant and the current instant
        Duration duration = Duration.between(targetInstant, currentInstant).abs(); // Use abs() for absolute difference

        // Define the 5-minute threshold
        Duration fiveMinutes = Duration.ofMinutes(5);

        // Check if the duration is within 5 minutes
        if (duration.compareTo(fiveMinutes) <= 0) {
            return 1; // Within 5 minutes
        } else {
            return 5; // Outside 5 minutes
        }
    }
}
