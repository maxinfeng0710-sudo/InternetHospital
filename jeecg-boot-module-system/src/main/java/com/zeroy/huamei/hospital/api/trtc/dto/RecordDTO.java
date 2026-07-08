package com.zeroy.huamei.hospital.api.trtc.dto;

import lombok.Data;

@Data
public class RecordDTO {
    // 用户 APPID
    private Integer appid;
    // 推流域名
    private String app;
    // 推流路径
    private String appname;
    // 直播流名称
    private String stream_id;
    // 同直播流名称
    private String channel_id;
    // 点播 file ID，在 云点播平台 可以唯一定位一个点播视频文件
    private String file_id;
    // 点播文件 ID
    private String record_file_id;
    // FLV，HLS，MP4，AAC
    private String file_format;
    // 录制任务 ID，仅 API 创建的录制任务有意义，即 CreateRecordTask 返回的任务 ID
    private String task_id;
    // 录制任务开始写文件的时间；不能以该值作为录制内容的开始时间
    // 录制内容的开始时间 = end_time – duration
    private Long start_time;
    // 录制任务结束写文件的时间
    private Long end_time;
    // 录制任务开始写文件的时间，微秒部分
    private Integer start_time_usec;
    // 录制任务结束写文件的时间，微秒部分
    private Integer end_time_usec;
    // 录制文件时长，单位秒
    private Long duration;
    // 录制文件大小，单位字节
    private Long file_size;
    // 用户推流 URL 所带参数（自定义）
    private String stream_param;
    // 录制文件下载 URL
    private String video_url;
    // 录制开始拉流收到的首帧 pts （并不一定是文件首帧 pts）
    private Integer media_start_time;
    // 录制从转码拉流录制对应的码率（单位 kbps）
    private Integer record_bps;
    // string，json 对象字符串
    // json对象包含多个字段，其中：
    // video_codec 为推流视频 codec 名称
    // resolution 为推流视频分辨率
    // 以上均为录制回调扩展字段，仅供业务参考。不建议业务逻辑强依赖这些字段。
    private String callback_ext;
}
