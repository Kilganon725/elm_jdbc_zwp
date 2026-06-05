package com.neuedu.dao.impl;

import com.neuedu.dao.AdminDao;
import com.neuedu.po.Admin;
import com.neuedu.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDaoImplJDBC implements AdminDao {

    @Override
    public Admin getAdminByNameAndPass(String adminName, String password) {
        Connection conn = null;
        PreparedStatement pst = null;
        ResultSet rs = null;
        Admin admin = null;

        String sql = "SELECT adminId, adminName, password FROM admin WHERE adminName=? AND password=?";

        try {
            conn = DBUtil.getConnection();
            pst = conn.prepareStatement(sql);
            pst.setString(1, adminName);
            pst.setString(2, password);

            rs = pst.executeQuery();

            if (rs.next()) {
                admin = new Admin();
                admin.setAdminId(rs.getInt("adminId"));
                admin.setAdminName(rs.getString("adminName"));
                admin.setPassword(rs.getString("password"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pst, rs);
            DBUtil.closeConnection();
        }

        return admin;
    }
}