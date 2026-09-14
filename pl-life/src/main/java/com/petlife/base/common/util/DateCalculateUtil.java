package com.petlife.base.common.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.date.Week;

import java.time.LocalDate;

/**
 * 日期计算工具类
 * <p>
 * 提供日期相关的计算方法，包括周次计算等
 * </p>
 *
 * @author gp
 * @since 2024-07-10
 */
public class DateCalculateUtil {

    /**
     * 根据学期开始日期计算当前周次
     * <p>
     * 开学日所在的自然周，无论该周实际上课天数多少，均计为第1周
     * 周次连续计数，中间不中断，若遇长假，周次仍按自然周顺延
     * </p>
     *
     * @param startDate 学期开始日期
     * @return 当前周次（如果当前日期在学期开始之前，返回0）
     */
    public static int calculateWeekNumber(LocalDate startDate) {
        if (startDate == null) {
            return 0;
        }

        Week dayOfWeek = LocalDateTimeUtil.dayOfWeek(startDate);
        int dayOfWeekValue = dayOfWeek.getValue();
        // 计算开学日是周几（1-7）
        int semesterStartDayOfWeek = dayOfWeekValue;
        // 计算周一的时间（如果开学日是周一，直接返回开学日）
        LocalDate semesterStartWeekMonday = startDate;
        if (semesterStartDayOfWeek != Week.MONDAY.getValue()) {
            semesterStartWeekMonday = semesterStartWeekMonday
                    .minusDays(semesterStartDayOfWeek - Week.MONDAY.getValue());
        }

        LocalDate todayDate = LocalDate.now();

        // 如果当前日期在学期开始之前，则周次为0
        if (todayDate.isBefore(startDate)) {
            return 0;
        }

        // 计算学期开始日期到当前日期的天数差
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(semesterStartWeekMonday, todayDate);

        // 计算周次（开学周为第1周）
        // 使用整数除法，每7天为一周，余数不足一周也算一周
        return (int) (daysBetween / 7) + 1;
    }

    /**
     * 根据学期开始日期计算指定日期的周次
     * <p>
     * 开学日所在的自然周，无论该周实际上课天数多少，均计为第1周
     * 周次连续计数，中间不中断，若遇长假，周次仍按自然周顺延
     * </p>
     *
     * @param startDate  学期开始日期
     * @param targetDate 目标日期（格式：yyyy-MM-dd）
     * @return 指定日期的周次（如果指定日期在学期开始之前，返回0）
     */
    public static int calculateWeekNumber(LocalDate startDate, LocalDate targetDate) {
        if (startDate == null) {
            return 0;
        }

        Week dayOfWeek = LocalDateTimeUtil.dayOfWeek(startDate);
        int dayOfWeekValue = dayOfWeek.getValue();
        // 计算开学日是周几（1-7）
        int semesterStartDayOfWeek = dayOfWeekValue;
        // 计算周一的时间（如果开学日是周一，直接返回开学日）
        LocalDate semesterStartWeekMonday = startDate;
        if (semesterStartDayOfWeek != Week.MONDAY.getValue()) {
            semesterStartWeekMonday = semesterStartWeekMonday
                    .minusDays(semesterStartDayOfWeek - Week.MONDAY.getValue());
        }

        // LocalDate targetLocalDate = LocalDate.parse(targetDate);

        // 如果指定日期在学期开始之前，则周次为0
        if (targetDate.isBefore(startDate)) {
            return 0;
        }

        // 计算学期开始日期到指定日期的天数差
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(semesterStartWeekMonday, targetDate);

        // 计算周次（开学周为第1周）
        // 使用整数除法，每7天为一周，余数不足一周也算一周
        return (int) (daysBetween / 7) + 1;
    }

    /**
     * 根据学期开始日期和周次计算对应的周开始和结束日期
     *
     * @param startDate  学期开始日期
     * @param weekNumber 周次（从1开始）
     * @return 包含周开始和结束日期的数组，[0]为开始日期，[1]为结束日期
     */
    public static String[] calculateWeekDateRange(LocalDate startDate, int weekNumber) {
        if (startDate == null || weekNumber < 1) {
            return new String[] { "", "" };
        }

        Week dayOfWeek = LocalDateTimeUtil.dayOfWeek(startDate);
        int dayOfWeekValue = dayOfWeek.getValue();
        // 计算开学日是周几（1-7）
        int semesterStartDayOfWeek = dayOfWeekValue;
        // 计算周一的时间（如果开学日是周一，直接返回开学日）
        LocalDate semesterStartWeekMonday = startDate;
        if (semesterStartDayOfWeek != Week.MONDAY.getValue()) {
            semesterStartWeekMonday = semesterStartWeekMonday
                    .minusDays(semesterStartDayOfWeek - Week.MONDAY.getValue());
        }

        // 计算指定周次的开始日期（周一）
        LocalDate targetWeekMonday = semesterStartWeekMonday.plusWeeks(weekNumber - 1);
        LocalDate targetWeekSunday = targetWeekMonday.plusDays(6);

        String weekStartDate = LocalDateTimeUtil.format(targetWeekMonday, DatePattern.NORM_DATE_PATTERN);
        String weekEndDate = LocalDateTimeUtil.format(targetWeekSunday, DatePattern.NORM_DATE_PATTERN);

        return new String[] { weekStartDate, weekEndDate };
    }

    /**
     * 根据学期开始日期计算当前日期是单周还是双周
     * <p>
     * 开学周为第1周（单周），第2周为双周，以此类推
     * 周次连续计数，中间不中断，若遇长假，周次仍按自然周顺延
     * </p>
     *
     * @param startDate 学期开始日期
     * @return 字符串表示的周类型，"单周"或"双周"（如果当前日期在学期开始之前，返回空字符串）
     */
    public static String calculateWeekType(LocalDate startDate) {
        if (startDate == null) {
            return "";
        }

        // 计算当前周次
        int weekNumber = calculateWeekNumber(startDate);

        // 如果当前日期在学期开始之前，返回空字符串
        if (weekNumber == 0) {
            return "";
        }

        // 判断是单周还是双周
        return weekNumber % 2 == 1 ? "single" : "double";
    }

    /**
     * 根据学期开始日期和周次计算一周的开始日期
     * 
     * @param termStartDate 学期开始日期
     * @param weekNum       周次数
     * @return 第n周的周一日期
     */
    public static LocalDate getWeekStartDate(LocalDate termStartDate, int weekNum) {
        // 使用与calculateWeekNumber相同的逻辑，确保一致性
        Week dayOfWeek = LocalDateTimeUtil.dayOfWeek(termStartDate);
        int dayOfWeekValue = dayOfWeek.getValue();
        // 计算学期第1周的周一（可能早于termStartDate）
        LocalDate firstWeekMonday = termStartDate;
        if (dayOfWeekValue != Week.MONDAY.getValue()) {
            firstWeekMonday = firstWeekMonday.minusDays(dayOfWeekValue - Week.MONDAY.getValue());
        }
        // 第n周的周一 = 第1周周一 + (n-1)*7天
        return firstWeekMonday.plusWeeks(weekNum - 1);
    }

    /**
     * 根据学期开始日期和周次计算一周的结束日期
     * 
     * @param termStartDate 学期开始日期
     * @param weekNum       周次数
     * @return 第n周的周日日期
     */
    public static LocalDate getWeekEndDate(LocalDate termStartDate, int weekNum) {
        // 第n周的周日 = 第n周周一 + 6天
        return getWeekStartDate(termStartDate, weekNum).plusDays(6);
    }

    /**
     * 根据学期开始日期和周次计算一周的开始和结束日期
     * 
     * @param termStartDate 学期开始日期
     * @param weekNum       周次数
     * @return LocalDate数组，包含一周的开始日期[0]和结束日期[1]
     */
    public static LocalDate[] getWeekDateRange(LocalDate termStartDate, int weekNum) {
        LocalDate weekStartDate = getWeekStartDate(termStartDate, weekNum);
        LocalDate weekEndDate = getWeekEndDate(termStartDate, weekNum);
        return new LocalDate[] { weekStartDate, weekEndDate };
    }

}