package com.example.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.entity.vo.response.TorrentInfoVO;
import com.example.service.BTService;
import jakarta.annotation.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class BTServiceImpl implements BTService {
    @Resource
    RestTemplate restTemplate;
    private String cookie;

    private static final String QB_URL = "http://localhost:8081";

    @Override
    public String login() {
        String url = QB_URL + "/api/v2/auth/login";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("username", "admin");
        body.add("password", "123456");

        ResponseEntity<String> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                String.class
        );

        cookie = response.getHeaders().getFirst("Set-Cookie");
        return cookie != null ? "登录成功" : "登录失败";
    }

    @Override
    public List<TorrentInfoVO> getList() {
        ensureLogin();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/info",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class
            );
            return parse(response.getBody());
        } catch (RestClientException e) {
            cookie = null;
            return new ArrayList<>();
        }
    }

    @Override
    public String add(String magnetUri) {
        ensureLogin();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("urls", magnetUri);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/add",
                    HttpMethod.POST,
                    new HttpEntity<>(body, headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "添加成功";
            }
            return "添加失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public String delete(String hash) {
        ensureLogin();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/delete?hashes=" + hash + "&deleteFiles=false",
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "删除成功";
            }
            return "删除失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public String pause(String hash) {
        ensureLogin();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/pause?hashes=" + hash,
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "暂停成功";
            }
            return "暂停失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public String resume(String hash) {
        ensureLogin();

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/resume?hashes=" + hash,
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "恢复成功";
            }
            return "恢复失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public String batchDelete(List<String> hashes) {
        ensureLogin();
        String hashStr = String.join("|", hashes);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/delete?hashes=" + hashStr + "&deleteFiles=false",
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "批量删除成功";
            }
            return "批量删除失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public String batchPause(List<String> hashes) {
        ensureLogin();
        String hashStr = String.join("|", hashes);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/pause?hashes=" + hashStr,
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "批量暂停成功";
            }
            return "批量暂停失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public String batchResume(List<String> hashes) {
        ensureLogin();
        String hashStr = String.join("|", hashes);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Cookie", cookie);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/torrents/resume?hashes=" + hashStr,
                    HttpMethod.POST,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (response.getStatusCode().is2xxSuccessful()) {
                return "批量恢复成功";
            }
            return "批量恢复失败";
        } catch (RestClientException e) {
            cookie = null;
            return "连接失败";
        }
    }

    @Override
    public boolean checkConnection() {
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    QB_URL + "/api/v2/auth/login",
                    HttpMethod.POST,
                    null,
                    String.class
            );
            return response.getStatusCode().is2xxSuccessful();
        } catch (ResourceAccessException e) {
            return false;
        } catch (RestClientException e) {
            return true;
        }
    }

    private void ensureLogin() {
        if (cookie == null) {
            login();
        }
    }

    private List<TorrentInfoVO> parse(String body) {
        List<TorrentInfoVO> list = new ArrayList<>();
        if (body == null || body.isEmpty()) {
            return list;
        }

        try {
            JSONArray array = JSONArray.parseArray(body);
            for (int i = 0; i < array.size(); i++) {
                JSONObject obj = array.getJSONObject(i);
                TorrentInfoVO vo = new TorrentInfoVO();
                vo.setHash(obj.getString("hash"));
                vo.setName(obj.getString("name"));
                vo.setProgress(obj.getDouble("progress"));
                vo.setState(mapState(obj.getString("state")));
                vo.setDlspeed(formatSpeed(obj.getLong("dlspeed")));
                vo.setUpspeed(formatSpeed(obj.getLong("upspeed")));
                list.add(vo);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    private String mapState(String qbState) {
        if (qbState == null) {
            return "unknown";
        }
        return switch (qbState.toLowerCase()) {
            case "downloading" -> "downloading";
            case "completed", "seeding" -> "completed";
            case "paused", "pausedup", "pauseddl" -> "paused";
            case "error", "missingfiles" -> "error";
            default -> "unknown";
        };
    }

    private String formatSpeed(long bytesPerSecond) {
        if (bytesPerSecond < 1024) {
            return bytesPerSecond + " B/s";
        } else if (bytesPerSecond < 1024 * 1024) {
            return String.format("%.1f KB/s", bytesPerSecond / 1024.0);
        } else {
            return String.format("%.1f MB/s", bytesPerSecond / (1024.0 * 1024));
        }
    }
}