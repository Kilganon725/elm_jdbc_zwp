package com.neuedu.dao;

import com.neuedu.po.Food;

import java.util.List;

public interface FoodDao {

    // 根据商家ID查询该商家的所有食品
    List<Food> listFoodsByBusinessId(int businessId);

    // 新增食品
    int addFood(Food food);

    // 修改食品
    int updateFood(Food food);

    // 删除食品
    int deleteFood(int foodId);

    // 根据食品ID查询食品
    Food getFoodById(int foodId);
}