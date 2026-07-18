package com.example.my_app.skill.plan;

import com.example.my_app.base.Identifiable;

public class PlanFormwork implements Identifiable {
    private int id;
    private String title;
    private String content;
    private int beginYear;
    private int beginMonth;
    private int beginDay;
    private int beginHour;
    private int beginMinute;
    private int finishYear;
    private int finishMonth;
    private int finishDay;
    private int finishHour;
    private int finishMinute;
    private long duration;
    private int status;

    public int getBeginDay() {
        return beginDay;
    }

    public void setBeginDay(int beginDay) {
        this.beginDay = beginDay;
    }

    public int getBeginHour() {
        return beginHour;
    }

    public void setBeginHour(int beginHour) {
        this.beginHour = beginHour;
    }

    public int getBeginMinute() {
        return beginMinute;
    }

    public void setBeginMinute(int beginMinute) {
        this.beginMinute = beginMinute;
    }

    public int getBeginMonth() {
        return beginMonth;
    }

    public void setBeginMonth(int beginMonth) {
        this.beginMonth = beginMonth;
    }

    public int getBeginYear() {
        return beginYear;
    }

    public void setBeginYear(int beginYear) {
        this.beginYear = beginYear;
    }

    public long getDuration() {
        return duration;
    }

    public void setDuration(long duration) {
        this.duration = duration;
    }

    public int getFinishDay() {
        return finishDay;
    }

    public void setFinishDay(int finishDay) {
        this.finishDay = finishDay;
    }

    public int getFinishHour() {
        return finishHour;
    }

    public void setFinishHour(int finishHour) {
        this.finishHour = finishHour;
    }

    public int getFinishMinute() {
        return finishMinute;
    }

    public void setFinishMinute(int finishMinute) {
        this.finishMinute = finishMinute;
    }

    public int getFinishMonth() {
        return finishMonth;
    }

    public void setFinishMonth(int finishMonth) {
        this.finishMonth = finishMonth;
    }

    public int getFinishYear() {
        return finishYear;
    }

    public void setFinishYear(int finishYear) {
        this.finishYear = finishYear;
    }

    public PlanFormwork(){

    }
    public PlanFormwork(String title,int beginYear,int beginMonth,int beginDay,int beginHour,int beginMinute,int duration){
        this.title = title;
        this.beginYear = beginYear;
        this.beginMonth = beginMonth;
        this.beginDay = beginDay;
        this.beginHour = beginHour;
        this.beginMinute = beginMinute;
        this.duration = duration;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getBeginTimeDisplay() {
        return beginYear + "年" + (beginMonth + 1) + "月" + beginDay + "日 " +
                String.format("%02d:%02d", beginHour, beginMinute);
    }
    public String formatDuration() {
        if (duration <= 0) {
            return "无效时间";
        }
        long days = duration / (24 * 60 * 60 * 1000);
        long hours = (duration % (24 * 60 * 60 * 1000)) / (60 * 60 * 1000);
        long minutes = (duration % (60 * 60 * 1000)) / (60 * 1000);
        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append("天");
        }
        if (hours > 0) {
            sb.append(hours).append("小时");
        }
        if (minutes > 0 || (days == 0 && hours == 0)) {
            sb.append(minutes).append("分钟");
        }
        return sb.toString();
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getStatusText() {
        return status == 0 ? "未完成" : "已完成";
    }
}
