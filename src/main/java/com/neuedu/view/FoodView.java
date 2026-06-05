package com.neuedu.view;

import com.neuedu.dao.FoodDao;
import com.neuedu.dao.impl.FoodDaoImplJDBC;
import com.neuedu.po.Business;
import com.neuedu.po.Food;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class FoodView {

    private FoodDao foodDao = new FoodDaoImplJDBC();
    private Scanner sc = new Scanner(System.in);

    public void showFoodMenu(Business business) {
        int menu = 0;

        while (menu != 5) {
            System.out.println();
            System.out.println("===== 食品管理 =====");
            System.out.println("1. 查看食品列表");
            System.out.println("2. 新增食品");
            System.out.println("3. 修改食品");
            System.out.println("4. 删除食品");
            System.out.println("5. 返回上一级");
            System.out.print("请输入你的选择：");

            menu = sc.nextInt();

            switch (menu) {
                case 1:
                    listFoods(business.getBusinessId());
                    break;
                case 2:
                    addFood(business.getBusinessId());
                    break;
                case 3:
                    updateFood(business.getBusinessId());
                    break;
                case 4:
                    deleteFood(business.getBusinessId());
                    break;
                case 5:
                    System.out.println("返回商家管理菜单。");
                    break;
                default:
                    System.out.println("没有这个选项，请重新输入！");
                    break;
            }
        }
    }

    private void listFoods(int businessId) {
        List<Food> list = foodDao.listFoodsByBusinessId(businessId);

        System.out.println("--------------------食品列表--------------------");
        System.out.println("ID\t食品名称\t\t食品介绍\t\t价格");

        if (list == null || list.isEmpty()) {
            System.out.println("暂无食品数据");
            return;
        }

        for (Food f : list) {
            System.out.println(
                    f.getFoodId() + "\t" +
                            f.getFoodName() + "\t" +
                            f.getFoodExplain() + "\t" +
                            f.getFoodPrice()
            );
        }

        System.out.println("------------------------------------------------");
    }

    private void addFood(int businessId) {
        System.out.print("请输入食品名称：");
        String foodName = sc.next();

        System.out.print("请输入食品介绍：");
        String foodExplain = sc.next();

        System.out.print("请输入食品价格：");
        BigDecimal foodPrice = sc.nextBigDecimal();

        Food food = new Food();
        food.setFoodName(foodName);
        food.setFoodExplain(foodExplain);
        food.setFoodPrice(foodPrice);
        food.setBusinessId(businessId);

        int result = foodDao.addFood(food);

        if (result > 0) {
            System.out.println("新增食品成功！");
        } else {
            System.out.println("新增食品失败！");
        }
    }

    private void updateFood(int businessId) {
        listFoods(businessId);

        System.out.print("请输入要修改的食品ID：");
        int foodId = sc.nextInt();

        Food oldFood = foodDao.getFoodById(foodId);

        if (oldFood == null) {
            System.out.println("食品不存在！");
            return;
        }

        if (oldFood.getBusinessId() != businessId) {
            System.out.println("不能修改其他商家的食品！");
            return;
        }

        System.out.print("请输入新的食品名称：");
        String foodName = sc.next();

        System.out.print("请输入新的食品介绍：");
        String foodExplain = sc.next();

        System.out.print("请输入新的食品价格：");
        BigDecimal foodPrice = sc.nextBigDecimal();

        oldFood.setFoodName(foodName);
        oldFood.setFoodExplain(foodExplain);
        oldFood.setFoodPrice(foodPrice);

        int result = foodDao.updateFood(oldFood);

        if (result > 0) {
            System.out.println("修改食品成功！");
        } else {
            System.out.println("修改食品失败！");
        }
    }

    private void deleteFood(int businessId) {
        listFoods(businessId);

        System.out.print("请输入要删除的食品ID：");
        int foodId = sc.nextInt();

        Food oldFood = foodDao.getFoodById(foodId);

        if (oldFood == null) {
            System.out.println("食品不存在！");
            return;
        }

        if (oldFood.getBusinessId() != businessId) {
            System.out.println("不能删除其他商家的食品！");
            return;
        }

        int result = foodDao.deleteFood(foodId);

        if (result > 0) {
            System.out.println("删除食品成功！");
        } else {
            System.out.println("删除食品失败！");
        }
    }
}