package com.example.my_app.weather;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.my_app.R;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.Call;
import okhttp3.Callback;

public class WeatherFragment extends Fragment{

    private TextView tvWeather,tvTemperature,tvDate;
    private LinearLayout forecastLayout;
    private View loading;
    public View onCreateView(LayoutInflater inflater,ViewGroup container,Bundle saveInstanceState){
        View view = inflater.inflate(R.layout.activity_weather,container,false);
        tvTemperature = view.findViewById(R.id.temperature);
        tvWeather = view.findViewById(R.id.weather);
        tvDate = view.findViewById(R.id.date);
        forecastLayout = view.findViewById(R.id.forecast_layout);
        loading = view.findViewById(R.id.loading);
        loading.setVisibility(View.VISIBLE);
        fetchWeather();
        return view;
    }

    private void  fetchWeather(){
        OkHttpClient client = new OkHttpClient();
        String url = "\n" +
                "http://pddfps.tianqiapi.com/api?unescape=1&version=v9&appid=32936235&appsecret=uw3ttF1h&city=广州&unescape=1 ";
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        //异步执行，防止主线程堵塞
        //主线程就是UI线程就是直接看到的那个过程，防止它卡住死机
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {//@NonNull表示“这个值不可能为空”
                e.printStackTrace();//打印错误信息
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        tvWeather.setText("网络请求失败：" + e.getMessage());
//                        Log.e("WeatherFragment", "异常堆栈: ", e);
                    });
                }
            }
            //获得数据
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    Log.d("WeatherFragment", "返回的JSON: " + jsonData);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            Gson gson = new Gson();
                            WeatherResponse weatherResponse = gson.fromJson(jsonData,WeatherResponse.class);
                            if (weatherResponse == null || weatherResponse.getData() == null || weatherResponse.getData().isEmpty()) {
                                tvWeather.setText("数据解析失败");
                                return;
                            }
                            String city = weatherResponse.getCity();
                            TextView cityView = getView().findViewById(R.id.city);
                            cityView.setText(city);
                            List<WeatherForecast> forecastList = weatherResponse.getData();
                            WeatherForecast today = forecastList.get(0);
                            changeBackgroundByWeather(today.getWea());
                            showWeatherSuggestions(today.getWea());
                            tvTemperature.setText(today.getTem() + "℃");
                            tvWeather.setText(today.getWea());
                            tvDate.setText(today.getDate());
                            forecastLayout.removeAllViews();
                            for (int i = 1; i < forecastList.size(); i++) {
                                WeatherForecast day = forecastList.get(i);
                                View itemView = LayoutInflater.from(getContext()).inflate(R.layout.forecast_item, forecastLayout, false);
                                TextView dateText = itemView.findViewById(R.id.date_text);
                                TextView weatherText = itemView.findViewById(R.id.info_text);
                                TextView tempText = itemView.findViewById(R.id.temperature_text);
                                dateText.setText(day.getDate());
                                weatherText.setText(day.getWea());
                                tempText.setText(day.getTem() + "°C");
                                forecastLayout.addView(itemView);
                            }
                            loading.setVisibility(View.GONE);
                        });
                    }
                }
            }
        });
    }

    private void showWeatherSuggestions(String weatherDesc) {
        TextView tvComfortSun = getView().findViewById(R.id.comfort_sun);
        TextView tvWearSun = getView().findViewById(R.id.wear_sun);
        TextView tvStudySun = getView().findViewById(R.id.study_sun);
        TextView tvComfortCloud = getView().findViewById(R.id.comfort_cloud);
        TextView tvWearCloud = getView().findViewById(R.id.wear_cloud);
        TextView tvStudyCloud = getView().findViewById(R.id.study_cloud);
        TextView tvComfortRain = getView().findViewById(R.id.comfort_rain);
        TextView tvWearRain = getView().findViewById(R.id.wear_rain);
        TextView tvStudyRain = getView().findViewById(R.id.study_rain);

        tvComfortSun.setVisibility(View.GONE);
        tvWearSun.setVisibility(View.GONE);
        tvStudySun.setVisibility(View.GONE);
        tvComfortCloud.setVisibility(View.GONE);
        tvWearCloud.setVisibility(View.GONE);
        tvStudyCloud.setVisibility(View.GONE);
        tvComfortRain.setVisibility(View.GONE);
        tvWearRain.setVisibility(View.GONE);
        tvStudyRain.setVisibility(View.GONE);

        if (weatherDesc == null || weatherDesc.isEmpty()) {
            // 默认显示晴天建议
            tvComfortSun.setVisibility(View.VISIBLE);
            tvWearSun.setVisibility(View.VISIBLE);
            tvStudySun.setVisibility(View.VISIBLE);
            return;
        }

        if (weatherDesc.contains("雨")) {
            tvComfortRain.setVisibility(View.VISIBLE);
            tvWearRain.setVisibility(View.VISIBLE);
            tvStudyRain.setVisibility(View.VISIBLE);
        } else if (weatherDesc.contains("云") || weatherDesc.contains("阴")) {
            tvComfortCloud.setVisibility(View.VISIBLE);
            tvWearCloud.setVisibility(View.VISIBLE);
            tvStudyCloud.setVisibility(View.VISIBLE);
        } else {
            tvComfortSun.setVisibility(View.VISIBLE);
            tvWearSun.setVisibility(View.VISIBLE);
            tvStudySun.setVisibility(View.VISIBLE);
        }
    }
    private void changeBackgroundByWeather(String weatherDesc) {
        // 获取 Fragment 的根布局，用来添加照片
        View rootView = getView();
        if (rootView == null) return;
        if (weatherDesc == null || weatherDesc.isEmpty()) {
            rootView.setBackgroundResource(R.drawable.sunny);
            return;
        }
        if (weatherDesc.contains("雨")) {
            rootView.setBackgroundResource(R.drawable.rainy);
        } else if (weatherDesc.contains("云") || weatherDesc.contains("阴")) {
            rootView.setBackgroundResource(R.drawable.cloudy);
        } else {
            rootView.setBackgroundResource(R.drawable.sunny);
        }
    }
}
