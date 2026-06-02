package com.example.service;

import com.example.Utils.Const;
import com.example.entity.vo.response.WeatherVO;
import org.springframework.web.bind.annotation.RequestAttribute;

public interface WeatherService {
    WeatherVO fetchWeather(double longitude, double latitude);


}
