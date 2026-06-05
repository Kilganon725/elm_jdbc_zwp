package com.neuedu;

import com.neuedu.dao.FoodDao;
import com.neuedu.dao.impl.FoodDaoImplJDBC;
import com.neuedu.po.Food;

import java.util.List;

public class TestFoodDao {

    public static void main(String[] args) {
        FoodDao foodDao = new FoodDaoImplJDBC();

        List<Food> list = foodDao.listFoodsByBusinessId(1);

        for (Food food : list) {
            System.out.println(food);
        }
    }
}