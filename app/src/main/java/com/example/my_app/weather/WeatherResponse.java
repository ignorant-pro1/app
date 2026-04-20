package com.example.my_app.weather;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class WeatherResponse {
    @SerializedName("city")
    private String city;
    private List<WeatherForecast> data;

    public List<WeatherForecast> getData() {
        return data;
    }

    public void setData(List<WeatherForecast> data) {
        this.data = data;
    }

    private String wea;
    private String tem;
    private String date;

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTem() {
        return tem;
    }

    public void setTem(String tem) {
        this.tem = tem;
    }

    public String getWea() {
        return wea;
    }

    public void setWea(String wea) {
        this.wea = wea;
    }
}
