package com.example.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.example.entity.vo.response.TorrentInfoVO;
import com.example.service.BTService;
import jakarta.annotation.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;


@Service
public class BTServiceImpl implements BTService {
    @Resource
    RestTemplate restTemplate;
    private String cookie;

    private static final String QB_URL = "http://localhost:8081";

    public String login() {

        String url =
                QB_URL + "/api/v2/auth/login";

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_FORM_URLENCODED
        );

        MultiValueMap<String,String> body =
                new LinkedMultiValueMap<>();

        body.add("username","admin");
        body.add("password","123456");

        ResponseEntity<String> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        new HttpEntity<>(body,headers),
                        String.class
                );

        cookie =
                response.getHeaders()
                        .getFirst("Set-Cookie");

        return null;
    }

    @Override
    public List<TorrentInfoVO> getList() {
        HttpHeaders headers =
                new HttpHeaders();

        headers.add("Cookie", cookie);

        ResponseEntity<String> response =
                restTemplate.exchange(
                        QB_URL + "/api/v2/torrents/info",
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        String.class
                );

        return parse(response.getBody());
    }

    private List<TorrentInfoVO> parse(String body) {
        JSONObject object = JSONObject.parseObject(body);
        System.out.println(body);
        return new ArrayList<TorrentInfoVO>();
    }

}
