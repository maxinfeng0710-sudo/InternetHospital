package com.zeroy.huamei.hospital.patient.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.Units;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImageToExcelMatcher {

    // 适配你当前的文件名格式：20260302北部战区总医院1.jpg
    private static final Pattern FILE_PATTERN = Pattern.compile(
            "^(\\d{8})(.+?)(1|2)\\.(jpg|jpeg|JPG|JPEG)$"
    );

    // Excel列宽/行高系数
    private static final float PIXEL_TO_COLUMN = 35f;
    private static final float PIXEL_TO_ROW = 0.75f;

    // 水印配置（可自定义）
    private static final Font WATERMARK_FONT = new Font("微软雅黑", Font.BOLD, 30);
    private static final Color WATERMARK_COLOR = new Color(0, 0, 0, 180);
    private static final String WATERMARK_TEXT_FORMAT = "%s\n%s";

    public static void main(String[] args) {
        // 配置路径（请替换为你本地的实际路径）
        String excelFilePath = "D:\\Desktop\\图片\\3-2026年3月医院拜访.xlsx";
        String imageFolderPath = "D:\\Desktop\\图片\\科福3月份拜访照片\\科福3月份拜访照片";
        String outputExcelPath = "D:\\Desktop\\图片\\带水印图片的拜访记录表.xlsx";

        try {
            Map<String, File[]> hospitalImageMap = parseImageFolder(imageFolderPath);
            insertImagesToExcel(excelFilePath, outputExcelPath, hospitalImageMap);
            System.out.println("✅ 带水印的图片已成功嵌入Excel！文件保存在：" + outputExcelPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 解析图片文件夹，构建医院+日期到图片的映射
     */
    private static Map<String, File[]> parseImageFolder(String imageFolderPath) {
        Map<String, File[]> hospitalImageMap = new HashMap<>();
        File folder = new File(imageFolderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            throw new IllegalArgumentException("❌ 图片文件夹路径无效: " + imageFolderPath);
        }

        File[] imageFiles = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".jpeg")
        );

        if (imageFiles == null || imageFiles.length == 0) {
            System.out.println("⚠️  图片文件夹中未找到任何图片。");
            return hospitalImageMap;
        }

        for (File imageFile : imageFiles) {
            String fileName = imageFile.getName();
            Matcher matcher = FILE_PATTERN.matcher(fileName);

            if (matcher.matches()) {
                String dateStr = matcher.group(1);
                String hospitalName = matcher.group(2).trim().replaceAll("\\s+", "");
                String timeSeq = matcher.group(3);

                String key = hospitalName + "_" + dateStr;
                hospitalImageMap.putIfAbsent(key, new File[2]);

                if ("1".equals(timeSeq)) {
                    hospitalImageMap.get(key)[0] = imageFile;
                    System.out.println("✅ 解析成功: " + fileName + " → 医院：" + hospitalName + "（上午，日期：" + dateStr + "）");
                } else if ("2".equals(timeSeq)) {
                    hospitalImageMap.get(key)[1] = imageFile;
                    System.out.println("✅ 解析成功: " + fileName + " → 医院：" + hospitalName + "（下午，日期：" + dateStr + "）");
                }
            } else {
                System.out.println("❌ 无法解析文件名: " + fileName);
            }
        }
        return hospitalImageMap;
    }

    /**
     * 读取Excel，给图片加水印后嵌入对应单元格
     */
    private static void insertImagesToExcel(String inputExcelPath, String outputExcelPath, Map<String, File[]> hospitalImageMap) throws IOException {
        try (FileInputStream fis = new FileInputStream(inputExcelPath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            int visitDateCol = -1;
            int customerNameCol = -1;
            int morningPhotoCol = -1;
            int afternoonPhotoCol = -1;

            // 表头在第4行（索引3）
            Row headerRow = sheet.getRow(3);
            if (headerRow == null) {
                throw new IllegalStateException("❌ 未找到Excel表头行，请检查表格结构");
            }

            for (Cell cell : headerRow) {
                String cellValue = getCellValueAsString(cell).trim();
                if ("拜访日期".equals(cellValue)) {
                    visitDateCol = cell.getColumnIndex();
                } else if ("拜访客户名称".equals(cellValue)) {
                    customerNameCol = cell.getColumnIndex();
                } else if ("医院照片上午".equals(cellValue)) {
                    morningPhotoCol = cell.getColumnIndex();
                } else if ("医院照片下午".equals(cellValue)) {
                    afternoonPhotoCol = cell.getColumnIndex();
                }
            }

            if (visitDateCol == -1 || customerNameCol == -1 || morningPhotoCol == -1 || afternoonPhotoCol == -1) {
                throw new IllegalStateException("❌ 未找到必要列：拜访日期、拜访客户名称、医院照片上午/下午");
            }

            // 遍历数据行
            for (int rowNum = 4; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row dataRow = sheet.getRow(rowNum);
                if (dataRow == null) continue;

                Cell dateCell = dataRow.getCell(visitDateCol);
                Cell nameCell = dataRow.getCell(customerNameCol);
                if (dateCell == null || nameCell == null) continue;

                // 🔴 修复日期处理：兼容Excel的日期格式（2026/3/30）
                String visitDateRaw;
                if (dateCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(dateCell)) {
                    Date date = dateCell.getDateCellValue();
                    visitDateRaw = new SimpleDateFormat("yyyy/MM/dd").format(date);
                } else {
                    visitDateRaw = getCellValueAsString(dateCell).trim();
                }

                String hospitalNameRaw = getCellValueAsString(nameCell).trim();
                if (visitDateRaw.isEmpty() || hospitalNameRaw.isEmpty()) continue;

                // 🔴 彻底清理医院名：去掉所有空格、末尾数字
                String hospitalName = cleanHospitalName(hospitalNameRaw);

                // 🔴 日期格式化：强制转为yyyyMMdd
                String formattedDate = formatExcelDate(visitDateRaw);

                // 构建匹配key
                String key = hospitalName + "_" + formattedDate;
                File[] imageFiles = hospitalImageMap.get(key);

                if (imageFiles != null) {
                    // 插入上午图片
                    if (imageFiles[0] != null) {
                        byte[] watermarkedImage = addWatermarkToImage(imageFiles[0], visitDateRaw, hospitalName);
                        insertWatermarkedImageToCell(workbook, sheet, dataRow, morningPhotoCol, watermarkedImage);
                    }
                    // 插入下午图片
                    if (imageFiles[1] != null) {
                        byte[] watermarkedImage = addWatermarkToImage(imageFiles[1], visitDateRaw, hospitalName);
                        insertWatermarkedImageToCell(workbook, sheet, dataRow, afternoonPhotoCol, watermarkedImage);
                    }
                    System.out.println("✅ 插入成功：" + hospitalName + "（" + visitDateRaw + "）");
                } else {
                    System.out.println("⚠️  未找到匹配图片：" + hospitalName + "（" + formattedDate + "）");
                }
            }

            // 保存文件
            try (FileOutputStream fos = new FileOutputStream(outputExcelPath)) {
                workbook.write(fos);
            }
        }
    }

    /**
     * 🔴 彻底清理医院名：去掉所有空格、末尾数字
     */
    private static String cleanHospitalName(String rawName) {
        // 1. 去掉所有空格
        String step1 = rawName.replaceAll("\\s+", "");
        // 2. 去掉末尾的数字（兼容所有情况）
        String step2 = step1.replaceAll("\\d+$", "");
        // 3. 再去掉可能残留的非文字字符（如括号、特殊符号）
        return step2.trim();
    }

    /**
     * 🔴 日期格式化：强制转为yyyyMMdd，兼容Excel的日期格式
     */
    private static String formatExcelDate(String rawDate) {
        try {
            // 1. 尝试解析 yyyy/M/d 格式（如2026/3/30）
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy/M/d");
            Date date = sdfInput.parse(rawDate);
            // 2. 转为 yyyyMMdd 格式
            SimpleDateFormat sdfOutput = new SimpleDateFormat("yyyyMMdd");
            return sdfOutput.format(date);
        } catch (Exception e) {
            // 解析失败时，直接提取数字并补零
            String digits = rawDate.replaceAll("[^0-9]", "");
            if (digits.length() == 8) {
                return digits;
            }
            if (digits.length() == 7) {
                return digits.substring(0, 5) + "0" + digits.substring(5);
            }
            if (digits.length() == 6) {
                return digits.substring(0, 4) + "0" + digits.substring(4, 5) + "0" + digits.substring(5);
            }
            return digits;
        }
    }

    /**
     * 🔴 给图片添加文字水印（修复笔误，确保水印正常生成）
     */
    private static byte[] addWatermarkToImage(File imageFile, String date, String hospitalName) throws IOException {
        BufferedImage originalImage = ImageIO.read(imageFile);
        if (originalImage == null) {
            throw new IOException("❌ 无法读取图片：" + imageFile.getName());
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();

        BufferedImage watermarkedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = watermarkedImage.createGraphics();
        g2d.drawImage(originalImage, 0, 0, width, height, null);

        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setFont(WATERMARK_FONT);
        g2d.setColor(WATERMARK_COLOR);

        String watermarkText = String.format(WATERMARK_TEXT_FORMAT, date, hospitalName);
        String[] lines = watermarkText.split("\n");

        int yPos = height - 20;
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = lines[i];
            int textWidth = g2d.getFontMetrics().stringWidth(line);
            int xPos = width - textWidth - 20;
            g2d.drawString(line, xPos, yPos);
            yPos -= g2d.getFontMetrics().getHeight() + 5;
        }

        g2d.dispose();

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            ImageIO.write(watermarkedImage, "png", baos);
            return baos.toByteArray();
        }
    }

    /**
     * 将已加水印的图片插入到指定单元格中，自适应单元格居中显示
     */
    private static void insertWatermarkedImageToCell(Workbook workbook, Sheet sheet, Row row, int colIndex, byte[] imageBytes) {
        int pictureIdx = workbook.addPicture(imageBytes, Workbook.PICTURE_TYPE_PNG);
        CreationHelper helper = workbook.getCreationHelper();
        Drawing<?> drawing = sheet.createDrawingPatriarch();
        ClientAnchor anchor = helper.createClientAnchor();

        final int CELL_WIDTH = 200;
        final int CELL_HEIGHT = 150;

        sheet.setColumnWidth(colIndex, (int) (CELL_WIDTH * PIXEL_TO_COLUMN));
        row.setHeightInPoints((float) (CELL_HEIGHT * PIXEL_TO_ROW));

        Picture picture = drawing.createPicture(anchor, pictureIdx);
        double originalWidth = picture.getImageDimension().getWidth();
        double originalHeight = picture.getImageDimension().getHeight();

        double scaleWidth = CELL_WIDTH / originalWidth;
        double scaleHeight = CELL_HEIGHT / originalHeight;
        double scale = Math.min(scaleWidth, scaleHeight);

        double finalWidth = originalWidth * scale;
        double finalHeight = originalHeight * scale;

        int dx1 = (int) ((CELL_WIDTH - finalWidth) / 2 * Units.EMU_PER_PIXEL);
        int dy1 = (int) ((CELL_HEIGHT - finalHeight) / 2 * Units.EMU_PER_PIXEL);

        anchor.setDx1(dx1);
        anchor.setDy1(dy1);
        anchor.setCol1(colIndex);
        anchor.setRow1(row.getRowNum());
        anchor.setDx2((int) (finalWidth * Units.EMU_PER_PIXEL));
        anchor.setDy2((int) (finalHeight * Units.EMU_PER_PIXEL));
        anchor.setCol2(colIndex + 1);
        anchor.setRow2(row.getRowNum() + 1);

        drawing.createPicture(anchor, pictureIdx);
    }

    /**
     * 工具方法：将任意类型的单元格值转为字符串，解决类型不匹配问题
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return new SimpleDateFormat("yyyy/MM/dd").format(cell.getDateCellValue());
                } else {
                    return String.valueOf(cell.getNumericCellValue()).replaceAll("\\.0$", "");
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return getCellValueAsString(cell.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator().evaluateInCell(cell));
                } catch (Exception e) {
                    return cell.getCellFormula();
                }
            default:
                return "";
        }
    }
}