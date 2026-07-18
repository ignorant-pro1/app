package com.example.my_app.reflection;

import java.util.List;

import com.example.my_app.base.Identifiable;

public class ListFormwork implements Identifiable {
    private int id;
    private String title;
    private String rDate;
    private String content;

    public ListFormwork(String title,String r_date){
        this.title = title;
        this.rDate = rDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getrDate() {
        return rDate;
    }

    public void setrDate(String rDate) {
        this.rDate = rDate;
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
}
