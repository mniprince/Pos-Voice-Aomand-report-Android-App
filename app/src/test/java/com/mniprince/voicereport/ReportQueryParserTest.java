package com.mniprince.voicereport;

import org.junit.Test;
import java.time.LocalDate;
import static org.junit.Assert.*;

public class ReportQueryParserTest {

    @Test
    public void testTodaySalesAndProfit() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show todays sales report/ profit");
        assertTrue(params.isSupported);
        assertEquals("today", params.period);
        assertNull(params.from);
        assertNull(params.to);
        assertTrue(params.showSales);
        assertTrue(params.showProfit);
    }

    @Test
    public void testYesterdaySalesAndProfit() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show yestaerdays sales report/ profit");
        assertTrue(params.isSupported);
        assertEquals("yesterday", params.period);
        assertNull(params.from);
        assertNull(params.to);
        assertTrue(params.showSales);
        assertTrue(params.showProfit);
    }

    @Test
    public void testLastMonthSalesAndProfit() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show last months sales report and profit");
        assertTrue(params.isSupported);
        assertEquals("last-month", params.period);
        assertNull(params.from);
        assertNull(params.to);
        assertTrue(params.showSales);
        assertTrue(params.showProfit);
    }

    @Test
    public void testThisMonthSalesAndProfit() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show this months sales report and profit");
        assertTrue(params.isSupported);
        assertEquals("this-month", params.period);
        assertNull(params.from);
        assertNull(params.to);
        assertTrue(params.showSales);
        assertTrue(params.showProfit);
    }

    @Test
    public void testLastYearSalesReport() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show last year sales report");
        assertTrue(params.isSupported);
        assertEquals("daily", params.period);
        int lastYear = LocalDate.now().getYear() - 1;
        assertEquals(lastYear + "-01-01", params.from);
        assertEquals(lastYear + "-12-31", params.to);
        assertTrue(params.showSales);
    }

    @Test
    public void testLastWeekSaturdayToFriday() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show last week report");
        assertTrue(params.isSupported);
        assertEquals("daily", params.period);
        assertNotNull(params.from);
        assertNotNull(params.to);

        // If reference date is Tuesday 2026-12-08, last week is 2026-11-28 to 2026-12-04
        LocalDate today = LocalDate.now();
        int dayOfWeek = today.getDayOfWeek().getValue();
        int daysToSat = (dayOfWeek % 7) == 6 ? 0 : ((dayOfWeek + 1) % 7);
        LocalDate currentWeekSat = today.minusDays(daysToSat);
        LocalDate expectedStart = currentWeekSat.minusDays(7);
        LocalDate expectedEnd = expectedStart.plusDays(6);

        assertEquals(expectedStart.toString(), params.from);
        assertEquals(expectedEnd.toString(), params.to);
    }

    @Test
    public void testLast15Days() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show last 15 days sales report");
        assertTrue(params.isSupported);
        assertEquals("daily", params.period);
        LocalDate today = LocalDate.now();
        assertEquals(today.minusDays(14).toString(), params.from);
        assertEquals(today.toString(), params.to);
    }

    @Test
    public void testLast30Days() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show last 30 days sales report");
        assertTrue(params.isSupported);
        assertEquals("daily", params.period);
        LocalDate today = LocalDate.now();
        assertEquals(today.minusDays(29).toString(), params.from);
        assertEquals(today.toString(), params.to);
    }

    @Test
    public void testFullMonthQueries() {
        ReportQueryParser.QueryParams paramsSep = ReportQueryParser.parse("hi prime pos, show september 26 sales report and profit");
        assertTrue(paramsSep.isSupported);
        assertEquals("daily", paramsSep.period);
        assertEquals("2026-09-01", paramsSep.from);
        assertEquals("2026-09-30", paramsSep.to);

        ReportQueryParser.QueryParams paramsNov = ReportQueryParser.parse("hi prime pos, show november 26 sales report and profit");
        assertTrue(paramsNov.isSupported);
        assertEquals("daily", paramsNov.period);
        assertEquals("2026-11-01", paramsNov.from);
        assertEquals("2026-11-30", paramsNov.to);

        ReportQueryParser.QueryParams paramsDec = ReportQueryParser.parse("hi prime pos, show december 26 sales report and profit");
        assertTrue(paramsDec.isSupported);
        assertEquals("daily", paramsDec.period);
        assertEquals("2026-12-01", paramsDec.from);
        assertEquals("2026-12-31", paramsDec.to);
    }

    @Test
    public void testProductStockUnsupported() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, ask for product stock");
        assertFalse(params.isSupported);
        assertNotNull(params.unsupportedMessage);
    }

    @Test
    public void testDateRangeQuery() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos, show 7november 26 to 27 novembers sales report and profit");
        assertTrue(params.isSupported);
        assertEquals("daily", params.period);
        assertEquals("2026-11-07", params.from);
        assertEquals("2026-11-27", params.to);
        assertTrue(params.showSales);
        assertTrue(params.showProfit);
    }

    @Test
    public void testProfitOnlyQuery() {
        ReportQueryParser.QueryParams params = ReportQueryParser.parse("hi prime pos show today profit");
        assertTrue(params.isSupported);
        assertEquals("today", params.period);
        assertFalse(params.showSales);
        assertTrue(params.showProfit);
    }
}
