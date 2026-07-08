/*
 Navicat Premium Data Transfer

 Source Server         : docker_ignore_case
 Source Server Type    : MySQL
 Source Server Version : 50739
 Source Host           : localhost:3307
 Source Schema         : hclient

 Target Server Type    : MySQL
 Target Server Version : 50739
 File Encoding         : 65001

 Date: 22/09/2022 21:37:11
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for jiuzt_prescription
-- ----------------------------
DROP TABLE IF EXISTS `jiuzt_prescription`;
CREATE TABLE `jiuzt_prescription`  (
  `id` bigint(20) NOT NULL,
  `step` tinyint(1) NULL DEFAULT NULL COMMENT '0-尚未调用接口；1-保存处方；2-标品查商品；3-获取确认订单页链接',
  `patient_id` int(11) NULL DEFAULT NULL COMMENT '用药人ID，九州通',
  `prescription_number` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '处方号',
  `prescription_image_url` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '处方中心URL，九州通',
  `jzt_claim_no` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '处方中心处方号，九州通',
  `merchant_shop_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商店id，九州通',
  `merchant_shop_logo` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商店logo，九州通',
  `merchant_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商店名，九州通',
  `confirm_order_url` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '确认订单页URL，九州通',
  `order_detail_url` varchar(1024) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '订单详情页URL，九州通',
  `retry_times` int(11) NULL DEFAULT NULL COMMENT '重试次数',
  `is_success` tinyint(1) NULL DEFAULT NULL COMMENT '1-成功；0-失败',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '九州通处方保存返回信息' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for jiuzt_prescription_sku
-- ----------------------------
DROP TABLE IF EXISTS `jiuzt_prescription_sku`;
CREATE TABLE `jiuzt_prescription_sku`  (
  `id` bigint(20) NOT NULL,
  `prescription_id` bigint(20) NULL DEFAULT NULL,
  `price` decimal(10, 2) NULL DEFAULT NULL COMMENT '价格',
  `stock` int(11) NULL DEFAULT NULL COMMENT '库存',
  `shop_sku_id` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '店铺商品ID',
  `sku_id` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '标品id',
  `update_time` bigint(20) NULL DEFAULT NULL COMMENT '更新时间（13位）',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '九州通标品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for jiuzt_express
-- ----------------------------
DROP TABLE IF EXISTS `jiuzt_express`;
CREATE TABLE `jiuzt_express`  (
    `id` bigint(20) NOT NULL,
    `delivery_company_id` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '物流公司编码',
    `delivery_company_name` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '物流公司名称',
    `delivery_express_nbr` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '物流单号',
    `good_receiver_mobile` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '收件人手机号',
    `order_logistics_time` datetime NULL DEFAULT NULL COMMENT '出库时间',
    `create_time` datetime NULL DEFAULT NULL,
    `order_no` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '订单编号',
    `order_id` bigint(20) NULL DEFAULT NULL COMMENT '订单ID',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for jiuzt_express_detail
-- ----------------------------
DROP TABLE IF EXISTS `jiuzt_express_detail`;
CREATE TABLE `jiuzt_express_detail`  (
    `id` bigint(20) NOT NULL,
    `express_id` bigint(20) NULL DEFAULT NULL COMMENT '快递id',
    `shop_sku_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '店铺商品ID',
    `sku_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '标品id',
    `shop_id` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商店id',
    `product_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品名',
    `product_item_out_num` decimal(18, 2) NULL DEFAULT NULL COMMENT '出库数量',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for jiuzt_order
-- ----------------------------
DROP TABLE IF EXISTS `jiuzt_order`;
CREATE TABLE `jiuzt_order`  (
                                `id` bigint(20) NOT NULL,
                                `prescription_number` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '处方编号',
                                `order_no` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '订单编号',
                                `amount` decimal(18, 2) NULL DEFAULT NULL COMMENT '订单总价',
                                `status` tinyint(1) NULL DEFAULT NULL COMMENT '0-未支付；1-已支付；2-已关闭',
                                `prescription_id` bigint(20) NULL DEFAULT NULL COMMENT '处方id',
                                PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for zeroy_codex_base
-- ----------------------------
DROP TABLE IF EXISTS `zeroy_codex_base`;
CREATE TABLE `zeroy_codex_base`  (
                                     `id` bigint(20) NOT NULL,
                                     `general_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品通用名',
                                     `custom_no` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '监管平台药品分类Code',
                                     `product_area` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '生产厂家',
                                     `approval_number` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '批准文号',
                                     `spec` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '规格',
                                     `source` int(11) NULL DEFAULT NULL COMMENT '来源：11-九州通；99-其它',
                                     `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
                                     `update_time` datetime NULL DEFAULT NULL COMMENT '修改时间',
                                     `medicinal_type` tinyint(1) NULL DEFAULT NULL COMMENT '分类：1-中药；2-西药',
                                     `is_enabled` tinyint(1) NULL DEFAULT NULL COMMENT '1-在售；0-下架',
                                     `price` decimal(18, 2) NULL DEFAULT NULL COMMENT '价格',
                                     `stock` int(11) NULL DEFAULT NULL COMMENT '库存',
                                     PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for zeroy_codex_jiuzt
-- ----------------------------
DROP TABLE IF EXISTS `zeroy_codex_jiuzt`;
CREATE TABLE `zeroy_codex_jiuzt`  (
                                      `id` bigint(20) NOT NULL,
                                      `code` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '九州通标品唯一标识',
                                      `base_id` bigint(20) NOT NULL COMMENT '药品基础表ID',
                                      `brand_id` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '品牌id',
                                      `brand_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '品牌名',
                                      `chinese_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品名字',
                                      `medical_product_type` int(11) NULL DEFAULT NULL COMMENT '商品类型:\r\n0-中西成药，1=中药，2-器械，3-保健食品，4-食品百货，5-化妆品，6消毒用品，7-进口其他，8-原料药',
                                      `medical_product_type_desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品类型描述(转字典以后)',
                                      `category_code` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '分类编码',
                                      `category_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '分类名称',
                                      `medical_type` int(11) NULL DEFAULT NULL COMMENT '药品类型\r\n1=处方药;2=OTC甲类;3=OTC乙类;4=其他;5=OTC甲类双跨;6=OTC乙类双跨',
                                      `medical_type_desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '药品类型描述',
                                      `medical_symptom` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '症状标签',
                                      `yiqing_flag` tinyint(1) UNSIGNED ZEROFILL NULL DEFAULT 0 COMMENT '是否疫情管控:0-否;1-是',
                                      `calculation_unit_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '计量单位名称',
                                      `medical_disease` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '疾病标签',
                                      `medical_potion_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '剂型',
                                      `medical_otc_type` int(11) NULL DEFAULT NULL COMMENT '医药处方药属性（0单轨处方药 1双轨处方药）',
                                      `medical_otc_type_desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '医药处方药属性转字典',
                                      `administration` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '药品服用方法计量单位名称',
                                      `administration_desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '药品服用方法计量单位名称描述',
                                      `bar_code` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品条形码',
                                      `consumption` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '药品单次用量（specification 药品用量）',
                                      `consumption_unit` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '药品单次用量（specification 药品用量）单位',
                                      `consumption_unit_desc` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '药品单次用量单位描述',
                                      `day_frequency` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '服用频次',
                                      `first_classification` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '一级分类',
                                      `second_classification` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '二级分类',
                                      `third_classification` varchar(64) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '三级分类',
                                      `commodity_form` varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '商品形式',
                                      PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
