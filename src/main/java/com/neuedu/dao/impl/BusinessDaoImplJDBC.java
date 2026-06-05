package com.neuedu.dao.impl;

import com.neuedu.dao.BusinessDao;
import com.neuedu.po.Business;
import com.neuedu.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BusinessDaoImplJDBC implements BusinessDao {

    @Override
    public List<Business> listBusinesses(String businessName, String businessAddress) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        List<Business> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT businessId, password, businessName, businessAddress, businessExplain, starPrice, deliveryPrice " +
                        "FROM business WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (businessName != null && !"".equals(businessName.trim())) {
            sql.append(" AND businessName LIKE ?");
            params.add("%" + businessName + "%");
        }

        if (businessAddress != null && !"".equals(businessAddress.trim())) {
            sql.append(" AND businessAddress LIKE ?");
            params.add("%" + businessAddress + "%");
        }

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql.toString());

            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }

            rs = pst.executeQuery();

            while (rs.next()) {
                Business business = new Business();
                business.setBusinessId(rs.getInt("businessId"));
                business.setPassword(rs.getString("password"));
                business.setBusinessName(rs.getString("businessName"));
                business.setBusinessAddress(rs.getString("businessAddress"));
                business.setBusinessExplain(rs.getString("businessExplain"));
                business.setStarPrice(rs.getDouble("starPrice"));
                business.setDeliveryPrice(rs.getDouble("deliveryPrice"));
                list.add(business);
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
    public int addBusiness(String businessName) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        int businessId = 0;

        String sql = "INSERT INTO business(password, businessName) VALUES(?, ?)";

        try {
            conn = DBUtil.getConnection();

            // RETURN_GENERATED_KEYS 用来拿到新增商家的自增ID
            pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pst.setString(1, "123");
            pst.setString(2, businessName);

            int result = pst.executeUpdate();

            if (result > 0) {
                rs = pst.getGeneratedKeys();
                if (rs.next()) {
                    businessId = rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, rs);
            DBUtil.closeConnection();
        }

        return businessId;
    }

    @Override
    public int updateBusiness(Business business) {
        Connection conn = null;
        PreparedStatement pst = null;
        int result = 0;

        String sql = "UPDATE business SET password=?, businessName=?, businessAddress=?, businessExplain=?, starPrice=?, deliveryPrice=? " +
                "WHERE businessId=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);

            pst.setString(1, business.getPassword());
            pst.setString(2, business.getBusinessName());
            pst.setString(3, business.getBusinessAddress());
            pst.setString(4, business.getBusinessExplain());
            pst.setDouble(5, business.getStarPrice());
            pst.setDouble(6, business.getDeliveryPrice());
            pst.setInt(7, business.getBusinessId());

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
    public int deleteBusiness(int businessId) {
        Connection conn = null;
        PreparedStatement pstFood = null;
        PreparedStatement pstBusiness = null;
        int result = 0;

        try {
            // 开启事务
            DBUtil.beginTransaction();

            // 获取同一个连接
            conn = DBUtil.getConnection();

            // 第一步：先删除该商家下面的所有食品
            String sqlFood = "DELETE FROM food WHERE businessId=?";
            pstFood = conn.prepareStatement(sqlFood);
            pstFood.setInt(1, businessId);
            pstFood.executeUpdate();

            // 第二步：再删除商家
            String sqlBusiness = "DELETE FROM business WHERE businessId=?";
            pstBusiness = conn.prepareStatement(sqlBusiness);
            pstBusiness.setInt(1, businessId);
            result = pstBusiness.executeUpdate();

            // 两步都成功，提交事务
            DBUtil.commitTransaction();

        } catch (Exception e) {
            // 任何一步失败，都回滚
            DBUtil.rollbackTransaction();
            e.printStackTrace();
        } finally {
            DBUtil.close(null, pstFood, null);
            DBUtil.close(null, pstBusiness, null);
            DBUtil.closeConnection();
        }

        return result;
    }

    @Override
    public Business getBusinessById(int businessId) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        Business business = null;

        String sql = "SELECT businessId, password, businessName, businessAddress, businessExplain, starPrice, deliveryPrice " +
                "FROM business WHERE businessId=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setInt(1, businessId);

            rs = pst.executeQuery();

            if (rs.next()) {
                business = new Business();
                business.setBusinessId(rs.getInt("businessId"));
                business.setPassword(rs.getString("password"));
                business.setBusinessName(rs.getString("businessName"));
                business.setBusinessAddress(rs.getString("businessAddress"));
                business.setBusinessExplain(rs.getString("businessExplain"));
                business.setStarPrice(rs.getDouble("starPrice"));
                business.setDeliveryPrice(rs.getDouble("deliveryPrice"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, rs);
            DBUtil.closeConnection();
        }

        return business;
    }
}