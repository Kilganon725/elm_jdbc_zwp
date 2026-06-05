package com.neuedu.view;

import com.neuedu.dao.AdminDao;
import com.neuedu.dao.impl.AdminDaoImplJDBC;
import com.neuedu.po.Admin;

import java.util.Scanner;

public class AdminView {

    private AdminDao adminDao = new AdminDaoImplJDBC();
    private Scanner sc = new Scanner(System.in);

    public Admin login() {
        System.out.println("-------------饿了么管理员登录-------------");

        System.out.print("请输入管理员用户名：");
        String adminName = sc.next();

        System.out.print("请输入管理员密码：");
        String password = sc.next();

        Admin admin = adminDao.getAdminByNameAndPass(adminName, password);

        if (admin != null) {
            System.out.println("登录成功，欢迎你：" + admin.getAdminName());
        } else {
            System.out.println("登录失败，用户名或密码错误！");
        }

        return admin;
    }
}