package com.example.controller;

import com.example.Utils.Const;
import com.example.entity.RestBean;
import com.example.entity.vo.response.WeatherVO;
import com.example.service.WeatherService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/forum")
public class ForumController {

    @Resource
    private WeatherService weatherService;

    @PostMapping("/weather")
    public RestBean<WeatherVO> weather(double longitude, double latitude){
        WeatherVO weatherVO = weatherService.fetchWeather(longitude, latitude);
        return weatherVO==null? RestBean.failure(400,"天气请求参数或内部错误!") :  RestBean.success(weatherVO);
    }
}
