package com.example.service;

import com.example.entity.vo.response.TorrentInfoVO;

import java.util.List;

public interface BTService {
    String login();

    List<TorrentInfoVO> getList();

    String add(String magnetUri);

    String delete(String hash);

    String pause(String hash);

    String resume(String hash);

    String batchDelete(List<String> hashes);

    String batchPause(List<String> hashes);

    String batchResume(List<String> hashes);

    boolean checkConnection();
}