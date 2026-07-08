package com.zeroy.huamei.common;

import org.springframework.web.multipart.MultipartFile;
import sun.misc.BASE64Decoder;

import javax.activation.MimetypesFileTypeMap;
import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;


public class FileUtil {
    /**
     * 私有构造方法，防止类的实例化，因为工具类不需要实例化。
     */
    private FileUtil() {
 
    }

    public static final String IMAGE = "图片";
    public static final String TXT = "文档";
    public static final String MUSIC = "音乐";
    public static final String VIDEO = "视频";
    public static final String OTHER = "其他";
    /**
     * 将文件名解析成文件的上传路径
     */
    public static File upload(MultipartFile file, String filePath) throws Exception{
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddhhmmssS");
       // String name = getFileNameNoEx(file.getOriginalFilename());
       // String suffix = getExtensionName(file.getOriginalFilename());
       // String nowStr = "-" + format.format(date);
        try {
           // String fileName = name + nowStr + "." + suffix;
            String path = filePath ;
            // getCanonicalFile 可解析正确各种路径
            File dest = new File(path).getCanonicalFile();
            // 检测是否存在目录
            if (!dest.getParentFile().exists()) {
                if (!dest.getParentFile().mkdirs()) {
                    System.out.println("was not successful.");
                }
            }
            // 文件写入
            file.transferTo(dest);
            return dest;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
    

    public static String uploadToBase64(MultipartFile file, String filePath) throws Exception{
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMddhhmmssS");
       // String name = getFileNameNoEx(file.getOriginalFilename());
       // String suffix = getExtensionName(file.getOriginalFilename());
       // String nowStr = "-" + format.format(date);
        try {
           // String fileName = name + nowStr + "." + suffix;
            String path = filePath ;
            // getCanonicalFile 可解析正确各种路径
            File dest = new File(path).getCanonicalFile();
            // 检测是否存在目录
            if (!dest.getParentFile().exists()) {
                if (!dest.getParentFile().mkdirs()) {
                    System.out.println("was not successful.");
                }
            }
            // 文件写入
            file.transferTo(dest);
            String contentType = new MimetypesFileTypeMap().getContentType(dest);
            Path pathFile = Paths.get(filePath);  
            contentType = Files.probeContentType(pathFile); 
            String base64 = FileUtil.convertFileToBase64(path);
            base64 = "data:" + contentType + ";base64,"+base64;
            return base64;
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
    
    /**
     * 获取文件扩展名，不带 .
     */
    public static String getExtensionName(String filename) {
        if ((filename != null) && (filename.length() > 0)) {
            int dot = filename.lastIndexOf('.');
            if ((dot > -1) && (dot < (filename.length() - 1))) {
                return filename.substring(dot + 1);
            }
        }
        return filename;
    }

    public static String getFileType(String type) {
        String documents = "txt doc pdf ppt pps xlsx xls docx";
        String music = "mp3 wav wma mpa ram ra aac aif m4a";
        String video = "avi mpg mpe mpeg asf wmv mov qt rm mp4 flv m4v webm ogv ogg";
        String image = "bmp dib pcp dif wmf gif jpg tif eps psd cdr iff tga pcd mpt png jpeg gltf glb";
        if (image.contains(type)) {
            return IMAGE;
        } else if (documents.contains(type)) {
            return TXT;
        } else if (music.contains(type)) {
            return MUSIC;
        } else if (video.contains(type)) {
            return VIDEO;
        } else {
            return OTHER;
        }
    }

    /**
     * 修改文件的最后访问时间。
     * 如果文件不存在则创建该文件。
     * <b>目前这个方法的行为方式还不稳定，主要是方法有些信息输出，这些信息输出是否保留还在考虑中。</b>
     *
     * @param file 需要修改最后访问时间的文件。
     * @since 1.0
     */
    public static void touch(File file) {
        long currentTime = System.currentTimeMillis();
        if (!file.exists()) {
            System.err.println("file not found:" + file.getName());
            System.err.println("Create a new file:" + file.getName());
            try {
                if (file.createNewFile()) {
                    System.out.println("Succeeded!");
                } else {
                    System.err.println("Create file failed!");
                }
            } catch (IOException e) {
                System.err.println("Create file failed!");
                e.printStackTrace();
            }
        }
        boolean result = file.setLastModified(currentTime);
        if (!result) {
            System.err.println("touch failed: " + file.getName());
        }
    }
 
    /**
     * 修改文件的最后访问时间。
     * 如果文件不存在则创建该文件。
     * <b>目前这个方法的行为方式还不稳定，主要是方法有些信息输出，这些信息输出是否保留还在考虑中。</b>
     *
     * @param fileName 需要修改最后访问时间的文件的文件名。
     * @since 1.0
     */
    public static void touch(String fileName) {
        File file = new File(fileName);
        touch(file);
    }
 
    /**
     * 修改文件的最后访问时间。
     * 如果文件不存在则创建该文件。
     * <b>目前这个方法的行为方式还不稳定，主要是方法有些信息输出，这些信息输出是否保留还在考虑中。</b>
     *
     * @param files 需要修改最后访问时间的文件数组。
     * @since 1.0
     */
    public static void touch(File[] files) {
        for (int i = 0; i < files.length; i++) {
            touch(files[i]);
        }
    }
 
    /**
     * 修改文件的最后访问时间。
     * 如果文件不存在则创建该文件。
     * <b>目前这个方法的行为方式还不稳定，主要是方法有些信息输出，这些信息输出是否保留还在考虑中。</b>
     *
     * @param fileNames 需要修改最后访问时间的文件名数组。
     * @since 1.0
     */
    public static void touch(String[] fileNames) {
        File[] files = new File[fileNames.length];
        for (int i = 0; i < fileNames.length; i++) {
            files[i] = new File(fileNames[i]);
        }
        touch(files);
    }
 
    /**
     * 判断指定的文件是否存在。
     *
     * @param fileName 要判断的文件的文件名
     * @return 存在时返回true，否则返回false。
     * @since 1.0
     */
    public static boolean isFileExist(String fileName) {
        return new File(fileName).isFile();
    }
 
    /**
     * 创建指定的目录。
     * 如果指定的目录的父目录不存在则创建其目录书上所有需要的父目录。
     * <b>注意：可能会在返回false的时候创建部分父目录。</b>
     *
     * @param file 要创建的目录
     * @return 完全创建成功时返回true，否则返回false。
     * @since 1.0
     */
    public static boolean makeDirectory(File file) {
        File parent = file.getParentFile();
        if (parent != null) {
            return parent.mkdirs();
        }
        return false;
    }
 
    /**
     * 创建指定的目录。
     * 如果指定的目录的父目录不存在则创建其目录书上所有需要的父目录。
     * <b>注意：可能会在返回false的时候创建部分父目录。</b>
     *
     * @param fileName 要创建的目录的目录名
     * @return 完全创建成功时返回true，否则返回false。
     * @since 1.0
     */
    public static boolean makeDirectory(String fileName) {
        File file = new File(fileName);
        return makeDirectory(file);
    }
 
    /**
     * 清空指定目录中的文件。
     * 这个方法将尽可能删除所有的文件，但是只要有一个文件没有被删除都会返回false。
     * 另外这个方法不会迭代删除，即不会删除子目录及其内容。
     *
     * @param directory 要清空的目录
     * @return 目录下的所有文件都被成功删除时返回true，否则返回false.
     * @since 1.0
     */
    public static boolean emptyDirectory(File directory) {
        boolean result = true;
        File[] entries = directory.listFiles();
        for (int i = 0; i < entries.length; i++) {
            if (!entries[i].delete()) {
                result = false;
            }
        }
        return result;
    }
 
    /**
     * 清空指定目录中的文件。
     * 这个方法将尽可能删除所有的文件，但是只要有一个文件没有被删除都会返回false。
     * 另外这个方法不会迭代删除，即不会删除子目录及其内容。
     *
     * @param directoryName 要清空的目录的目录名
     * @return 目录下的所有文件都被成功删除时返回true，否则返回false。
     * @since 1.0
     */
    public static boolean emptyDirectory(String directoryName) {
        File dir = new File(directoryName);
        return emptyDirectory(dir);
    }
 
    /**
     * 删除指定目录及其中的所有内容。
     *
     * @param dirName 要删除的目录的目录名
     * @return 删除成功时返回true，否则返回false。
     * @since 1.0
     */
    public static boolean deleteDirectory(String dirName) {
        return deleteDirectory(new File(dirName));
    }
 
    /**
     * 删除指定目录及其中的所有内容。
     *
     * @param dir 要删除的目录
     * @return 删除成功时返回true，否则返回false。
     * @since 1.0
     */
    public static boolean deleteDirectory(File dir) {
        if ((dir == null) || !dir.isDirectory()) {
            throw new IllegalArgumentException("Argument " + dir +
                    " is not a directory. ");
        }
 
        File[] entries = dir.listFiles();
        int sz = entries.length;
 
        for (int i = 0; i < sz; i++) {
            if (entries[i].isDirectory()) {
                if (!deleteDirectory(entries[i])) {
                    return false;
                }
            } else {
                if (!entries[i].delete()) {
                    return false;
                }
            }
        }
 
        if (!dir.delete()) {
            return false;
        }
        return true;
    }
 
    /**
     * 列出目录中的所有内容，包括其子目录中的内容。
     *
     * @param file   要列出的目录
     * @param filter 过滤器
     * @return 目录内容的文件数组。
     * @since 1.0
     */
	public static File[] listAll(File file,
                                 javax.swing.filechooser.FileFilter filter) {
        ArrayList list = new ArrayList();
        File[] files;
        if (!file.exists() || file.isFile()) {
            return null;
        }
        list(list, file, filter);
        files = new File[list.size()];
        list.toArray(files);
        return files;
    }
 
    /**
     * 将目录中的内容添加到列表。
     *
     * @param list   文件列表
     * @param filter 过滤器
     * @param file   目录
     */
    private static void list(ArrayList list, File file,
                             javax.swing.filechooser.FileFilter filter) {
        if (filter.accept(file)) {
            list.add(file);
            if (file.isFile()) {
                return;
            }
        }
        if (file.isDirectory()) {
            File files[] = file.listFiles();
            for (int i = 0; i < files.length; i++) {
                list(list, files[i], filter);
            }
        }
 
    }
 
    /**
     * 返回文件的URL地址。
     *
     * @param file 文件
     * @return 文件对应的的URL地址
     * @throws MalformedURLException
     * @since 1.0
     * @deprecated 在实现的时候没有注意到File类本身带一个toURL方法将文件路径转换为URL。
     * 请使用File.toURL方法。
     */
    public static URL getURL(File file) throws MalformedURLException {
        String fileURL = "file:/" + file.getAbsolutePath();
        URL url = new URL(fileURL);
        return url;
    }
 
    /**
     * 从文件路径得到文件名。
     *
     * @param filePath 文件的路径，可以是相对路径也可以是绝对路径
     * @return 对应的文件名
     * @since 1.0
     */
    public static String getFileName(String filePath) {
        File file = new File(filePath);
        return file.getName();
    }
 
    /**
     * 从文件名得到文件绝对路径。
     *
     * @param fileName 文件名
     * @return 对应的文件路径
     * @since 1.0
     */
    public static String getFilePath(String fileName) {
        File file = new File(fileName);
        return file.getAbsolutePath();
    }
 
    /**
     * 将DOS/Windows格式的路径转换为UNIX/Linux格式的路径。
     * 其实就是将路径中的"\"全部换为"/"，因为在某些情况下我们转换为这种方式比较方便，
     * 某中程度上说"/"比"\"更适合作为路径分隔符，而且DOS/Windows也将它当作路径分隔符。
     *
     * @param filePath 转换前的路径
     * @return 转换后的路径
     * @since 1.0
     */
    public static String toUNIXpath(String filePath) {
        return filePath.replace('\\', '/');
    }
 
    /**
     * 从文件名得到UNIX风格的文件绝对路径。
     *
     * @param fileName 文件名
     * @return 对应的UNIX风格的文件路径
     * @see #toUNIXpath(String filePath) toUNIXpath
     * @since 1.0
     */
    public static String getUNIXfilePath(String fileName) {
        File file = new File(fileName);
        return toUNIXpath(file.getAbsolutePath());
    }
 
    /**
     * 得到文件的类型。
     * 实际上就是得到文件名中最后一个“.”后面的部分。
     *
     * @param fileName 文件名
     * @return 文件名中的类型部分
     * @since 1.0
     */
    public static String getTypePart(String fileName) {
        int point = fileName.lastIndexOf('.');
        int length = fileName.length();
        if (point == -1 || point == length - 1) {
            return "";
        } else {
            return fileName.substring(point + 1, length);
        }
    }
 
    /**
     * 得到文件的类型。
     * 实际上就是得到文件名中最后一个“.”后面的部分。
     *
     * @param file 文件
     * @return 文件名中的类型部分
     * @since 1.0
     */
    public static String getFileType(File file) {
        return getTypePart(file.getName());
    }
 
    /**
     * 得到文件的名字部分。
     * 实际上就是路径中的最后一个路径分隔符后的部分。
     *
     * @param fileName 文件名
     * @return 文件名中的名字部分
     * @since 1.0
     */
    public static String getNamePart(String fileName) {
        int point = getPathLsatIndex(fileName);
        int length = fileName.length();
        if (point == -1) {
            return fileName;
        } else if (point == length - 1) {
            int secondPoint = getPathLsatIndex(fileName, point - 1);
            if (secondPoint == -1) {
                if (length == 1) {
                    return fileName;
                } else {
                    return fileName.substring(0, point);
                }
            } else {
                return fileName.substring(secondPoint + 1, point);
            }
        } else {
            return fileName.substring(point + 1);
        }
    }
 
    /**
     * 得到文件名中的父路径部分。
     * 对两种路径分隔符都有效。
     * 不存在时返回""。
     * 如果文件名是以路径分隔符结尾的则不考虑该分隔符，例如"/path/"返回""。
     *
     * @param fileName 文件名
     * @return 父路径，不存在或者已经是父目录时返回""
     * @since 1.0
     */
    public static String getPathPart(String fileName) {
        int point = getPathLsatIndex(fileName);
        int length = fileName.length();
        if (point == -1) {
            return "";
        } else if (point == length - 1) {
            int secondPoint = getPathLsatIndex(fileName, point - 1);
            if (secondPoint == -1) {
                return "";
            } else {
                return fileName.substring(0, secondPoint);
            }
        } else {
            return fileName.substring(0, point);
        }
    }
 
    /**
     * 得到路径分隔符在文件路径中首次出现的位置。
     * 对于DOS或者UNIX风格的分隔符都可以。
     *
     * @param fileName 文件路径
     * @return 路径分隔符在路径中首次出现的位置，没有出现时返回-1。
     * @since 1.0
     */
    public static int getPathIndex(String fileName) {
        int point = fileName.indexOf('/');
        if (point == -1) {
            point = fileName.indexOf('\\');
        }
        return point;
    }
 
    /**
     * 得到路径分隔符在文件路径中指定位置后首次出现的位置。
     * 对于DOS或者UNIX风格的分隔符都可以。
     *
     * @param fileName  文件路径
     * @param fromIndex 开始查找的位置
     * @return 路径分隔符在路径中指定位置后首次出现的位置，没有出现时返回-1。
     * @since 1.0
     */
    public static int getPathIndex(String fileName, int fromIndex) {
        int point = fileName.indexOf('/', fromIndex);
        if (point == -1) {
            point = fileName.indexOf('\\', fromIndex);
        }
        return point;
    }
 
    /**
     * 得到路径分隔符在文件路径中最后出现的位置。
     * 对于DOS或者UNIX风格的分隔符都可以。
     *
     * @param fileName 文件路径
     * @return 路径分隔符在路径中最后出现的位置，没有出现时返回-1。
     * @since 1.0
     */
    public static int getPathLsatIndex(String fileName) {
        int point = fileName.lastIndexOf('/');
        if (point == -1) {
            point = fileName.lastIndexOf('\\');
        }
        return point;
    }
 
    /**
     * 得到路径分隔符在文件路径中指定位置前最后出现的位置。
     * 对于DOS或者UNIX风格的分隔符都可以。
     *
     * @param fileName  文件路径
     * @param fromIndex 开始查找的位置
     * @return 路径分隔符在路径中指定位置前最后出现的位置，没有出现时返回-1。
     * @since 1.0
     */
    public static int getPathLsatIndex(String fileName, int fromIndex) {
        int point = fileName.lastIndexOf('/', fromIndex);
        if (point == -1) {
            point = fileName.lastIndexOf('\\', fromIndex);
        }
        return point;
    }
 
    /**
     * 将文件名中的类型部分去掉。
     *
     * @param filename 文件名
     * @return 去掉类型部分的结果
     * @since 1.0
     */
    public static String trimType(String filename) {
        int index = filename.lastIndexOf(".");
        if (index != -1) {
            return filename.substring(0, index);
        } else {
            return filename;
        }
    }
 
    /**
     * 得到相对路径。
     * 文件名不是目录名的子节点时返回文件名。
     *
     * @param pathName 目录名
     * @param fileName 文件名
     * @return 得到文件名相对于目录名的相对路径，目录下不存在该文件时返回文件名
     * @since 1.0
     */
    public static String getSubpath(String pathName, String fileName) {
        int index = fileName.indexOf(pathName);
        if (index != -1) {
            return fileName.substring(index + pathName.length() + 1);
        } else {
            return fileName;
        }
    }
 
    /**
     * 检查给定目录的存在性
     * 保证指定的路径可用，如果指定的路径不存在，那么建立该路径，可以为多级路径
     *
     * @param path
     * @return 真假值
     * @since 1.0
     */
    public static final boolean pathValidate(String path) {
        //String path="d:/web/www/sub";
        //System.out.println(path);
        //path = getUNIXfilePath(path);
 
        //path = ereg_replace("^\\/+", "", path);
        //path = ereg_replace("\\/+$", "", path);
        String[] arraypath = path.split("/");
        String tmppath = "";
        for (int i = 0; i < arraypath.length; i++) {
            tmppath += "/" + arraypath[i];
            File d = new File(tmppath.substring(1));
            if (!d.exists()) { //检查Sub目录是否存在
                System.out.println(tmppath.substring(1));
                if (!d.mkdir()) {
                    return false;
                }
            }
        }
        return true;
    }
 
    /**
     * 读取文件的内容
     * 读取指定文件的内容
     *
     * @param path 为要读取文件的绝对路径
     * @return 以行读取文件后的内容。
     * @since 1.0
     */
    public static final String getFileContent(String path) throws IOException {
        String filecontent = "";
        try {
            File f = new File(path);
            if (f.exists()) {
                FileReader fr = new FileReader(path);
                BufferedReader br = new BufferedReader(fr); //建立BufferedReader对象，并实例化为br
                String line = br.readLine(); //从文件读取一行字符串
                //判断读取到的字符串是否不为空
                while (line != null) {
                    filecontent += line + "\n";
                    line = br.readLine(); //从文件中继续读取一行数据
                }
                br.close(); //关闭BufferedReader对象
                fr.close(); //关闭文件
            }
 
        } catch (IOException e) {
            throw e;
        }
        return filecontent;
    }
 
    /**
     * 根据内容生成文件
     *
     * @param path          要生成文件的绝对路径，
     * @param modulecontent 文件的内容。
     * @return 真假值
     * @since 1.0
     */
    public static final boolean genModuleTpl(String path, String modulecontent) throws IOException {
 
        path = getUNIXfilePath(path);
        String[] patharray = path.split("\\/");
        String modulepath = "";
        for (int i = 0; i < patharray.length - 1; i++) {
            modulepath += "/" + patharray[i];
        }
        File d = new File(modulepath.substring(1));
        if (!d.exists()) {
            if (!pathValidate(modulepath.substring(1))) {
                return false;
            }
        }
        try {
            FileWriter fw = new FileWriter(path); //建立FileWriter对象，并实例化fw
            //将字符串写入文件
            fw.write(modulecontent);
            fw.close();
        } catch (IOException e) {
            throw e;
        }
        return true;
    }
 
    /**
     * 获取图片文件的扩展名（发布系统专用）
     *
     * @param pic_path 为图片名称加上前面的路径不包括扩展名
     * @return 图片的扩展名
     * @since 1.0
     */
    public static final String getPicExtendName(String pic_path) {
        pic_path = getUNIXfilePath(pic_path);
        String pic_extend = "";
        if (isFileExist(pic_path + ".gif")) {
            pic_extend = ".gif";
        }
        if (isFileExist(pic_path + ".jpeg")) {
            pic_extend = ".jpeg";
        }
        if (isFileExist(pic_path + ".jpg")) {
            pic_extend = ".jpg";
        }
        if (isFileExist(pic_path + ".png")) {
            pic_extend = ".png";
        }
        return pic_extend; //返回图片扩展名
    }
 
    /**
     * 拷贝文件
     *
     * @param in  输入文件
     * @param out 输出文件
     * @return
     * @throws Exception
     */
    public static final boolean CopyFile(File in, File out) throws Exception {
        try {
            FileInputStream fis = new FileInputStream(in);
            FileOutputStream fos = new FileOutputStream(out);
            byte[] buf = new byte[1024];
            int i = 0;
            while ((i = fis.read(buf)) != -1) {
                fos.write(buf, 0, i);
            }
            fis.close();
            fos.close();
            return true;
        } catch (IOException ie) {
            ie.printStackTrace();
            return false;
        }
    }
 
    /**
     * 拷贝文件
     *
     * @param infile  输入字符串
     * @param outfile 输出字符串
     * @return
     * @throws Exception
     */
    public static final boolean CopyFile(String infile, String outfile) throws Exception {
        try {
            File in = new File(infile);
            File out = new File(outfile);
            return CopyFile(in, out);
        } catch (IOException ie) {
            ie.printStackTrace();
            return false;
        }
 
    }
 
    /**
     * 把内容content写的path文件中
     *
     * @param content 输入内容
     * @param path 文件路径
     * @return
     */
    public static boolean SaveFileAs(String content, String path) {
        FileWriter fw = null;
        try {
            fw = new FileWriter(new File(path), false);
            if (content != null) {
                fw.write(content);
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            if (fw != null) {
                try {
                    fw.flush();
                    fw.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return true;
    }
 
    /**
     * 以字节为单位读取文件，常用于读二进制文件，如图片、声音、影像等文件。
     */
    public static byte[] readFileByBytes(String fileName) throws IOException {
        FileInputStream in = new FileInputStream(fileName);
        byte[] bytes = null;
        try {
 
            ByteArrayOutputStream out = new ByteArrayOutputStream(1024);
 
            byte[] temp = new byte[1024];
 
            int size = 0;
 
            while ((size = in.read(temp)) != -1) {
                out.write(temp, 0, size);
            }
 
            in.close();
 
            bytes = out.toByteArray();
 
        } catch (Exception e1) {
            e1.printStackTrace();
        } finally {
            if (in != null) {
                in.close();
            }
        }
        return bytes;
    }
 
    /**
     * 以字符为单位读取文件，常用于读文本，数字等类型的文件
     */
    public static void readFileByChars(String fileName) {
        File file = new File(fileName);
        Reader reader = null;
        try {
            System.out.println("以字符为单位读取文件内容，一次读一个字节：");
            // 一次读一个字符
            reader = new InputStreamReader(new FileInputStream(file));
            int tempchar;
            while ((tempchar = reader.read()) != -1) {
                // 对于windows下，\r\n这两个字符在一起时，表示一个换行。
                // 但如果这两个字符分开显示时，会换两次行。
                // 因此，屏蔽掉\r，或者屏蔽\n。否则，将会多出很多空行。
                if (((char) tempchar) != '\r') {
                    System.out.print((char) tempchar);
                }
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            System.out.println("以字符为单位读取文件内容，一次读多个字节：");
            // 一次读多个字符
            char[] tempchars = new char[30];
            int charread = 0;
            reader = new InputStreamReader(new FileInputStream(fileName));
            // 读入多个字符到字符数组中，charread为一次读取字符数
            while ((charread = reader.read(tempchars)) != -1) {
                // 同样屏蔽掉\r不显示
                if ((charread == tempchars.length)
                        && (tempchars[tempchars.length - 1] != '\r')) {
                    System.out.print(tempchars);
                } else {
                    for (int i = 0; i < charread; i++) {
                        if (tempchars[i] == '\r') {
                            continue;
                        } else {
                            System.out.print(tempchars[i]);
                        }
                    }
                }
            }
 
        } catch (Exception e1) {
            e1.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e1) {
                }
            }
        }
    }
 
    /**
     * 以行为单位读取文件，常用于读面向行的格式化文件
     */
	public static List<String> readFileByLines(String fileName) {
        List<String> returnString = new ArrayList<String>();
        File file = new File(fileName);
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String tempString = null;
            int line = 1;
            // 一次读入一行，直到读入null为文件结束
            while ((tempString = reader.readLine()) != null) {
                // 显示行号
                returnString.add(tempString);
                line++;
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e1) {
                }
            }
        }
        return returnString;
    }
 
    /**
     * 随机读取文件内容
     */
    public static void readFileByRandomAccess(String fileName) {
        RandomAccessFile randomFile = null;
        try {
            System.out.println("随机读取一段文件内容：");
            // 打开一个随机访问文件流，按只读方式
            randomFile = new RandomAccessFile(fileName, "r");
            // 文件长度，字节数
            long fileLength = randomFile.length();
            // 读文件的起始位置
            int beginIndex = (fileLength > 4) ? 4 : 0;
            // 将读文件的开始位置移到beginIndex位置。
            randomFile.seek(beginIndex);
            byte[] bytes = new byte[10];
            int byteread = 0;
            // 一次读10个字节，如果文件内容不足10个字节，则读剩下的字节。
            // 将一次读取的字节数赋给byteread
            while ((byteread = randomFile.read(bytes)) != -1) {
                System.out.write(bytes, 0, byteread);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (randomFile != null) {
                try {
                    randomFile.close();
                } catch (IOException e1) {
                }
            }
        }
    }
 
    /**
     * 读取文件内容
     *
     * @param fileName
     * @return
     */
    public static String readFileAll(String fileName) {
        String encoding = "UTF-8";
        File file = new File(fileName);
        Long filelength = file.length();
        byte[] filecontent = new byte[filelength.intValue()];
        try {
            FileInputStream in = new FileInputStream(file);
            in.read(filecontent);
            in.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            return new String(filecontent, encoding);
        } catch (UnsupportedEncodingException e) {
            System.err.println("The OS does not support " + encoding);
            e.printStackTrace();
            return "";
        }
    }
 
    /**
     * 显示输入流中还剩的字节数
     */
    private static void showAvailableBytes(InputStream in) {
        try {
            System.out.println("当前字节输入流中的字节数为:" + in.available());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 将base64字符串，生成文件
     */
    public static File convertBase64ToFile(String fileBase64String, String filePath, String fileName) {

        BufferedOutputStream bos = null;
        FileOutputStream fos = null;
        File file = null;
        try {
            File dir = new File(filePath);
            if (!dir.exists() && dir.isDirectory()) {//判断文件目录是否存在
                dir.mkdirs();
            }

            BASE64Decoder decoder = new BASE64Decoder();
            byte[] bfile = decoder.decodeBuffer(fileBase64String);

            file = new File(filePath + File.separator + fileName);
            fos = new FileOutputStream(file);
            bos = new BufferedOutputStream(fos);
            bos.write(bfile);
            return file;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (bos != null) {
                try {
                    bos.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
            }
        }
    }
    
    /**
     * 本地文件（图片、excel等）转换成Base64字符串
     *
     * @param imgPath     
     */
    public static String convertFileToBase64(String imgPath) {
        byte[] data = null;
        // 读取图片字节数组
        try {
            InputStream in = new FileInputStream(imgPath);
            System.out.println("文件大小（字节）="+in.available());
            data = new byte[in.available()];
            in.read(data);
            in.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 对字节数组进行Base64编码，得到Base64编码的字符串
      //  BASE64Encoder encoder = new BASE64Encoder();
       // String base64Str = encoder.encode(data);
        
        Base64.Encoder encoderBase = Base64.getEncoder();
        String base64Str = encoderBase.encodeToString(data);
        
        return base64Str;
    }
    
    /**
     * 将base64字符串转成语音文件
     * @param base64Str base64字符串
     * @throws IOException 异常外抛
     */
    public static void bytesToFile(String base64Str, String filePath, String fileName) {
    	if (base64Str.contains("data:")) {
    	    int start = base64Str.indexOf(",");
    	    base64Str = base64Str.substring(start + 1);
    	}
        byte[] bytes = Base64.getDecoder().decode(base64Str);
        try {
        	FileOutputStream fileOutputStream = new FileOutputStream(new File(filePath + File.separator + fileName));
        	FileChannel fileChannel = fileOutputStream.getChannel();
            ByteBuffer buffer = ByteBuffer.allocate(bytes.length);
            buffer.put(bytes);
            buffer.flip();
            fileChannel.write(buffer);
            System.out.println("base64字节数组转文件----完成");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        // StringBuilder aa = new StringBuilder("data:audio/mp3;base64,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AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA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AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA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//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA//uUxAADwAABpAAAACAAADSAAAAETEFNRQMACQgABAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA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");
        // bytesToFile(aa.toString(),"D:\\","aaaaaa.mp3");
       // System.out.println(imgBase64Str);
       // System.out.println("Base64字符串length="+imgBase64Str.length());

    }
}