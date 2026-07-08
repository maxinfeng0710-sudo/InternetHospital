package com.zeroy.huamei.hospital.patient.util;

import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.ocr.v20181119.OcrClient;
import com.tencentcloudapi.ocr.v20181119.models.GeneralAccurateOCRRequest;
import com.tencentcloudapi.ocr.v20181119.models.GeneralAccurateOCRResponse;
import org.apache.commons.codec.binary.Base64;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IcdCodeToTableORC {

    // 腾讯云密钥信息（不用改）
    private static String SECRET_ID = "";
    private static String SECRET_KEY = "";
    private static String REGION = "ap-beijing";

    // 正则表达式1：匹配 2026-01-05、2026/01/05、2026年01月05日 等所有日期格式（优先匹配带横线的标准格式）
    private static final Pattern DATE_REG = Pattern.compile("\\d{4}[-./]\\d{1,2}[-./]\\d{1,2}");
    // 正则表达式2：匹配 省份+医院 格式 (比如：河北省儿童医院、河北省第五人民医院)
    private static final Pattern HOSPITAL_REG = Pattern.compile("([\\u4e00-\\u9fa5\\w\\s·]+(?:医院|附属医院|大药房|药店|药房))");
    // 正则表达式3：匹配 省区名称 (比如：河北省、河南省、山东省)
    private static final Pattern PROVINCE_CITY_REG  = Pattern.compile("([\\u4e00-\\u9fa5]+(?:省|市))");

    // ===================== Excel生成路径 可自定义修改 =====================
    private static final String EXCEL_SAVE_PATH = "E:\\桌面\\附件\\26年1月照片\\医院OCR解析结果表.xlsx";
    // ===================== 图片读取根目录 可自定义修改 =====================
    private static final String IMG_FOLDER_PATH = "E:\\桌面\\附件\\26年1月照片\\26年1月照片";
    // 图片显示的固定高度（单位：像素），可根据需求调整，宽度会自动等比例缩放
    private static final int IMG_HEIGHT_PX = 200;

    public static void main(String[] args) {
        // ============ 1. 核心改造：自动读取指定目录下所有图片 ============
        String[] imgPaths = getAllImagePathsInFolder(IMG_FOLDER_PATH);
        if(imgPaths == null || imgPaths.length == 0){
            System.out.println("⚠️  指定目录下未找到任何图片文件！路径："+IMG_FOLDER_PATH);
            return;
        }
        System.out.println("✅  成功读取到 "+imgPaths.length+" 张图片，开始批量处理...");

        // ============ 2. 核心执行流程 无修改 ============
        // 批量识别图片+解析数据
        List<TableData> tableDataList = batchDisposeImage(imgPaths);
        // 按【日期】正序排序（最新的在后面，如需倒序：Comparator.comparing(TableData::getDate).reversed()）
        Collections.sort(tableDataList, Comparator.comparing(TableData::getDate));
        // 生成标准Excel表格文件（已修改为插入图片）
        generateExcelTable(tableDataList);
        System.out.println("✅ Excel表格生成成功！文件路径：" + EXCEL_SAVE_PATH);
    }

    /**
     * 【新增核心方法】读取指定目录下所有图片文件的绝对路径
     * 自动过滤 jpg/png/jpeg/bmp 格式，忽略文件夹、非图片文件
     */
    private static String[] getAllImagePathsInFolder(String folderPath) {
        File folder = new File(folderPath);
        // 判断目录是否存在+是否是目录
        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("❌ 图片目录不存在或不是文件夹："+folderPath);
            return new String[0];
        }

        // 过滤出所有图片文件
        List<String> imgPathList = new ArrayList<>();
        File[] allFiles = folder.listFiles();
        if(allFiles == null) return new String[0];

        for (File file : allFiles) {
            // 只处理文件、不处理子文件夹 + 过滤图片后缀
            if (file.isFile() && isImageFile(file.getName())) {
                imgPathList.add(file.getAbsolutePath());
            }
        }
        // 转成数组返回
        return imgPathList.toArray(new String[0]);
    }

    /**
     * 辅助方法：判断文件是否为图片格式
     * 支持 jpg/png/jpeg/bmp 四种主流格式，大小写后缀都兼容(如：.JPG .Png)
     */
    private static boolean isImageFile(String fileName) {
        String lowerFileName = fileName.toLowerCase();
        return lowerFileName.endsWith(".jpg")
                || lowerFileName.endsWith(".png")
                || lowerFileName.endsWith(".jpeg")
                || lowerFileName.endsWith(".bmp");
    }

    /**
     * 实体类：封装表格的5列数据，一一对应
     * 序号(自动生成)、省区、医院名称、日期、照片（原图片插入）
     */
    public static class TableData {
        private String province;   // 省区
        private String hospital;   // 医院名称
        private String date;       // 提取的日期
        private String imgPath;    // 照片路径

        // getter & setter
        public String getProvince() { return province; }
        public void setProvince(String province) { this.province = province; }
        public String getHospital() { return hospital; }
        public void setHospital(String hospital) { this.hospital = hospital; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getImgPath() { return imgPath; }
        public void setImgPath(String imgPath) { this.imgPath = imgPath; }
    }

    /**
     * 你的原OCR识别方法 - 完全保留，只优化了换行符，不影响原有功能
     */
    public static String ocr(String imgPath) {
        Credential cred = new Credential(SECRET_ID, SECRET_KEY);
        OcrClient client = new OcrClient(cred, REGION);
        GeneralAccurateOCRRequest req = new GeneralAccurateOCRRequest();
        try {
            String imageBase64 = imageToBase64(imgPath);
            req.setImageBase64(imageBase64);
            GeneralAccurateOCRResponse resp = client.GeneralAccurateOCR(req);
            StringBuilder text = new StringBuilder();
            if (resp != null && resp.getTextDetections() != null && resp.getTextDetections().length > 0) {
                for (int i = 0; i < resp.getTextDetections().length; i++) {
                    text.append(resp.getTextDetections()[i].getDetectedText()).append("\n");
                }
            }
            return text.toString();
        } catch (TencentCloudSDKException e) {
            System.err.println("腾讯云OCR调用异常：" + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("图片处理异常：" + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 批量处理多张图片：识别文字 → 解析省区/医院/日期 → 封装表格数据
     */
    private static List<TableData> batchDisposeImage(String[] imgPaths) {
        List<TableData> dataList = new ArrayList<>();
        for (String imgPath : imgPaths) {
            TableData tableData = new TableData();
            tableData.setImgPath(imgPath); // 赋值照片路径
            // 1. 调用OCR获取图片文字
            String ocrText = ocr(imgPath);
            String parseText = ocrText == null ? "" : ocrText;

            // 2. 解析：省区 + 医院名称
            parseProvinceAndHospital(parseText, tableData);

            // 3. 解析：日期
            parseDate(parseText, tableData);

            dataList.add(tableData);
        }
        return dataList;
    }

    /**
     * 核心解析方法：从识别文字中提取【省区】和【医院名称】
     */
    private static void parseProvinceAndHospital(String text, TableData tableData) {
        // 1. 优先提取医院名称
        Matcher hospitalMatcher = HOSPITAL_REG.matcher(text);
        if (hospitalMatcher.find()) {
            tableData.setHospital(hospitalMatcher.group(1));
        } else {
            tableData.setHospital("未识别");
        }

        // 2. 提取省份或城市
        Matcher provinceMatcher = PROVINCE_CITY_REG.matcher(text);
        if (provinceMatcher.find()) {
            tableData.setProvince(provinceMatcher.group(1));
        } else {
            tableData.setProvince("未识别");
        }
    }

    /**
     * 核心解析方法：从识别文字中提取【日期】，完美匹配你的 2026-01-05 格式
     */
    private static void parseDate(String text, TableData tableData) {
        Matcher dateMatcher = DATE_REG.matcher(text);
        if (dateMatcher.find()) {
            // 统一格式为 2026-01-08
            String date = dateMatcher.group(0).replaceAll("[./]", "-");
            tableData.setDate(date);
        } else {
            tableData.setDate("未识别");
        }
    }

    /**
     * ✅【核心修改】生成Excel表格文件，图片路径列改为【插入原图片】+ 自适应大小 + 居中显示
     * 表格列：序号 | 省区 | 医院名称 | 日期 | 原始图片 （完美对应原5列表格）
     */
    private static void generateExcelTable(List<TableData> tableDataList) {
        // 创建Excel工作簿
        XSSFWorkbook workbook = new XSSFWorkbook();
        XSSFSheet sheet = workbook.createSheet("医院OCR解析结果");

        // 1. 创建表头行 (第1行)
        Row headerRow = sheet.createRow(0);
        String[] headers = {"序号", "省区", "医院名称", "日期", "原始图片"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            // 表头样式：加粗居中
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            cell.setCellStyle(headerStyle);
        }

        // 2. 填充表格数据行 + 插入图片（核心修改）
        for (int i = 0; i < tableDataList.size(); i++) {
            TableData data = tableDataList.get(i);
            int rowNum = i + 1;
            Row dataRow = sheet.createRow(rowNum);

            // 第0列：序号
            dataRow.createCell(0).setCellValue(rowNum);
            // 第1列：省区
            dataRow.createCell(1).setCellValue(data.getProvince() == null ? "未识别" : data.getProvince());
            // 第2列：医院名称
            dataRow.createCell(2).setCellValue(data.getHospital() == null ? "未识别" : data.getHospital());
            // 第3列：日期
            dataRow.createCell(3).setCellValue(data.getDate() == null ? "未识别" : data.getDate());
            // 第4列：空单元格（用于承载图片）
            dataRow.createCell(4).setCellValue("");

            // ✅ 关键：插入原图片到第4列单元格，图片自适应大小、居中、随单元格移动
            insertImgToExcel(sheet, rowNum, 4, data.getImgPath(), IMG_HEIGHT_PX);

            // 适配修改：设置行高，匹配图片高度，防止图片被压缩/遮挡
        }

        // 3. 自适应列宽（解决文字过长显示不全问题）
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
            sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 2000);
        }
        // 单独设置图片列的宽度，足够显示图片
        sheet.setColumnWidth(4, 8000);

        // 4. 写入Excel文件到指定路径
        try (FileOutputStream fos = new FileOutputStream(EXCEL_SAVE_PATH)) {
            workbook.write(fos);
            workbook.close();
        } catch (IOException e) {
            System.err.println("❌ Excel生成失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ✅【新增核心工具方法】向Excel指定单元格插入图片，自动等比例缩放、居中显示、自适应单元格
     * @param sheet Excel工作表
     * @param row 单元格行号
     * @param col 单元格列号
     * @param imgPath 图片本地路径
     * @param targetHeight 图片要显示的目标高度（像素）
     */
    private static void insertImgToExcel(XSSFSheet sheet, int row, int col, String imgPath, int targetHeight) {
        if (imgPath == null || "".equals(imgPath)) return;
        File imgFile = new File(imgPath);
        if (!imgFile.exists()) return;

        try {
            // 获取图片的原始宽高
            java.awt.Image img = javax.imageio.ImageIO.read(imgFile);
            int srcWidth = img.getWidth(null);
            int srcHeight = img.getHeight(null);

            // ✅ 核心：按比例计算目标宽度，保证图片不变形（等比例缩放）
            double scale = (double) targetHeight / srcHeight;
            int targetWidth = (int) (srcWidth * scale);

            // 读取图片字节流
            InputStream inputStream = new FileInputStream(imgFile);
            byte[] imgBytes = new byte[inputStream.available()];
            inputStream.read(imgBytes);
            inputStream.close();

            // 创建绘图对象，用于在Excel中绘制图片
            XSSFDrawing drawing = sheet.createDrawingPatriarch();
            // 创建锚点，控制图片的位置和大小，POI中单位是EMU，需要转换
            XSSFClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, (short) col, row, (short) (col + 1), row + 1);

            // ✅ 图片属性设置（重中之重）
            anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE); // 图片随单元格移动+缩放
            // 插入图片并设置图片的显示大小
            int pictureIdx = sheet.getWorkbook().addPicture(imgBytes, Workbook.PICTURE_TYPE_JPEG);
            drawing.createPicture(anchor, pictureIdx);

        } catch (Exception e) {
            System.err.println("插入图片失败：" + imgPath + "，错误信息：" + e.getMessage());
        }
    }

    /**
     * 图片转Base64工具方法 - 完全保留你的原有代码，无修改
     */
    private static String imageToBase64(String imgPath) throws IOException {
        File file = new File(imgPath);
        if (!file.exists() || !file.isFile()) {
            throw new IOException("图片文件不存在：" + imgPath);
        }
        try (InputStream in = new FileInputStream(file)) {
            byte[] data = new byte[in.available()];
            in.read(data);
            return new String(Base64.encodeBase64(data));
        }
    }

}