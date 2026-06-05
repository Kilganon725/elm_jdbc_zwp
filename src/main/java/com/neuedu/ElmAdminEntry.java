package com.neuedu;

import com.neuedu.po.Admin;
import com.neuedu.view.AdminView;
import com.neuedu.view.BusinessView;

import java.util.Scanner;

public class ElmAdminEntry {

    public static void main(String[] args) {
        new ElmAdminEntry().work();
    }

    public void work() {
        System.out.println("--------------------------------------------------");
        System.out.println("\t\t\t饿了么后台管理系统");
        System.out.println("--------------------------------------------------");

        AdminView adminView = new AdminView();
        Admin admin = adminView.login();

        if (admin == null) {
            System.out.println("登录失败，程序结束。");
            return;
        }

        Scanner sc = new Scanner(System.in);
        BusinessView businessView = new BusinessView();

        int menu = 0;

        while (menu != 5) {
            System.out.println();
            System.out.println("===== 1.显示所有商家  2.查询商家  3.创建商家  4.删除商家  5.退出系统 =====");
            System.out.print("请输入你的选择：");

            menu = sc.nextInt();

            switch (menu) {
                case 1:
                    businessView.listBusinessAll();
                    break;
                case 2:
                    businessView.listBusiness();
                    break;
                case 3:
                    businessView.addBusiness();
                    break;
                case 4:
                    businessView.deleteBusiness();
                    break;
                case 5:
                    System.out.println("--------退出系统，欢迎下次使用--------");
                    break;
                default:
                    System.out.println("没有这个选项，请重新输入！");
                    break;
            }
        }
    }
}