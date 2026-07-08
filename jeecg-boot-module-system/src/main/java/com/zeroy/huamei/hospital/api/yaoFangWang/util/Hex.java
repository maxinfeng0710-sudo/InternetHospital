package com.zeroy.huamei.hospital.api.yaoFangWang.util;


public class Hex {
	
	public static byte[] toBytes(String hex)
	{
		byte[] buf = new byte[hex.length()/2];
		for (int i = 0, j = 0; i < hex.length(); i+=2, j++)
		{
			int b = Integer.parseInt(hex.substring(i, i+2), 16);
			buf[j] = (byte)b;
		}
		return buf;
	}
	
	public static String toString(byte[] buf)
	{
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < buf.length; i++)
		{
			byte b = buf[i];
			sb.append(String.format("%02x", b & 0xff));
		}
		return sb.toString();
	}

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		String str = "5390307aa9119d1ac1672def";
		byte[] buf = Hex.toBytes(str);
		System.out.println(Hex.toString(buf));
		System.out.println(Hex.toString(new byte[16]));

	}

}
