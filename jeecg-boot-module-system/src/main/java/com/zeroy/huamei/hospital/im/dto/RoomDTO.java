package com.zeroy.huamei.hospital.im.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class RoomDTO {
    @NotNull
    private Long interrogationId;
    @NotNull
    private Long patientId;
    //@NotNull
    private Long doctorId;
    @NotNull
    private Long roomId;
}
