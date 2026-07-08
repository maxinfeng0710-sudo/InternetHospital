package com.zeroy.huamei.hospital.doctor.mapper;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zeroy.huamei.hospital.doctor.vo.MedicinalVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lty
 */
public interface MedicinalMapper {

    List<MedicinalVO> getMedicinals(@Param("name") String name,
                                    @Param("menuIds") List<Object> menuIds,
                                    @Param("medicinalType") Integer medicinalType,
                                    IPage page);

    List<MedicinalVO> getAllMedicinals(@Param("name") String name,
                                       @Param("medicinalType") Integer medicinalType,
                                       @Param("menuIds") List menuIds,
                                       @Param("pageNo") Integer pageNo,
                                       @Param("pageSize") Integer pageSize);

    List<MedicinalVO> getMedicinalsYf(@Param("name") String name,
                                    @Param("medicinalType") Integer medicinalType,
                                    IPage page);

    List<MedicinalVO> getMedicinalsYFW(@Param("name") String name,
                                       @Param("menuIds") List<Object> menuIds,
                                       @Param("medicinalType") Integer medicinalType,
                                       IPage page);



    List<MedicinalVO> getMedicinalsDingDang(@Param("name") String name,@Param("merchantId") String merchantId,
                                    IPage page);
}
