package com.posapp.util;

import com.posapp.AppContext;
import com.posapp.model.Sale;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExcelExportService {

    // ── Palette (package-private so Styles can reference them) ───────────────
    static final byte[] COL_BROWN  = {(byte)101, (byte) 67, (byte) 33};
    static final byte[] COL_GREEN  = {(byte) 76, (byte)175, (byte) 80};
    static final byte[] COL_BLUE   = {(byte) 33, (byte)150, (byte)243};
    static final byte[] COL_ORANGE = {(byte)255, (byte)152, (byte)  0};
    static final byte[] COL_WHITE  = {(byte)255, (byte)255, (byte)255};
    static final byte[] COL_LIGHT  = {(byte)245, (byte)245, (byte)245};
    static final byte[] COL_DARK   = {(byte) 33, (byte) 33, (byte) 33};
    static final byte[] COL_GREY   = {(byte)200, (byte)200, (byte)200};

    private final AppContext context;

    public ExcelExportService(AppContext context) {
        this.context = context;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    public void exportDaily(LocalDate date, String outputPath) throws Exception {
        String title = "Daily Sales Report \u2013 " + date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"));
        List<Sale> sales = context.getReportController().getSalesByDate(date);
        List<Map<String, Object>> popular = context.getReportController()
            .getPopularProductsByDateRange(date, date, 10);
        writeWorkbook(outputPath, title, buildSummary(sales), sales, popular);
    }

    public void exportMonthly(int year, int month, String outputPath) throws Exception {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end   = start.withDayOfMonth(start.lengthOfMonth());
        String title = "Monthly Sales Report \u2013 " + start.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        List<Sale> sales = context.getReportController().getSalesByDateRange(start, end);
        List<Map<String, Object>> popular = context.getReportController()
            .getPopularProductsByDateRange(start, end, 10);
        writeWorkbook(outputPath, title, buildSummary(sales), sales, popular);
    }

    public void exportYearly(int year, String outputPath) throws Exception {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end   = LocalDate.of(year, 12, 31);
        String title = "Yearly Sales Report \u2013 " + year;
        List<Sale> sales = context.getReportController().getSalesByDateRange(start, end);
        List<Map<String, Object>> popular = context.getReportController()
            .getPopularProductsByDateRange(start, end, 10);
        writeWorkbook(outputPath, title, buildSummary(sales), sales, popular);
    }

    public void exportCustomRange(LocalDate from, LocalDate to, String outputPath) throws Exception {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d, yyyy");
        String title = "Sales Report  " + from.format(fmt) + "  \u2192  " + to.format(fmt);
        List<Sale> sales = context.getReportController().getSalesByDateRange(from, to);
        List<Map<String, Object>> popular = context.getReportController()
            .getPopularProductsByDateRange(from, to, 10);
        writeWorkbook(outputPath, title, buildSummary(sales), sales, popular);
    }

    // ── Workbook ──────────────────────────────────────────────────────────────

    private void writeWorkbook(String path, String title,
                               Map<String, Object> summary,
                               List<Sale> sales,
                               List<Map<String, Object>> popular) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             FileOutputStream out = new FileOutputStream(path)) {
            Styles st = new Styles(wb);
            buildSummarySheet(wb, st, title, summary);
            buildTransactionsSheet(wb, st, sales);
            buildPopularSheet(wb, st, popular);
            wb.write(out);
        }
    }

    // ── Summary sheet ─────────────────────────────────────────────────────────

    private static void buildSummarySheet(XSSFWorkbook wb, Styles st,
                                          String title, Map<String, Object> summary) {
        Sheet sheet = wb.createSheet("Summary");
        sheet.setColumnWidth(0, 28 * 256);
        sheet.setColumnWidth(1, 22 * 256);

        int rowIdx = 0;

        Row titleRow = sheet.createRow(rowIdx++);
        titleRow.setHeightInPoints(36);
        Cell tc = titleRow.createCell(0);
        tc.setCellValue(title);
        tc.setCellStyle(st.title);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

        Row genRow = sheet.createRow(rowIdx++);
        Cell gc = genRow.createCell(0);
        gc.setCellValue("Generated: " + LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy")));
        gc.setCellStyle(st.small);

        rowIdx++; // spacer

        byte[][] kpiColors = {COL_GREEN, COL_BLUE, COL_ORANGE, COL_BROWN};
        String[] kpiLabels = {"Total Revenue", "Total Transactions", "Average Sale Value", "Largest Sale"};
        String[] kpiKeys   = {"total", "count", "avg", "max"};
        boolean[] isCurrency = {true, false, true, true};

        for (int i = 0; i < kpiLabels.length; i++) {
            Row r = sheet.createRow(rowIdx++);
            r.setHeightInPoints(28);

            Cell label = r.createCell(0);
            label.setCellValue(kpiLabels[i]);
            label.setCellStyle(st.kpiLabel(wb, kpiColors[i]));

            Cell value = r.createCell(1);
            Object val = summary.get(kpiKeys[i]);
            if (isCurrency[i] && val instanceof BigDecimal) {
                value.setCellValue(((BigDecimal) val).doubleValue());
                value.setCellStyle(st.kpiCurrency(wb, kpiColors[i]));
            } else if (val instanceof Number) {
                value.setCellValue(((Number) val).doubleValue());
                value.setCellStyle(st.kpiNumber(wb, kpiColors[i]));
            } else {
                value.setCellValue(val != null ? val.toString() : "-");
                value.setCellStyle(st.kpiNumber(wb, kpiColors[i]));
            }
            rowIdx++; // gap
        }
    }

    // ── Transactions sheet ────────────────────────────────────────────────────

    private static void buildTransactionsSheet(XSSFWorkbook wb, Styles st, List<Sale> sales) {
        Sheet sheet = wb.createSheet("Transactions");
        int[] widths = {18, 18, 10, 14, 14, 14, 14};
        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i] * 256);

        Row hdr = sheet.createRow(0);
        hdr.setHeightInPoints(22);
        String[] cols = {"Invoice #", "Date & Time", "Items", "Subtotal", "Tax", "Total", "Payment"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = hdr.createCell(i);
            c.setCellValue(cols[i]);
            c.setCellStyle(st.tableHeader);
        }

        SimpleDateFormat dtf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        int rowIdx = 1;
        boolean odd = true;
        for (Sale sale : sales) {
            Row r = sheet.createRow(rowIdx++);
            r.setHeightInPoints(18);
            CellStyle base = odd ? st.rowOdd : st.rowEven;
            CellStyle curr = odd ? st.rowOddCurrency : st.rowEvenCurrency;

            setStr(r, 0, sale.getInvoiceNumber(), base);
            setStr(r, 1, sale.getSaleTime() != null ? dtf.format(sale.getSaleTime()) : "", base);
            setNum(r, 2, sale.getItemCount(), base);
            setDec(r, 3, sale.getSubtotal(), curr);
            setDec(r, 4, sale.getTax(), curr);
            setDec(r, 5, sale.getTotal(), curr);
            setStr(r, 6, sale.getPaymentMethod() != null ? sale.getPaymentMethod().toUpperCase() : "", base);
            odd = !odd;
        }

        if (!sales.isEmpty()) {
            Row tot = sheet.createRow(rowIdx);
            tot.setHeightInPoints(22);
            setStr(tot, 0, "TOTAL", st.totalLabel);
            setNum(tot, 2, sales.stream().mapToInt(Sale::getItemCount).sum(), st.totalNumber);
            Cell c3 = tot.createCell(3); c3.setCellStyle(st.totalCurrency);
            Cell c4 = tot.createCell(4); c4.setCellStyle(st.totalCurrency);
            Cell c5 = tot.createCell(5); c5.setCellStyle(st.totalCurrency);
            c3.setCellFormula("SUM(D2:D" + rowIdx + ")");
            c4.setCellFormula("SUM(E2:E" + rowIdx + ")");
            c5.setCellFormula("SUM(F2:F" + rowIdx + ")");
        }

        sheet.createFreezePane(0, 1);
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, 6));
    }

    // ── Popular products sheet ────────────────────────────────────────────────

    private static void buildPopularSheet(XSSFWorkbook wb, Styles st,
                                          List<Map<String, Object>> popular) {
        Sheet sheet = wb.createSheet("Popular Products");
        int[] widths = {8, 30, 14, 16};
        for (int i = 0; i < widths.length; i++) sheet.setColumnWidth(i, widths[i] * 256);

        Row hdr = sheet.createRow(0);
        hdr.setHeightInPoints(22);
        String[] cols = {"Rank", "Product", "Qty Sold", "Revenue"};
        for (int i = 0; i < cols.length; i++) {
            Cell c = hdr.createCell(i);
            c.setCellValue(cols[i]);
            c.setCellStyle(st.tableHeader);
        }

        int rowIdx = 1;
        boolean odd = true;
        for (Map<String, Object> p : popular) {
            Row r = sheet.createRow(rowIdx);
            r.setHeightInPoints(18);
            CellStyle base = odd ? st.rowOdd : st.rowEven;
            CellStyle curr = odd ? st.rowOddCurrency : st.rowEvenCurrency;

            setNum(r, 0, rowIdx, base);
            setStr(r, 1, String.valueOf(p.get("product_name")), base);
            Object qty = p.get("total_quantity");
            setNum(r, 2, qty instanceof Number ? ((Number) qty).intValue() : 0, base);
            setDec(r, 3, (BigDecimal) p.get("total_revenue"), curr);
            rowIdx++;
            odd = !odd;
        }

        sheet.createFreezePane(0, 1);
    }

    // ── Cell helpers ──────────────────────────────────────────────────────────

    private static void setStr(Row row, int col, String val, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(val != null ? val : "");
        c.setCellStyle(style);
    }

    private static void setNum(Row row, int col, double val, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(val);
        c.setCellStyle(style);
    }

    private static void setDec(Row row, int col, BigDecimal val, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(val != null ? val.doubleValue() : 0.0);
        c.setCellStyle(style);
    }

    // ── Summary builder ───────────────────────────────────────────────────────

    private static Map<String, Object> buildSummary(List<Sale> sales) {
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal max   = BigDecimal.ZERO;
        for (Sale s : sales) {
            if (s.getTotal() != null) {
                total = total.add(s.getTotal());
                if (s.getTotal().compareTo(max) > 0) max = s.getTotal();
            }
        }
        int count = sales.size();
        BigDecimal avg = count > 0
            ? total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", total);
        m.put("count", count);
        m.put("avg",   avg);
        m.put("max",   max);
        return m;
    }

    // ── XSSFColor factory ─────────────────────────────────────────────────────

    static XSSFColor xc(byte[] rgb) {
        return new XSSFColor(rgb, null);
    }

    // ── Styles ────────────────────────────────────────────────────────────────

    static class Styles {

        final CellStyle title, small, tableHeader;
        final CellStyle rowOdd, rowEven, rowOddCurrency, rowEvenCurrency;
        final CellStyle totalLabel, totalNumber, totalCurrency;

        Styles(XSSFWorkbook wb) {
            DataFormat df  = wb.createDataFormat();
            short currFmt  = df.getFormat("$#,##0.00");

            // Title
            XSSFCellStyle s0 = wb.createCellStyle();
            XSSFFont tf = wb.createFont();
            tf.setBold(true);
            tf.setFontHeightInPoints((short) 18);
            tf.setColor(xc(COL_BROWN));
            s0.setFont(tf);
            s0.setVerticalAlignment(VerticalAlignment.CENTER);
            title = s0;

            // Small / generated-at
            XSSFCellStyle s1 = wb.createCellStyle();
            XSSFFont sf = wb.createFont();
            sf.setFontHeightInPoints((short) 10);
            sf.setItalic(true);
            sf.setColor(xc(new byte[]{(byte)150,(byte)150,(byte)150}));
            s1.setFont(sf);
            small = s1;

            // Table header
            XSSFCellStyle s2 = wb.createCellStyle();
            s2.setFillForegroundColor(xc(COL_BROWN));
            s2.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFFont hf = wb.createFont();
            hf.setBold(true);
            hf.setColor(xc(COL_WHITE));
            hf.setFontHeightInPoints((short) 11);
            s2.setFont(hf);
            s2.setAlignment(HorizontalAlignment.CENTER);
            s2.setVerticalAlignment(VerticalAlignment.CENTER);
            borders(s2, BorderStyle.THIN, xc(COL_BROWN));
            tableHeader = s2;

            // Data rows
            rowOdd          = makeRow(wb, COL_LIGHT, currFmt, false);
            rowEven         = makeRow(wb, COL_WHITE, currFmt, false);
            rowOddCurrency  = makeRow(wb, COL_LIGHT, currFmt, true);
            rowEvenCurrency = makeRow(wb, COL_WHITE, currFmt, true);

            // Total row
            XSSFCellStyle tl = wb.createCellStyle();
            tl.setFillForegroundColor(xc(COL_DARK));
            tl.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFFont tlf = wb.createFont();
            tlf.setBold(true);
            tlf.setColor(xc(COL_WHITE));
            tl.setFont(tlf);
            tl.setAlignment(HorizontalAlignment.LEFT);
            tl.setVerticalAlignment(VerticalAlignment.CENTER);
            borders(tl, BorderStyle.MEDIUM, xc(COL_DARK));
            totalLabel = tl;

            XSSFCellStyle tn = wb.createCellStyle();
            tn.cloneStyleFrom(tl);
            tn.setAlignment(HorizontalAlignment.RIGHT);
            totalNumber = tn;

            XSSFCellStyle tc2 = wb.createCellStyle();
            tc2.cloneStyleFrom(tn);
            tc2.setDataFormat(currFmt);
            totalCurrency = tc2;
        }

        CellStyle kpiLabel(XSSFWorkbook wb, byte[] rgb) {
            XSSFCellStyle s = wb.createCellStyle();
            s.setFillForegroundColor(xc(rgb));
            s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFFont f = wb.createFont();
            f.setBold(true);
            f.setColor(xc(COL_WHITE));
            f.setFontHeightInPoints((short) 12);
            s.setFont(f);
            s.setAlignment(HorizontalAlignment.LEFT);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            borders(s, BorderStyle.THIN, xc(COL_WHITE));
            return s;
        }

        CellStyle kpiCurrency(XSSFWorkbook wb, byte[] rgb) {
            XSSFCellStyle s = wb.createCellStyle();
            s.setFillForegroundColor(xc(rgb));
            s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFFont f = wb.createFont();
            f.setBold(true);
            f.setColor(xc(COL_WHITE));
            f.setFontHeightInPoints((short) 14);
            s.setFont(f);
            s.setAlignment(HorizontalAlignment.RIGHT);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            s.setDataFormat(wb.createDataFormat().getFormat("$#,##0.00"));
            borders(s, BorderStyle.THIN, xc(COL_WHITE));
            return s;
        }

        CellStyle kpiNumber(XSSFWorkbook wb, byte[] rgb) {
            XSSFCellStyle s = wb.createCellStyle();
            s.setFillForegroundColor(xc(rgb));
            s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            XSSFFont f = wb.createFont();
            f.setBold(true);
            f.setColor(xc(COL_WHITE));
            f.setFontHeightInPoints((short) 14);
            s.setFont(f);
            s.setAlignment(HorizontalAlignment.RIGHT);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            borders(s, BorderStyle.THIN, xc(COL_WHITE));
            return s;
        }

        private static XSSFCellStyle makeRow(XSSFWorkbook wb, byte[] bg,
                                             short currFmt, boolean currency) {
            XSSFCellStyle s = wb.createCellStyle();
            s.setFillForegroundColor(xc(bg));
            s.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            s.setVerticalAlignment(VerticalAlignment.CENTER);
            if (currency) {
                s.setDataFormat(currFmt);
                s.setAlignment(HorizontalAlignment.RIGHT);
            }
            borders(s, BorderStyle.THIN, xc(COL_GREY));
            return s;
        }

        private static void borders(XSSFCellStyle s, BorderStyle bs, XSSFColor color) {
            s.setBorderTop(bs);    s.setTopBorderColor(color);
            s.setBorderBottom(bs); s.setBottomBorderColor(color);
            s.setBorderLeft(bs);   s.setLeftBorderColor(color);
            s.setBorderRight(bs);  s.setRightBorderColor(color);
        }
    }
}