package com.zeroy.huamei.hospital.im.entity;

import java.io.Serializable;

import com.alibaba.fastjson.JSONObject;

import lombok.Data;

@SuppressWarnings("serial")
@Data
public class ImageResult<T>  implements Serializable{

	//"{\"code\": 0, \"msg\": \"\", \"data\": { \"src\": \"" + str + "\" } }"

	private Integer code = 0;
	private String msg = "";
	private JSONObject data = null;

	public static<T> ImageResult<T> OK(String src) {
		ImageResult<T> r = new ImageResult<T>();
		r.setData(JSONObject.parseObject("{ \"src\": \"" + src + "\" } "));
		return r;
	}
	public static<T> ImageResult<T> error(String src) {
		ImageResult<T> r = new ImageResult<T>();
		r.setCode(500);
		r.setMsg(src);
		return r;
	}
	
}
