package com.neuedu.dao.impl;

import com.neuedu.dao.FoodDao;
import com.neuedu.po.Food;
import com.neuedu.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FoodDaoImplJDBC implements FoodDao {

    @Override
    public List<Food> listFoodsByBusinessId(int businessId) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        List<Food> list = new ArrayList<>();

        String sql = "SELECT foodId, foodName, foodExplain, foodPrice, businessId FROM food WHERE businessId=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setInt(1, businessId);

            rs = pst.executeQuery();

            while (rs.next()) {
                Food food = new Food();
                food.setFoodId(rs.getInt("foodId"));
                food.setFoodName(rs.getString("foodName"));
                food.setFoodExplain(rs.getString("foodExplain"));
                food.setFoodPrice(rs.getBigDecimal("foodPrice"));
                food.setBusinessId(rs.getInt("businessId"));

                list.add(food);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, rs);
            DBUtil.closeConnection();
        }

        return list;
    }

    @Override
    public int addFood(Food food) {
        Connection conn = null;
        PreparedStatement pst = null;
        int result = 0;

        String sql = "INSERT INTO food(foodName, foodExplain, foodPrice, businessId) VALUES(?,?,?,?)";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);

            pst.setString(1, food.getFoodName());
            pst.setString(2, food.getFoodExplain());
            pst.setBigDecimal(3, food.getFoodPrice());
            pst.setInt(4, food.getBusinessId());

            result = pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, null);
            DBUtil.closeConnection();
        }

        return result;
    }

    @Override
    public int updateFood(Food food) {
        Connection conn = null;
        PreparedStatement pst = null;
        int result = 0;

        String sql = "UPDATE food SET foodName=?, foodExplain=?, foodPrice=? WHERE foodId=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);

            pst.setString(1, food.getFoodName());
            pst.setString(2, food.getFoodExplain());
            pst.setBigDecimal(3, food.getFoodPrice());
            pst.setInt(4, food.getFoodId());

            result = pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, null);
            DBUtil.closeConnection();
        }

        return result;
    }

    @Override
    public int deleteFood(int foodId) {
        Connection conn = null;
        PreparedStatement pst = null;
        int result = 0;

        String sql = "DELETE FROM food WHERE foodId=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setInt(1, foodId);

            result = pst.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, null);
            DBUtil.closeConnection();
        }

        return result;
    }

    @Override
    public Food getFoodById(int foodId) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        Food food = null;

        String sql = "SELECT foodId, foodName, foodExplain, foodPrice, businessId FROM food WHERE foodId=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setInt(1, foodId);

            rs = pst.executeQuery();

            if (rs.next()) {
                food = new Food();
                food.setFoodId(rs.getInt("foodId"));
                food.setFoodName(rs.getString("foodName"));
                food.setFoodExplain(rs.getString("foodExplain"));
                food.setFoodPrice(rs.getBigDecimal("foodPrice"));
                food.setBusinessId(rs.getInt("businessId"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, rs);
            DBUtil.closeConnection();
        }

        return food;
    }
}