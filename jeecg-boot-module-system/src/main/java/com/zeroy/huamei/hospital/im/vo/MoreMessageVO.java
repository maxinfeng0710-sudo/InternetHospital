package com.zeroy.huamei.hospital.im.vo;

import com.zeroy.huamei.hospital.messages.entity.Messages;
import lombok.Data;

@Data
public class MoreMessageVO extends Messages {

    private String name;
    private String avatar;

    public MoreMessageVO(){}

    public MoreMessageVO(Messages messages){
        super.setId(messages.getId());
        super.setMessages(messages.getMessages());
        super.setStatus(messages.getStatus());
        super.setCreateTime(messages.getCreateTime());
        super.setFromId(messages.getFromId());
        super.setToId(messages.getToId());
        super.setInterrogationId(messages.getInterrogationId());
        super.setType(messages.getType());
    }

}
