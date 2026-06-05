package com.neuedu.dao;

import com.neuedu.po.Admin;

public interface AdminDao {
    Admin getAdminByNameAndPass(String adminName, String password);
}