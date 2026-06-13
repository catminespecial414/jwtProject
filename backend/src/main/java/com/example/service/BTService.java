package com.example.service;

import com.example.entity.vo.response.TorrentInfoVO;

import java.util.List;

public interface BTService {
    String login();

    List<TorrentInfoVO> getList();
}
