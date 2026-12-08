package com.mniprince.voicereport;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReportQueryParser {

    public static class QueryParams {
        public final boolean isSupported;
        public final String unsupportedMessage;
        public final String period;
        public final String from;
        public final String to;
        public final boolean showSales;
        public final boolean showProfit;

        public QueryParams(String period, String from, String to, boolean showSales, boolean showProfit) {
            this.isSupported = true;
            this.unsupportedMessage = null;
            this.period = period;
            this.from = from;
            this.to = to;
            this.showSales = showSales;
            this.showProfit = showProfit;
        }

        public QueryParams(boolean isSupported, String unsupportedMessage) {
            this.isSupported = isSupported;
            this.unsupportedMessage = unsupportedMessage;
            this.period = "today";
            this.from = null;
            this.to = null;
            this.showSales = false;
            this.showProfit = false;
        }
    }

    public static QueryParams parse(String rawText) {
        String spokenText = Objects.requireNonNullElse(rawText, "");

        // Normalize text and separate numbers and letters (e.g. "7november" -> "7 november")
        String clean = spokenText.toLowerCase(Locale.ROOT)
                .replaceAll("(?<=\\d)(?=[a-zA-Z])|(?<=[a-zA-Z])(?=\\d)", " ")
                .replaceAll("[^a-z0-9\\s]", " ")
                .replaceAll("\\s+", " ")
                .trim();

        // 1. Check for unsupported query topics
        if (clean.contains("stock") || clean.contains("inventory") || clean.contains("product")) {
            return new QueryParams(false, "Stock and product inventory reports are not supported yet. Please ask for sales or profit reports.");
        }
        if (clean.contains("customer") || clean.contains("supplier") || clean.contains("employee")) {
            return new QueryParams(false, "Customer and supplier reports are not supported yet. Please ask for sales or profit reports.");
        }

        boolean hasProfit = clean.contains("profit");
        boolean hasSales = clean.contains("sales") || clean.contains("sale") || !hasProfit;

        LocalDate today = LocalDate.now();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

        // 2. Check for "last N days" / "past N days"
        Pattern lastNDaysPattern = Pattern.compile("\\b(?:last|past)\\s+(\\d{1,3})\\s*days?\\b");
        Matcher nDaysMatcher = lastNDaysPattern.matcher(clean);
        if (nDaysMatcher.find()) {
            String daysStr = nDaysMatcher.group(1);
            if (daysStr != null) {
                int days = Integer.parseInt(daysStr);
                LocalDate start = today.minusDays(Math.max(0, days - 1));
                return new QueryParams("daily", start.format(fmt), today.format(fmt), hasSales, hasProfit);
            }
        }

        // 3. Check relative periods
        if (clean.contains("yesterday") || clean.contains("yestaerday")) {
            return new QueryParams("yesterday", null, null, hasSales, hasProfit);
        }
        if (clean.contains("last month") || clean.contains("last months")) {
            return new QueryParams("last-month", null, null, hasSales, hasProfit);
        }
        if (clean.contains("this month") || clean.contains("this months")) {
            return new QueryParams("this-month", null, null, hasSales, hasProfit);
        }
        if (clean.contains("last week") || clean.contains("last weeks") || clean.contains("previous week")) {
            return calculateSaturdayWeek(today, true, hasSales, hasProfit, fmt);
        }
        if (clean.contains("this week") || clean.contains("this weeks")) {
            return calculateSaturdayWeek(today, false, hasSales, hasProfit, fmt);
        }
        if (clean.contains("last year") || clean.contains("last years")) {
            int lastYear = today.getYear() - 1;
            LocalDate start = LocalDate.of(lastYear, 1, 1);
            LocalDate end = LocalDate.of(lastYear, 12, 31);
            return new QueryParams("daily", start.format(fmt), end.format(fmt), hasSales, hasProfit);
        }
        if (clean.contains("this year") || clean.contains("this years")) {
            int currentYear = today.getYear();
            LocalDate start = LocalDate.of(currentYear, 1, 1);
            return new QueryParams("daily", start.format(fmt), today.format(fmt), hasSales, hasProfit);
        }

        // 4. Check for date range with " to ", " until ", or " through "
        if (clean.contains(" to ") || clean.contains(" until ") || clean.contains(" through ")) {
            String splitRegex = "\\s+(to|until|through)\\s+";
            String[] parts = clean.split(splitRegex, 2);

            LocalDate startDate = extractDate(parts[0], today);
            LocalDate endDateCandidate = extractDate(parts[1], startDate != null ? startDate : today);

            if (startDate != null && endDateCandidate == null && startDate.isBefore(today)) {
                endDateCandidate = today;
            }

            if (startDate != null && endDateCandidate != null) {
                return new QueryParams(
                        "daily",
                        startDate.format(fmt),
                        endDateCandidate.format(fmt),
                        hasSales,
                        hasProfit
                );
            }
        }

        // 5. Check Full Month + Year (e.g. "september 26", "november 2026", "december 26")
        Pattern monthYearPattern = Pattern.compile(
                "\\b(january|february|march|april|may|june|july|august|september|october|november|december|jan|feb|mar|apr|jun|jul|aug|sep|sept|oct|nov|dec)\\s+(\\d{2,4})\\b"
        );
        Matcher myMatcher = monthYearPattern.matcher(clean);
        if (myMatcher.find()) {
            String monthStr = myMatcher.group(1);
            String yearStr = myMatcher.group(2);
            if (monthStr != null && yearStr != null) {
                int month = monthToNumber(monthStr);
                if (month != -1) {
                    int rawYear = Integer.parseInt(yearStr);
                    int year = rawYear < 100 ? 2000 + rawYear : rawYear;
                    LocalDate start = LocalDate.of(year, month, 1);
                    LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
                    return new QueryParams("daily", start.format(fmt), end.format(fmt), hasSales, hasProfit);
                }
            }
        }

        // 6. Check single explicit date (e.g., "7 november 26" or "7th november")
        LocalDate singleDate = extractDate(clean, today);
        if (singleDate != null) {
            return new QueryParams(
                    "daily",
                    singleDate.format(fmt),
                    singleDate.format(fmt),
                    hasSales,
                    hasProfit
            );
        }

        // 7. Check standalone Month name (e.g., "september", "november", "december")
        Pattern monthAlonePattern = Pattern.compile(
                "\\b(january|february|march|april|may|june|july|august|september|october|november|december|jan|feb|mar|apr|jun|jul|aug|sep|sept|oct|nov|dec)\\b"
        );
        Matcher maMatcher = monthAlonePattern.matcher(clean);
        if (maMatcher.find()) {
            String monthStr = maMatcher.group(1);
            if (monthStr != null) {
                int month = monthToNumber(monthStr);
                if (month != -1) {
                    int year = LocalDate.now().getYear();
                    LocalDate start = LocalDate.of(year, month, 1);
                    LocalDate end = start.withDayOfMonth(start.lengthOfMonth());
                    return new QueryParams("daily", start.format(fmt), end.format(fmt), hasSales, hasProfit);
                }
            }
        }

        return new QueryParams("today", null, null, hasSales, hasProfit);
    }

    private static QueryParams calculateSaturdayWeek(LocalDate today, boolean isLastWeek, boolean hasSales, boolean hasProfit, DateTimeFormatter fmt) {
        // DayOfWeek in Java: Monday=1, Tuesday=2, Wednesday=3, Thursday=4, Friday=5, Saturday=6, Sunday=7
        int dayOfWeek = today.getDayOfWeek().getValue();
        int daysToSat = (dayOfWeek % 7) == 6 ? 0 : ((dayOfWeek + 1) % 7);

        LocalDate currentWeekSat = today.minusDays(daysToSat);
        LocalDate weekStart = isLastWeek ? currentWeekSat.minusDays(7) : currentWeekSat;
        LocalDate weekEnd = isLastWeek ? weekStart.plusDays(6) : (today.isBefore(weekStart.plusDays(6)) ? today : weekStart.plusDays(6));

        return new QueryParams("daily", weekStart.format(fmt), weekEnd.format(fmt), hasSales, hasProfit);
    }

    private static LocalDate extractDate(String part, LocalDate fallback) {
        if (part == null || part.isEmpty()) return null;

        // Pattern 1: Day Month Year (e.g. 7 november 26, 7th november 2026, 7 nov)
        Pattern pattern1 = Pattern.compile(
                "\\b(\\d{1,2})(?:st|nd|rd|th)?\\s+([a-z]+)(?:\\s+(\\d{2,4}))?\\b"
        );
        Matcher m1 = pattern1.matcher(part);
        if (m1.find()) {
            String dayStr = m1.group(1);
            String monthStr = m1.group(2);
            String yearStr = m1.group(3);

            if (dayStr != null && monthStr != null) {
                int day = Integer.parseInt(dayStr);
                int month = monthToNumber(monthStr);
                if (month != -1) {
                    int year = fallback.getYear();
                    if (yearStr != null) {
                        int rawYear = Integer.parseInt(yearStr);
                        year = rawYear < 100 ? 2000 + rawYear : rawYear;
                    }
                    try {
                        return LocalDate.of(year, month, day);
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        // Pattern 2: Month Day Year (e.g. november 7 26, november 7th 2026, nov 7)
        Pattern pattern2 = Pattern.compile(
                "\\b([a-z]+)\\s+(\\d{1,2})(?:st|nd|rd|th)?(?:\\s+(\\d{2,4}))?\\b"
        );
        Matcher m2 = pattern2.matcher(part);
        if (m2.find()) {
            String monthStr = m2.group(1);
            String dayStr = m2.group(2);
            String yearStr = m2.group(3);

            if (monthStr != null && dayStr != null) {
                int month = monthToNumber(monthStr);
                if (month != -1) {
                    int day = Integer.parseInt(dayStr);
                    int year = fallback.getYear();
                    if (yearStr != null) {
                        int rawYear = Integer.parseInt(yearStr);
                        year = rawYear < 100 ? 2000 + rawYear : rawYear;
                    }
                    try {
                        return LocalDate.of(year, month, day);
                    } catch (Exception ignored) {
                    }
                }
            }
        }

        // Pattern 3: YYYY-MM-DD or YYYY MM DD
        Pattern pattern3 = Pattern.compile("\\b(\\d{4})[\\s\\-](\\d{1,2})[\\s\\-](\\d{1,2})\\b");
        Matcher m3 = pattern3.matcher(part);
        if (m3.find()) {
            String yStr = m3.group(1);
            String mStr = m3.group(2);
            String dStr = m3.group(3);

            if (yStr != null && mStr != null && dStr != null) {
                int year = Integer.parseInt(yStr);
                int month = Integer.parseInt(mStr);
                int day = Integer.parseInt(dStr);
                try {
                    return LocalDate.of(year, month, day);
                } catch (Exception ignored) {
                }
            }
        }

        return null;
    }

    private static int monthToNumber(String monthStr) {
        if (monthStr == null) return -1;
        String m = monthStr.toLowerCase(Locale.ROOT);
        if (m.startsWith("jan")) return 1;
        if (m.startsWith("feb")) return 2;
        if (m.startsWith("mar")) return 3;
        if (m.startsWith("apr")) return 4;
        if (m.startsWith("may")) return 5;
        if (m.startsWith("jun")) return 6;
        if (m.startsWith("jul")) return 7;
        if (m.startsWith("aug")) return 8;
        if (m.startsWith("sep")) return 9;
        if (m.startsWith("oct")) return 10;
        if (m.startsWith("nov")) return 11;
        if (m.startsWith("dec")) return 12;
        return -1;
    }
}
