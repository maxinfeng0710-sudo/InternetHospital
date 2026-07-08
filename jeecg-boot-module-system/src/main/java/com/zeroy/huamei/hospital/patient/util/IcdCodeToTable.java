package com.zeroy.huamei.hospital.patient.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;

public class IcdCodeToTable {


    // JSON 文件路径（替换为你的实际路径）
    private static final String JSON_PATH = "E:\\桌面\\互联网20250729\\jeecg-boot-module-system\\src\\main\\resources\\json\\icdCode.json";
    // 生成的 Excel 文件路径
    private static final String EXCEL_PATH = "E:\\桌面\\附件\\北京市昌平区\\output.xlsx";

    public static void main(String[] args) {
        // 1. 初始化Excel工作簿和工作表
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("ICD编码对照表");

        // 2. 创建表头（两列：数字编码、中文症状）
        Row headerRow = sheet.createRow(0);
        String[] headers = {"数字编码", "中文症状"};
        // 表头样式（加粗）
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        headerStyle.setFont(font);
        // 写入表头
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        try {
            // 3. 解析JSON文件（读取编码-症状映射）
            ObjectMapper mapper = new ObjectMapper();
            Map<String, String> icdMap = mapper.readValue(
                    new File(JSON_PATH),
                    mapper.getTypeFactory().constructMapType(Map.class, String.class, String.class)
            );

            // 4. 写入数据到Excel（逐行填充）
            int rowNum = 1; // 从第2行开始写数据
            for (Map.Entry<String, String> entry : icdMap.entrySet()) {
                Row dataRow = sheet.createRow(rowNum++);
                // 第1列：数字编码
                dataRow.createCell(0).setCellValue(entry.getKey());
                // 第2列：中文症状
                dataRow.createCell(1).setCellValue(entry.getValue());
            }

            // 5. 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 6. 导出Excel到本地
            try (FileOutputStream fos = new FileOutputStream(EXCEL_PATH)) {
                workbook.write(fos);
                System.out.println("Excel导出成功！路径：" + EXCEL_PATH);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 关闭工作簿
            try {
                workbook.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

}
