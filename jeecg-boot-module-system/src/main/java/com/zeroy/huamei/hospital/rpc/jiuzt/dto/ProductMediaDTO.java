package com.zeroy.huamei.hospital.rpc.jiuzt.dto;

import lombok.Data;

/**
 * 商品图片对象
 * @author admin
 */
@Data
public class ProductMediaDTO {
    /**
     * 资源类型：0、图片 1、视频
     */
    private String clientType;
    /**
     * 0、不是主图 1、是主图
     */
    private String isMainPicture;
    /**
     * 商品id
     */
    private String merchantProdId;
    /**
     * 图片URL
     */
    private String pictureUrl;
    /**
     * 资源类型：0、图片 1、视频
     */
    private Integer type;
    /**
     * 视频URL
     */
    private String videoUrl;


    /**
     * 资源类型：图片
     */
    public static final int TYPE_IMAGE = 0;
    /**
     * 资源类型：视频
     */
    public static final int TYPE_VIDEO = 1;
    /**
     * 资源类型：是主图
     */
    public static final String IS_MAIN_PICTURE = "1";
    /**
     * 资源类型：不是主图
     */
    public static final String IS_NOT_MAIN_PICTURE = "0";
}
