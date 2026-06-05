package com.example.service.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.example.Utils.Const;
import com.example.entity.vo.response.WeatherVO;
import com.example.service.WeatherService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

@Service
@Slf4j
public class WeatherServiceImpl implements WeatherService {

    @Resource
    RestTemplate restTemplate;

    @Value("${spring.weather.key}")
    String apiKey;

    @Value("${spring.weather.weather-request-url}")
    String url;

    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Override
    public WeatherVO fetchWeather(double longitude, double latitude) {
        return fetchForumCache(longitude, latitude);
    }

    private WeatherVO fetchForumCache(double longitude, double latitude) {
        //去前两位
        log.info("{} {}", longitude, latitude);
        longitude = Math.round(longitude * 100.0) / 100.0;
        latitude = Math.round(latitude * 100.0) / 100.0;

        byte[] forObject = restTemplate.getForObject(url+"/geo/v2/city/lookup?location=" + longitude + "," + latitude + "&key=" + apiKey, byte[].class);
        JSONObject jsonObject = decompressToJson(forObject);
        System.out.println("解压后" + jsonObject.toJSONString());
        if (jsonObject == null) return null;
        JSONObject location = jsonObject.getJSONArray("location").getJSONObject(0);
        int id = location.getInteger("id");
        String key = Const.WEATHER_CACHE + id;
        String cache = stringRedisTemplate.opsForValue().get(key);
        if(cache != null) return JSONObject.parseObject(cache).to(WeatherVO.class);
        //如果没有,就新建一个:
        WeatherVO weatherVO = fetchFromAPI(id, location);
        //加入redis cache中
        stringRedisTemplate.opsForValue().set(key, JSONObject.from(weatherVO).toString(), 1, TimeUnit.HOURS);
        return weatherVO;
    }

    private WeatherVO fetchFromAPI(int id, JSONObject location) {
        WeatherVO weatherVO = new WeatherVO();
        weatherVO.setLocation(location);
        JSONObject now = this.decompressToJson(restTemplate.getForObject(url + "/v7/weather/now?location=" + id + "&key=" + apiKey, byte[].class));
        if (now != null)
            weatherVO.setNow(now.getJSONObject("now"));
        JSONObject hourly = this.decompressToJson(restTemplate.getForObject(url + "/v7/weather/24h?location=" + id + "&key=" + apiKey, byte[].class));
        if (hourly != null)
            weatherVO.setRecents(new JSONArray(hourly.getJSONArray("hourly").stream().limit(5).toList()));
        return weatherVO;
    }

    private JSONObject decompressToJson(byte[] data) {
        if (data == null || data.length == 0) return null;
        try (GZIPInputStream gzipInputStream = new GZIPInputStream(new ByteArrayInputStream(data));
             InputStreamReader reader = new InputStreamReader(gzipInputStream, StandardCharsets.UTF_8);
             BufferedReader in = new BufferedReader(reader)) {

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                sb.append(line);
            }

            return JSONObject.parseObject(sb.toString());

        } catch (IOException e) {
            log.error("GZIP 解压失败", e);
            return null;
        }
    }

}
