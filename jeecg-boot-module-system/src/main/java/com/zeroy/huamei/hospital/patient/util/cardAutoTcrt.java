package com.zeroy.huamei.hospital.patient.util;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class cardAutoTcrt {

    // 允许的字符（生成密码用：2-9）
    private static final String ALLOWED_CHARACTERS = "23456789";
    // 序号允许的字符（0-9，保证序号为数字）
    private static final String SERIAL_NUM_CHARACTERS = "0123456789";
    // 每种卡需要生成的数量（同时作为卡号防重标识）
    private static final List<Integer> CARD_COUNTS = new ArrayList<Integer>() {{
        add(47500);
        add(107200);
        add(550);
        add(27300);
        add(264);
    }};
    // 卡号前缀：年月日（8位）
    private static final String DATE_PREFIX = "202510011";
    // 序号长度（6位随机数）
    private static final int SERIAL_NUM_LENGTH = 6;
    // 固定列值（匹配导入模板）
    private static final String ACTIVE_DAYS = "30";
    private static final String OWNERSHIP = "北京";
    private static final String CARD_TYPE = "";

    public static void main(String[] args) throws IOException, InterruptedException {
        // 遍历每种卡的生成数量
        for (int typeIndex = 0; typeIndex < CARD_COUNTS.size(); typeIndex++) {
            int cardCount = CARD_COUNTS.get(typeIndex);
            String cardTypeNum = String.format("%02d", typeIndex + 1);
            // 生成xlsx文件
            writeToXlsx(cardCount, cardTypeNum, cardCount);
        }
    }

    /**
     * 生成.xlsx格式Excel文件（卡号强制文本格式）
     * @param uniqueMark 防重标识（CARD_COUNTS数值）
     * @param cardTypeNum 卡类型编号（2位）
     * @param cardCount 生成数量
     */
    public static void writeToXlsx(int uniqueMark, String cardTypeNum, int cardCount) throws IOException {
        // 文件名：匹配模板后缀 .xlsx
        String fileName = "E:\\数据\\服务卡-02-" + cardTypeNum + "_数量" + cardCount + ".xlsx";

        // 1. 创建Excel工作簿和工作表
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("会员卡数据");

        // 2. 创建单元格样式：卡号列强制文本格式
        CellStyle textStyle = workbook.createCellStyle();
        DataFormat textFormat = workbook.createDataFormat();
        textStyle.setDataFormat(textFormat.getFormat("@")); // @ 代表文本格式

        // 3. 写入表头行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"会员卡卡号", "会员卡卡密", "激活有效期", "归属地", "卡类型"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 表头样式（可选：加粗）
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            cell.setCellStyle(headerStyle);
        }

        // 4. 生成并写入数据行
        Set<String> serialNumSet = new HashSet<>();
        SecureRandom secureRandom = new SecureRandom();
        int rowNum = 1; // 从第2行开始写数据（第1行是表头）

        while (rowNum - 1 < cardCount) {
            String serialNum = generateRandomSerialNum(secureRandom, serialNumSet);
            String cardNo = DATE_PREFIX + uniqueMark + cardTypeNum + serialNum;
            String password = generateRandomString();

            // 创建数据行
            Row dataRow = sheet.createRow(rowNum++);

            // 单元格1：会员卡卡号（文本格式）
            Cell cardNoCell = dataRow.createCell(0);
            cardNoCell.setCellValue(cardNo);
            cardNoCell.setCellStyle(textStyle); // 强制文本格式

            // 单元格2：会员卡卡密
            dataRow.createCell(1).setCellValue(password);

            // 单元格3：激活有效期
            dataRow.createCell(2).setCellValue(ACTIVE_DAYS);

            // 单元格4：归属地
            dataRow.createCell(3).setCellValue(OWNERSHIP);

            // 单元格5：卡类型
            dataRow.createCell(4).setCellValue(CARD_TYPE);

            // 控制台打印进度
            System.out.println("生成：卡号=" + cardNo + "，卡密=" + password);
        }

        // 5. 自动调整列宽（优化显示）
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // 6. 写入文件并关闭资源
        try (FileOutputStream fos = new FileOutputStream(fileName)) {
            workbook.write(fos);
        }
        workbook.close();

        System.out.println("✅ 生成完成：" + fileName + "（共" + cardCount + "条数据）");
    }

    /**
     * 生成6位随机序号（纯数字，去重）
     */
    private static String generateRandomSerialNum(SecureRandom secureRandom, Set<String> serialNumSet) {
        String serialNum;
        do {
            StringBuilder sb = new StringBuilder(SERIAL_NUM_LENGTH);
            for (int i = 0; i < SERIAL_NUM_LENGTH; i++) {
                int randomIndex = secureRandom.nextInt(SERIAL_NUM_CHARACTERS.length());
                sb.append(SERIAL_NUM_CHARACTERS.charAt(randomIndex));
            }
            serialNum = sb.toString();
        } while (serialNumSet.contains(serialNum));
        serialNumSet.add(serialNum);
        return serialNum;
    }

    /**
     * 生成6位随机密码（2-9）
     */
    public static String generateRandomString() {
        StringBuilder randomString = new StringBuilder(6);
        SecureRandom secureRandom = new SecureRandom();
        for (int i = 0; i < 6; i++) {
            int randomIndex = secureRandom.nextInt(ALLOWED_CHARACTERS.length());
            randomString.append(ALLOWED_CHARACTERS.charAt(randomIndex));
        }
        return randomString.toString();
    }
}