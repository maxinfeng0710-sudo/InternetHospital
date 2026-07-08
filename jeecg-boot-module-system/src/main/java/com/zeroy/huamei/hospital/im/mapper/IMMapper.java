package com.zeroy.huamei.hospital.im.mapper;

import com.zeroy.huamei.hospital.im.vo.IMMessageVO;
import com.zeroy.huamei.hospital.messages.vo.MessagesVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.List;

/**
 * @Description: IM
 * @Author: zeroy-cloud
 * @Date: 2021-07-04
 * @Version: V1.0
 */
public interface IMMapper {

    List<MessagesVO> getOfflineMessagesFromPatient(@Param("fromId") String fromId,
                                                   @Param("status") Integer status,
                                                   @Param("wzid") String wzid);

    List<MessagesVO> getOfflineMessagesBySelfFormDoctor(@Param("toId") String toId,
                                                        @Param("status") Integer status,
                                                        @Param("wzid") String wzid);

    List<MessagesVO> getOfflineMessagesBySelfFormPatient(@Param("fromId") String fromId,
                                                        @Param("status") Integer status,
                                                        @Param("wzid") String wzid);

    List<MessagesVO> getOfflineMessagesFromDoctor(@Param("fromId") String fromId,
                                                  @Param("toId") String toId,
                                                  @Param("status") Integer status,
                                                  @Param("wzid") String wzid);

    @Select("SELECT T.*FROM "
            + "                                (SELECT  A.*, "
            + "                                        B.NAME FROMNAME, "
            + "                                        B.PHOTO U_HEADPORTRAIT, "
            + "                                        C.DOCTOR_NAME TONAME "
            + "                                        FROM IM_MESSAGES A "
            + "                                        LEFT JOIN ZEROY_PERSON B "
            + "                                        ON A.M_FROMUSERID = B.HXID "
            + "                                        LEFT JOIN ZEROY_DOCTOR C "
            + "                                        ON A.M_TOUSERID = C.DOCTOR_ID "
            + "                                        WHERE A.WZID = @WZID "
            + "                                UNION ALL "
            + "                                SELECT  A.*, "
            + "                                        B.DOCTOR_NAME FROMNAME, "
            + "                                        B.DOCTOR_IMG U_HEADPORTRAIT, "
            + "                                        C.NAME TONAME "
            + "                                        FROM IM_MESSAGES A "
            + "                                        LEFT JOIN ZEROY_DOCTOR B "
            + "                                        ON A.M_FROMUSERID = B.DOCTOR_ID "
            + "                                        LEFT JOIN ZEROY_PERSON C "
            + "                                        ON A.M_TOUSERID = C.HXID "
            + "                                        WHERE A.WZID = #{id} "
            + "                                )T WHERE FROMNAME IS NOT NULL OR TONAME IS NOT NULL ORDER BY M_TIME ASC  "
            + "                                )T ORDER BY M_TIME asc")
    public List<HashMap<String, Object>> getMoreMessageById(@Param("id") String id);

    List<IMMessageVO> getIMMessagesByQuoteId(@Param("id")String id);
}
