package com.zeroy.huamei.hospital.api.common.dto.yanxiaoyi.exam;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Data;

/**
 * @author MXF
 * @date 2024/8/5
 */

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = OsdiExam.class, name = "q"),
        @JsonSubTypes.Type(value = MExam.class, name = "m"),
        @JsonSubTypes.Type(value = TmhExam.class, name = "tmh"),
        @JsonSubTypes.Type(value = BaExam.class, name = "ba"),
        @JsonSubTypes.Type(value = ReaExam.class, name = "rea"),
        @JsonSubTypes.Type(value = NitbutExam.class, name = "nitbut"),
        @JsonSubTypes.Type(value = PmaExam.class, name = "pma"),
        @JsonSubTypes.Type(value = CfsExam.class, name = "cfs"),
        @JsonSubTypes.Type(value = FtbutExam.class, name = "ftbut"),
        @JsonSubTypes.Type(value = OspExam.class, name = "osp")
})
@Data
public abstract class SelectedExam {
    private String type;

    public String getType() {
        return type;
    }
}
