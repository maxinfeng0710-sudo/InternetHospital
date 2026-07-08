package com.zeroy.huamei.hospital.api.yaoFangWang.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.RandomAccessFile;
import java.security.MessageDigest;

import org.apache.commons.io.FileUtils;

public class MD5 {
	public static String hashBytes(byte[] bts) {
		if (bts == null || bts.length == 0)
			return null;
		String s = null;
		try {
			MessageDigest md = MessageDigest.getInstance("MD5");
			md.update(bts);
			s = Hex.toString(md.digest());

		} catch (Exception e) {
			e.printStackTrace();
		}
		return s;
	}

	public static String hash(String str) {
		if (str == null || str.isEmpty())
			return null;
		return hashBytes(str.getBytes());
	}
	
	public static String hashFileBytes(byte[] bts) {
		if (bts == null || bts.length == 0)
			return null;
		int len = bts.length;
		try{
			byte[] data = null;
			int limit = 10*1024*1024;
			int size = limit/2;
			if(len < limit){
				data = bts;
			}
			else{
				ByteArrayOutputStream bos = new ByteArrayOutputStream();
				bos.write(bts, 0, size);
				bos.write(bts, len - size, size);
				data = bos.toByteArray();
				bos.close();
			}
			if (data == null || data.length == 0)
				return null;
			return hashBytes(data);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}

	public static String hashFile(String filePath) {
		if (filePath == null || filePath.isEmpty())
			return null;
		File file = new File(filePath);
		if(!file.exists() || file.isDirectory())
			return null;
		long len = file.length();
		try{
			byte[] bts = null;
			int limit = 10*1024*1024;
			int size = limit/2;
			if(len < limit){
				bts = FileUtils.readFileToByteArray(file);
			}
			else{
				bts = new byte[limit];
				RandomAccessFile raf = new RandomAccessFile(file, "r");
				raf.seek(0);
				raf.read(bts, 0, size);
				raf.seek(len - size);
				raf.read(bts, size, size);
				raf.close();
			}
			if (bts == null || bts.length == 0)
				return null;
			return hashBytes(bts);
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return null;
	}



	public static void main(String[] args) {
		try {
//			String str = "dfs://1/0/e3e3f14e9ee24c42a5b6e8d475f6334b.jpg.400x300.jpg";
//			System.out.println(MD5.hash(str));
			String path1 = "C:\\Users\\sssxyd\\Desktop\\Books\\Qt5CGUIProgramming_jb51.rar";
			String path2 = "C:\\Users\\sssxyd\\Desktop\\Books\\DfsAPI.java";
			byte[] bts = FileUtils.readFileToByteArray(new File(path1));
			System.out.println(MD5.hashFile(path1));
			System.out.println(MD5.hashFileBytes(bts));
			
			bts = FileUtils.readFileToByteArray(new File(path2));
			System.out.println(MD5.hashFile(path2));
			System.out.println(MD5.hashBytes(bts));
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
