package com.zeroy.huamei.hospital.patient.util;

import org.apache.commons.io.FileUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 医院照片处理工具 - JDK1.8 终极兼容版
 * 优化版：
 * 1. 移除图片白色背景填充，保留原图背景/透明
 * 2. 水印文字绝对居中（图片正中间，水平+垂直）
 * 3. 水印背景框完全居中
 * 4. 修复描边导致的文字偏移问题
 */
public class ExcelImageTableDemo {
    // 正则匹配：提取医院名称、照片类型（内/外）、分组编号
    private static final Pattern IMAGE_PATTERN = Pattern.compile(
            "^(.+?)(内|內|外)([1-4])\\.(jpg|png|jpeg|bmp)$", Pattern.CASE_INSENSITIVE
    );

    // 水印配置（核心：调整为图片正中间）
    private static final Font WATERMARK_FONT = new Font("微软雅黑", Font.BOLD, 24);
    private static final Color WATERMARK_COLOR = new Color(0, 0, 0, 200); // 文字颜色加深一点
    private static final Color WATERMARK_BG_COLOR = new Color(255, 255, 255, 150); // 半透明白色背景
    private static final Color WATERMARK_STROKE_COLOR = new Color(0, 0, 0, 200); // 黑色描边
    private static final String WATERMARK_IMAGE_DIR = "E:\\桌面\\新建文件夹\\zp";
    private static final int WATERMARK_PADDING = 15; // 水印背景内边距
    private static final float WATERMARK_STROKE_WIDTH = 1.5f; // 描边宽度

    // Excel列配置
    private static final int SEQ_COL = 0;
    private static final int PROVINCE_COL = 1;
    private static final int CITY_AREA_COL = 2;
    private static final int TERMINAL_NAME_COL = 3;
    private static final int LEVEL_COL = 4;
    private static final int VISIT_DATE_COL = 5;
    private static final int PRODUCT_NAME_COL = 6;
    private static final int VISIT_CONTENT_COL = 7;
    private static final int DEPT_PHOTO_COL = 8;
    private static final int HOSPITAL_PHOTO_COL = 9;

    // Excel列宽/行高配置
    private static final int[] COLUMN_WIDTHS = {5, 10, 10, 35, 8, 25, 15, 10, 80, 80};
    private static final int PHOTO_COLUMN_HEIGHT = 1500;
    private static final int TARGET_IMAGE_WIDTH = 1500;
    private static final int TARGET_IMAGE_HEIGHT = 1500;

    // 固定配置（日期范围扩大，间隔随机）
    private static final String FIXED_PROVINCE = "北京市";
    private static final String FIXED_CITY_AREA = "东城区";
    private static final String FIXED_PRODUCT = "通天口服液";
    private static final int MAX_VISIT_TIMES = 10;
    private static final int MIN_INTERVAL_DAYS = 1; // 最小间隔1天
    private static final int MAX_INTERVAL_DAYS = 7; // 最大间隔7天（分散核心）
    private static final int TARGET_MONTH = 11; // 11月
    private static final int START_DAY = 1;     // 起始日：1号
    private static final int END_DAY = 30;      // 结束日：30号（扩大范围）

    // 2025年11月节假日
    private static final Set<String> HOLIDAYS = new HashSet<String>() {{
        add("2025-11-01");
        add("2025-11-11");
        add("2025-11-28");
    }};

    /**
     * 解析图片目录，提取医院-分组-照片映射
     */
    private static Map<String, Map<Integer, Map<String, String>>> parseImages(String rawImageDir) throws IOException {
        Map<String, Map<Integer, Map<String, String>>> hospitalImageMap = new HashMap<>();
        File imageDir = new File(rawImageDir);

        if (!imageDir.exists() || !imageDir.isDirectory()) {
            System.err.println("原始图片目录不存在：" + rawImageDir);
            return hospitalImageMap;
        }

        Collection<File> imageFiles = FileUtils.listFiles(
                imageDir,
                new String[]{"jpg", "png", "jpeg", "bmp"},
                true
        );

        for (File imageFile : imageFiles) {
            String fileName = imageFile.getName();
            String simplifiedName = fileName.replace('內', '内');
            Matcher matcher = IMAGE_PATTERN.matcher(simplifiedName);

            if (matcher.matches()) {
                String hospitalName = matcher.group(1).trim();
                String photoType = matcher.group(2).trim();
                int groupNum = Integer.parseInt(matcher.group(3).trim());
                String photoPath = imageFile.getAbsolutePath();

                hospitalImageMap.computeIfAbsent(hospitalName, k -> new HashMap<>());
                hospitalImageMap.get(hospitalName).computeIfAbsent(groupNum, k -> new HashMap<>());

                if ("内".equals(photoType)) {
                    hospitalImageMap.get(hospitalName).get(groupNum).put("dept", photoPath);
                } else if ("外".equals(photoType)) {
                    hospitalImageMap.get(hospitalName).get(groupNum).put("hospital", photoPath);
                }

                System.out.println("解析图片：" + hospitalName + " - " + photoType + groupNum + " -> " + photoPath);
            }
        }

        // 过滤不完整分组
        Iterator<Map.Entry<String, Map<Integer, Map<String, String>>>> hospitalIter = hospitalImageMap.entrySet().iterator();
        while (hospitalIter.hasNext()) {
            Map.Entry<String, Map<Integer, Map<String, String>>> hospitalEntry = hospitalIter.next();
            Iterator<Map.Entry<Integer, Map<String, String>>> groupIter = hospitalEntry.getValue().entrySet().iterator();

            while (groupIter.hasNext()) {
                Map.Entry<Integer, Map<String, String>> groupEntry = groupIter.next();
                Map<String, String> photoMap = groupEntry.getValue();
                if (!photoMap.containsKey("dept") || !photoMap.containsKey("hospital")) {
                    System.err.println("移除不完整分组：" + hospitalEntry.getKey() + " - 第" + groupEntry.getKey() + "组");
                    groupIter.remove();
                }
            }

            if (hospitalEntry.getValue().isEmpty()) {
                hospitalIter.remove();
            }
        }

        return hospitalImageMap;
    }

    /**
     * 生成单医院拜访日期（更分散：随机间隔1-7天、跨1-30号、随机时段）
     * 优化：
     * 1. 直接排除周六周日，只生成工作日日期
     * 2. 时分秒更随机，覆盖全天工作时段，分钟和秒数完全随机分布
     */
    private static Map<Integer, Date> generateGroupVisitDates(String hospitalName, int groupCount) {
        Map<Integer, Date> groupDateMap = new HashMap<>();
        // 使用更随机的种子，结合医院名称和系统时间，提升随机性
        Random random = new Random(hospitalName.hashCode() ^ System.currentTimeMillis());

        // 1. 随机起始日（1-10号之间，避免都从1号开始）
        int randomStartDay = START_DAY + random.nextInt(10);
        Calendar cal = Calendar.getInstance();
        cal.set(2025, TARGET_MONTH - 1, randomStartDay, 0, 0, 0); // 月份从0开始，11月=10
        cal.set(Calendar.MILLISECOND, 0);

        // 确保起始日不是周末
        adjustToWeekday(cal);

        int count = 0;
        int groupNum = 1;
        while (count < Math.min(groupCount, MAX_VISIT_TIMES) && cal.get(Calendar.DAY_OF_MONTH) <= END_DAY) {
            // 2. 优化时分秒随机性：
            // - 小时：7-19点（扩大到12小时范围）
            // - 分钟：0-59完全随机
            // - 秒数：0-59完全随机
            int hour = 7 + random.nextInt(12); // 7:00-18:59
            int minute = random.nextInt(60);   // 0-59分钟，完全随机
            int second = random.nextInt(60);   // 0-59秒，完全随机

            // 增加随机偏移，避免整点集中
            if (random.nextBoolean()) {
                hour = Math.min(hour + random.nextInt(3), 18); // 偶尔增加1-2小时偏移
            }

            cal.set(Calendar.HOUR_OF_DAY, hour);
            cal.set(Calendar.MINUTE, minute);
            cal.set(Calendar.SECOND, second);

            // 3. 跳过节假日（周末已经被提前排除）
            if (isHoliday(cal.getTime())) {
                cal.add(Calendar.DAY_OF_MONTH, 1);
                adjustToWeekday(cal); // 调整到下一个工作日
                continue;
            }

            // 确保日期在11月1-30号范围内
            if (cal.get(Calendar.DAY_OF_MONTH) > END_DAY) {
                break;
            }

            groupDateMap.put(groupNum++, cal.getTime());
            count++;

            // 4. 随机间隔（1-7天，核心分散逻辑）
            int randomInterval = MIN_INTERVAL_DAYS + random.nextInt(MAX_INTERVAL_DAYS);
            cal.add(Calendar.DAY_OF_MONTH, randomInterval);

            // 调整到工作日（跳过周末）
            adjustToWeekday(cal);
        }

        return groupDateMap;
    }

    /**
     * 调整日期到最近的工作日（跳过周六周日）
     */
    private static void adjustToWeekday(Calendar cal) {
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);

        // 如果是周六，调整到下周一
        if (dayOfWeek == Calendar.SATURDAY) {
            cal.add(Calendar.DAY_OF_MONTH, 2);
        }
        // 如果是周日，调整到下周一
        else if (dayOfWeek == Calendar.SUNDAY) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        // 如果调整后超过11月30号，停止调整
        if (cal.get(Calendar.DAY_OF_MONTH) > END_DAY) {
            cal.set(Calendar.DAY_OF_MONTH, END_DAY);
        }
    }

    /**
     * 判断是否为节假日
     */
    private static boolean isHoliday(Date date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return HOLIDAYS.contains(sdf.format(date));
    }

    /**
     * 添加水印并修正图片方向（JDK1.8完全兼容）
     * 核心优化：
     * 1. 移除白色背景填充，保留原图背景/透明
     * 2. 水印文字绝对居中（图片正中间，水平+垂直）
     * 3. 水印背景框完全居中
     */
    private static String addWatermark(String srcImagePath, String hospitalName, Date visitDate, int groupNum) throws IOException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String watermarkText = hospitalName + " " + sdf.format(visitDate); // 增加空格分隔，更美观

        // 生成目标路径
        File srcFile = new File(srcImagePath);
        String fileName = srcFile.getName();
        String timeStr = sdf.format(visitDate).replaceAll("[:\\s]", "_");
        String uniqueName = hospitalName + "_" + timeStr + "_" + fileName;
        File destDir = new File(WATERMARK_IMAGE_DIR);
        String destPath = destDir.getAbsolutePath() + File.separator + uniqueName;

        // 读取图片并修正方向（兼容无EXIF的图片）
        BufferedImage srcImage = readImageWithOrientation(srcFile);
        if (srcImage == null) {
            System.err.println("无法读取图片：" + srcImagePath);
            return null;
        }

        // 调整尺寸（移除白色背景填充）
        BufferedImage resizedImage = resizeImageWithoutWhiteBg(srcImage, TARGET_IMAGE_WIDTH, TARGET_IMAGE_HEIGHT);

        // 绘制水印（图片正中间位置）
        BufferedImage destImage = new BufferedImage(TARGET_IMAGE_WIDTH, TARGET_IMAGE_HEIGHT,
                srcImage.getTransparency() == Transparency.OPAQUE ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = destImage.createGraphics();

        // 绘制缩放后的原图（不移除背景）
        g2d.drawImage(resizedImage, 0, 0, null);

        // 水印样式配置
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(WATERMARK_FONT);

        // 计算文字尺寸和位置（图片正中间）
        FontMetrics fontMetrics = g2d.getFontMetrics();
        int textWidth = fontMetrics.stringWidth(watermarkText);
        int textHeight = fontMetrics.getHeight();
        int textAscent = fontMetrics.getAscent();

        // 水平绝对居中，垂直绝对居中（图片正中间）
        int centerX = TARGET_IMAGE_WIDTH / 2;
        int centerY = TARGET_IMAGE_HEIGHT / 2;
        int textBaseY = centerY + (textAscent / 2); // 文字基线位置，确保文字垂直居中

        // 计算背景矩形位置（完全居中）
        int bgX = centerX - (textWidth / 2) - WATERMARK_PADDING;
        int bgY = centerY - (textHeight / 2) - WATERMARK_PADDING;
        int bgWidth = textWidth + (WATERMARK_PADDING * 2);
        int bgHeight = textHeight + (WATERMARK_PADDING * 2);

        // 1. 绘制半透明白色背景
        g2d.setColor(WATERMARK_BG_COLOR);
        g2d.fillRoundRect(bgX, bgY, bgWidth, bgHeight, 10, 10); // 圆角矩形，更美观

        // 2. 设置描边
        g2d.setStroke(new BasicStroke(WATERMARK_STROKE_WIDTH));
        g2d.setColor(WATERMARK_STROKE_COLOR);
        g2d.drawRoundRect(bgX, bgY, bgWidth, bgHeight, 10, 10); // 绘制背景描边

        // 3. 绘制文字（先描边后填充，实现文字描边效果）
        // 保存当前画笔状态，避免描边影响文字填充
        Stroke originalStroke = g2d.getStroke();

        // 文字描边
        g2d.setStroke(new BasicStroke(WATERMARK_STROKE_WIDTH));
        g2d.setColor(WATERMARK_STROKE_COLOR);
        g2d.drawString(watermarkText, centerX - (textWidth / 2), textBaseY);

        // 文字填充（恢复默认描边）
        g2d.setStroke(originalStroke);
        g2d.setColor(WATERMARK_COLOR);
        g2d.drawString(watermarkText, centerX - (textWidth / 2), textBaseY);

        g2d.dispose();

        // 保存图片（保留原图格式和背景）
        if (!destDir.exists()) {
            destDir.mkdirs();
        }
        String suffix = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        // 仅对JPG/JPEG做特殊处理（因为JPG不支持透明）
        if ("jpg".equals(suffix) || "jpeg".equals(suffix)) {
            ImageIO.write(destImage, suffix, new File(destPath));
        } else {
            ImageIO.write(destImage, suffix, new File(destPath));
        }

        return destPath;
    }

    /**
     * 调整图片尺寸（保持比例，不移除白色背景，保留原图背景/透明）
     */
    private static BufferedImage resizeImageWithoutWhiteBg(BufferedImage originalImage, int targetWidth, int targetHeight) {
        double widthRatio = (double) targetWidth / originalImage.getWidth();
        double heightRatio = (double) targetHeight / originalImage.getHeight();
        double scale = Math.min(widthRatio, heightRatio);

        int newWidth = (int) (originalImage.getWidth() * scale);
        int newHeight = (int) (originalImage.getHeight() * scale);

        // 缩放图片（保留原图类型）
        BufferedImage scaledImage = new BufferedImage(newWidth, newHeight,
                originalImage.getTransparency() == Transparency.OPAQUE ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaledImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        // 直接绘制原图，不填充白色背景
        g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g2d.dispose();

        // 居中放置（保留原图背景，不填充白色）
        BufferedImage finalImage = new BufferedImage(targetWidth, targetHeight,
                originalImage.getTransparency() == Transparency.OPAQUE ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
        g2d = finalImage.createGraphics();

        // 仅当图片为不透明类型时，才填充白色（避免透明图片出现黑背景）
        if (originalImage.getTransparency() == Transparency.OPAQUE) {
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, targetWidth, targetHeight);
        }

        int x = (targetWidth - newWidth) / 2;
        int y = (targetHeight - newHeight) / 2;
        g2d.drawImage(scaledImage, x, y, null);
        g2d.dispose();

        return finalImage;
    }

    /**
     * 读取图片并修正EXIF方向（强化空值校验，解决Index:0, Size:0问题）
     */
    private static BufferedImage readImageWithOrientation(File imageFile) throws IOException {
        // 1. 先读取原始图片（无论是否有EXIF，保证图片能正常加载）
        BufferedImage originalImage = ImageIO.read(imageFile);
        if (originalImage == null) {
            System.err.println("无法读取图片文件：" + imageFile.getAbsolutePath());
            return null;
        }

        // 2. 仅对JPG/JPEG尝试解析EXIF方向（其他格式直接返回）
        String fileName = imageFile.getName().toLowerCase();
        boolean isJpeg = fileName.endsWith(".jpg") || fileName.endsWith(".jpeg");
        if (!isJpeg) {
            return originalImage;
        }

        // 3. 初始化方向为默认值（1=正常）
        int orientation = 1;

        // 4. 解析EXIF（多层空值校验，避免IndexOutOfBounds）
        try (ImageInputStream iis = ImageIO.createImageInputStream(imageFile)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) {
                return originalImage;
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(iis, true, false);
                IIOMetadata metadata = reader.getImageMetadata(0);
                if (metadata == null) {
                    return originalImage;
                }

                // 遍历元数据格式，仅处理JPEG格式
                String[] metadataFormats = metadata.getMetadataFormatNames();
                String targetFormat = "javax_imageio_jpeg_image_1.0";
                boolean hasTargetFormat = false;
                for (String format : metadataFormats) {
                    if (targetFormat.equals(format)) {
                        hasTargetFormat = true;
                        break;
                    }
                }
                if (!hasTargetFormat) {
                    return originalImage;
                }

                // 解析EXIF节点（每层都做空值判断）
                IIOMetadataNode root = (IIOMetadataNode) metadata.getAsTree(targetFormat);
                if (root == null) {
                    return originalImage;
                }

                // 获取app2Nodes（EXIF通常在app2节点下）
                NodeList app2Nodes = root.getElementsByTagName("app2JFIF");
                if (app2Nodes == null || app2Nodes.getLength() == 0) {
                    return originalImage;
                }

                IIOMetadataNode app2Node = (IIOMetadataNode) app2Nodes.item(0);
                NodeList exifNodes = app2Node.getElementsByTagName("exif");
                if (exifNodes == null || exifNodes.getLength() == 0) {
                    return originalImage;
                }

                IIOMetadataNode exifNode = (IIOMetadataNode) exifNodes.item(0);
                NodeList tiffNodes = exifNode.getElementsByTagName("tiff");
                if (tiffNodes == null || tiffNodes.getLength() == 0) {
                    return originalImage;
                }

                IIOMetadataNode tiffNode = (IIOMetadataNode) tiffNodes.item(0);
                NodeList orientationNodes = tiffNode.getElementsByTagName("Orientation");
                if (orientationNodes == null || orientationNodes.getLength() == 0) {
                    return originalImage;
                }

                // 解析方向值
                IIOMetadataNode orientationNode = (IIOMetadataNode) orientationNodes.item(0);
                String orientationValue = orientationNode.getAttribute("value");
                if (orientationValue != null && !orientationValue.isEmpty()) {
                    orientation = Integer.parseInt(orientationValue);
                    System.out.println("解析EXIF方向成功：" + imageFile.getName() + " -> 方向：" + orientation);
                }

            } catch (Exception e) {
                // 所有解析异常都忽略，使用默认方向
                System.out.println("图片无EXIF方向信息（非错误）：" + imageFile.getName() + " - " + e.getMessage());
                return originalImage;
            } finally {
                reader.dispose();
            }
        }

        // 5. 根据解析到的方向修正图片
        return fixImageOrientation(originalImage, orientation);
    }

    /**
     * 根据EXIF方向参数修正图片旋转/翻转
     */
    private static BufferedImage fixImageOrientation(BufferedImage image, int orientation) {
        // 方向为1（正常）或无效值，直接返回原图
        if (orientation < 1 || orientation > 8) {
            return image;
        }
        if (orientation == 1) {
            return image;
        }

        AffineTransform transform = new AffineTransform();
        int width = image.getWidth();
        int height = image.getHeight();

        switch (orientation) {
            case 2: // 水平翻转
                transform.scale(-1, 1);
                transform.translate(-width, 0);
                break;
            case 3: // 旋转180度
                transform.rotate(Math.PI);
                transform.translate(-width, -height);
                break;
            case 4: // 垂直翻转
                transform.scale(1, -1);
                transform.translate(0, -height);
                break;
            case 5: // 顺时针90度+水平翻转
                transform.rotate(Math.PI / 2);
                transform.scale(-1, 1);
                transform.translate(0, -width);
                break;
            case 6: // 顺时针90度
                transform.rotate(Math.PI / 2);
                transform.translate(0, -width);
                break;
            case 7: // 逆时针90度+水平翻转
                transform.rotate(-Math.PI / 2);
                transform.scale(-1, 1);
                transform.translate(-height, 0);
                break;
            case 8: // 逆时针90度
                transform.rotate(-Math.PI / 2);
                transform.translate(-height, 0);
                break;
        }

        // 创建修正后的图片（保留原图透明属性）
        int newWidth = (orientation == 6 || orientation == 8) ? height : width;
        int newHeight = (orientation == 6 || orientation == 8) ? width : height;
        BufferedImage rotatedImage = new BufferedImage(newWidth, newHeight,
                image.getTransparency() == Transparency.OPAQUE ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2d = rotatedImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.drawImage(image, transform, null);
        g2d.dispose();

        return rotatedImage;
    }

    /**
     * 生成Excel文件（JDK1.8兼容）
     */
    private static void generateExcel(String excelPath, Map<String, Map<Integer, Map<String, String>>> hospitalImageMap) throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("医院拜访明细");

        // 设置列宽
        for (int i = 0; i < COLUMN_WIDTHS.length; i++) {
            sheet.setColumnWidth(i, COLUMN_WIDTHS[i] * 256);
        }

        // 表头样式
        Row headerRow = sheet.createRow(0);
        String[] headers = {"序号", "省区", "城区", "终端名称", "级别", "拜访日期", "产品名称", "拜访内容", "科室照片", "医院照片"};
        CellStyle headerStyle = workbook.createCellStyle();
        XSSFFont headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontName("微软雅黑");
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // 填充表头
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 数据行样式
        CellStyle dataStyle = workbook.createCellStyle();
        XSSFFont dataFont = workbook.createFont();
        dataFont.setFontName("微软雅黑");
        dataFont.setFontHeightInPoints((short) 11);
        dataStyle.setFont(dataFont);
        dataStyle.setAlignment(HorizontalAlignment.CENTER);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        // 日期样式
        CellStyle dateStyle = workbook.createCellStyle();
        dateStyle.cloneStyleFrom(dataStyle);
        CreationHelper createHelper = workbook.getCreationHelper();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss"));

        // 绘图对象（插入图片）
        Drawing<?> drawing = sheet.createDrawingPatriarch();

        // 填充数据
        int rowNum = 1;
        int seq = 1;
        for (Map.Entry<String, Map<Integer, Map<String, String>>> entry : hospitalImageMap.entrySet()) {
            String hospitalName = entry.getKey();
            Map<Integer, Map<String, String>> groupMap = entry.getValue();
            Map<Integer, Date> groupDateMap = generateGroupVisitDates(hospitalName, groupMap.size());

            for (Map.Entry<Integer, Map<String, String>> groupEntry : groupMap.entrySet()) {
                int groupNum = groupEntry.getKey();
                if (!groupDateMap.containsKey(groupNum)) {
                    continue;
                }
                Date visitDate = groupDateMap.get(groupNum);
                Map<String, String> photoMap = groupEntry.getValue();

                Row row = sheet.createRow(rowNum);
                row.setHeight((short) PHOTO_COLUMN_HEIGHT);

                // 序号
                Cell seqCell = row.createCell(SEQ_COL);
                seqCell.setCellValue(seq++);
                seqCell.setCellStyle(dataStyle);

                // 省区
                Cell provinceCell = row.createCell(PROVINCE_COL);
                provinceCell.setCellValue(FIXED_PROVINCE);
                provinceCell.setCellStyle(dataStyle);

                // 城区
                Cell areaCell = row.createCell(CITY_AREA_COL);
                areaCell.setCellValue(FIXED_CITY_AREA);
                areaCell.setCellStyle(dataStyle);

                // 终端名称
                Cell nameCell = row.createCell(TERMINAL_NAME_COL);
                nameCell.setCellValue(hospitalName);
                nameCell.setCellStyle(dataStyle);

                // 级别（空）
                Cell levelCell = row.createCell(LEVEL_COL);
                levelCell.setCellStyle(dataStyle);

                // 拜访日期
                Cell dateCell = row.createCell(VISIT_DATE_COL);
                dateCell.setCellValue(visitDate);
                dateCell.setCellStyle(dateStyle);

                // 产品名称
                Cell productCell = row.createCell(PRODUCT_NAME_COL);
                productCell.setCellValue(FIXED_PRODUCT);
                productCell.setCellStyle(dataStyle);

                // 拜访内容（空）
                Cell contentCell = row.createCell(VISIT_CONTENT_COL);
                contentCell.setCellStyle(dataStyle);

                // 科室照片
                String deptPath = addWatermark(photoMap.get("dept"), hospitalName, visitDate, groupNum);
                if (deptPath != null) {
                    embedImage(workbook, drawing, rowNum, DEPT_PHOTO_COL, deptPath);
                }

                // 医院照片
                String hospitalPath = addWatermark(photoMap.get("hospital"), hospitalName, visitDate, groupNum);
                if (hospitalPath != null) {
                    embedImage(workbook, drawing, rowNum, HOSPITAL_PHOTO_COL, hospitalPath);
                }

                rowNum++;
            }
        }

        // 保存Excel
        FileOutputStream fos = new FileOutputStream(excelPath);
        workbook.write(fos);
        fos.flush();
        fos.close();
        workbook.close();

        System.out.println("Excel生成完成：" + excelPath);
    }

    /**
     * 嵌入图片到Excel单元格（JDK1.8兼容）
     */
    private static void embedImage(XSSFWorkbook workbook, Drawing<?> drawing,
                                   int rowNum, int colNum, String imgPath) throws IOException {
        File imgFile = new File(imgPath);
        if (!imgFile.exists()) {
            System.err.println("水印图片不存在：" + imgPath);
            return;
        }

        BufferedImage img = ImageIO.read(imgFile);
        if (img == null) {
            System.err.println("无法读取水印图片：" + imgPath);
            return;
        }

        // 图片锚点（适配尺寸）
        XSSFClientAnchor anchor = new XSSFClientAnchor();
        anchor.setDx1(0);
        anchor.setDy1(0);
        anchor.setDx2(TARGET_IMAGE_WIDTH * 95);
        anchor.setDy2(TARGET_IMAGE_HEIGHT * 95);
        anchor.setCol1(colNum);
        anchor.setRow1(rowNum);
        anchor.setCol2(colNum);
        anchor.setRow2(rowNum);

        // 插入图片
        byte[] imgBytes = FileUtils.readFileToByteArray(imgFile);
        int imgType = getPictureType(imgPath);
        int imgIndex = workbook.addPicture(imgBytes, imgType);
        Picture picture = drawing.createPicture(anchor, imgIndex);
        picture.resize(1.0);
    }

    /**
     * 获取图片类型（JDK1.8兼容）
     */
    private static int getPictureType(String imgPath) {
        String suffix = imgPath.substring(imgPath.lastIndexOf(".") + 1).toLowerCase();
        switch (suffix) {
            case "jpg":
            case "jpeg":
                return Workbook.PICTURE_TYPE_JPEG;
            case "png":
                return Workbook.PICTURE_TYPE_PNG;
            default:
                return Workbook.PICTURE_TYPE_JPEG;
        }
    }

    public static void main(String[] args) {
        String rawImageDir2 = "E:\\桌面\\附件\\北京市昌平区\\北京市昌平区";
        String excelPath2 = "E:\\桌面\\附件\\北京市昌平区\\北京市昌平区.xlsx";

        try {
            // 创建水印目录
            File watermarkDir = new File(WATERMARK_IMAGE_DIR);
            if (!watermarkDir.exists()) {
                watermarkDir.mkdirs();
                System.out.println("创建水印目录：" + WATERMARK_IMAGE_DIR);
            }

            // 解析图片
            Map<String, Map<Integer, Map<String, String>>> hospitalImageMap = parseImages(rawImageDir2);
            if (hospitalImageMap.isEmpty()) {
                System.err.println("未解析到有效图片分组");
                return;
            }

            // 生成Excel
            generateExcel(excelPath2, hospitalImageMap);

            System.out.println("===== 操作完成 =====");
            System.out.println("水印图片路径：" + WATERMARK_IMAGE_DIR);
            System.out.println("Excel路径：" + excelPath2);
            System.out.println("处理医院数：" + hospitalImageMap.size());

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("执行失败：" + e.getMessage());
        }
    }
}