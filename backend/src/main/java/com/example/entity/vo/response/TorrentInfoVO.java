package com.example.entity.vo.response;

import com.example.entity.BaseData;
import lombok.Data;

@Data
public class TorrentInfoVO implements BaseData {
    String hash;
    String name;
    Double progress;
    String state;

    String dlspeed;
    String upspeed;

}
