package com.example.appsuckhoe.model;

import java.util.ArrayList;
import java.util.List;

public class DietPlan {

    private String name;  // VD: Keto, Thuần chay
    private List<String> preferredFoods;  // Danh sách món ăn ưu tiên

    public DietPlan() {}

    public DietPlan( String name, List<String> preferredFoods) {

        this.name = name;
        this.preferredFoods = preferredFoods;
    }

    public DietPlan(String name) {
        this.name = name;
        this.preferredFoods = new ArrayList<>();  // Danh sách món ăn ưu tiên mặc định là rỗng
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getPreferredFoods() { return preferredFoods; }
    public void setPreferredFoods(List<String> preferredFoods) { this.preferredFoods = preferredFoods; }
}
