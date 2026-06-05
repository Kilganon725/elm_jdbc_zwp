package com.neuedu.view;

import com.neuedu.dao.BusinessDao;
import com.neuedu.dao.impl.BusinessDaoImplJDBC;
import com.neuedu.po.Business;

import java.util.List;
import java.util.Scanner;

public class BusinessView {

    private BusinessDao businessDao = new BusinessDaoImplJDBC();
    private Scanner sc = new Scanner(System.in);

    // ================= 管理员端功能 =================

    // 显示所有商家
    public void listBusinessAll() {
        List<Business> list = businessDao.listBusinesses(null, null);
        printBusinessList(list);
    }

    // 搜索商家
    public void listBusiness() {
        System.out.print("请输入商家名称关键词，不想按名称查就输入 no：");
        String businessName = sc.next();

        System.out.print("请输入商家地址关键词，不想按地址查就输入 no：");
        String businessAddress = sc.next();

        if ("no".equalsIgnoreCase(businessName)) {
            businessName = null;
        }

        if ("no".equalsIgnoreCase(businessAddress)) {
            businessAddress = null;
        }

        List<Business> list = businessDao.listBusinesses(businessName, businessAddress);
        printBusinessList(list);
    }

    // 新建商家
    public void addBusiness() {
        System.out.print("请输入商家名称：");
        String businessName = sc.next();

        int businessId = businessDao.addBusiness(businessName);

        if (businessId > 0) {
            System.out.println("创建商家成功，商家ID为：" + businessId + "，初始密码为：123");
        } else {
            System.out.println("创建商家失败！");
        }
    }

    // 删除商家
    public void deleteBusiness() {
        listBusinessAll();

        System.out.print("请输入要删除的商家ID：");
        int businessId = sc.nextInt();

        int result = businessDao.deleteBusiness(businessId);

        if (result > 0) {
            System.out.println("删除商家成功！");
        } else {
            System.out.println("删除商家失败，可能商家ID不存在，或该商家下面还有食品数据。");
        }
    }

    // ================= 商家端功能 =================

    // 商家登录
    public Business businessLogin() {
        System.out.println("-------------饿了么商家登录-------------");

        System.out.print("请输入商家ID：");
        int businessId = sc.nextInt();

        System.out.print("请输入商家密码：");
        String password = sc.next();

        Business business = businessDao.getBusinessById(businessId);

        if (business != null && business.getPassword().equals(password)) {
            System.out.println("登录成功，欢迎你：" + business.getBusinessName());
            return business;
        }

        System.out.println("登录失败，商家ID或密码错误！");
        return null;
    }

    // 商家主菜单
    public void showBusinessMenu(Business business) {
        int menu = 0;

        while (menu != 5) {
            System.out.println();
            System.out.println("===== 1.查看商家信息  2.修改商家信息  3.更新密码  4.食品管理  5.退出系统 =====");
            System.out.print("请输入你的选择：");

            menu = sc.nextInt();

            switch (menu) {
                case 1:
                    showBusinessInfo(business);
                    break;
                case 2:
                    updateBusinessInfo(business);
                    break;
                case 3:
                    updatePassword(business);
                    break;
                case 4:
                    new FoodView().showFoodMenu(business);
                    break;
                case 5:
                    System.out.println("--------退出商家系统，欢迎下次使用--------");
                    break;
                default:
                    System.out.println("没有这个选项，请重新输入！");
                    break;
            }
        }
    }

    // 查看当前商家信息
    private void showBusinessInfo(Business business) {
        Business newBusiness = businessDao.getBusinessById(business.getBusinessId());

        if (newBusiness == null) {
            System.out.println("商家不存在！");
            return;
        }

        System.out.println("--------------------当前商家信息--------------------");
        System.out.println("商家ID：" + newBusiness.getBusinessId());
        System.out.println("商家名称：" + newBusiness.getBusinessName());
        System.out.println("商家地址：" + newBusiness.getBusinessAddress());
        System.out.println("商家介绍：" + newBusiness.getBusinessExplain());
        System.out.println("起送费：" + newBusiness.getStarPrice());
        System.out.println("配送费：" + newBusiness.getDeliveryPrice());
        System.out.println("---------------------------------------------------");
    }

    // 修改当前商家信息
    private void updateBusinessInfo(Business business) {
        Business oldBusiness = businessDao.getBusinessById(business.getBusinessId());

        if (oldBusiness == null) {
            System.out.println("商家不存在！");
            return;
        }

        System.out.print("请输入新的商家名称：");
        String businessName = sc.next();

        System.out.print("请输入新的商家地址：");
        String businessAddress = sc.next();

        System.out.print("请输入新的商家介绍：");
        String businessExplain = sc.next();

        System.out.print("请输入新的起送费：");
        double starPrice = sc.nextDouble();

        System.out.print("请输入新的配送费：");
        double deliveryPrice = sc.nextDouble();

        oldBusiness.setBusinessName(businessName);
        oldBusiness.setBusinessAddress(businessAddress);
        oldBusiness.setBusinessExplain(businessExplain);
        oldBusiness.setStarPrice(starPrice);
        oldBusiness.setDeliveryPrice(deliveryPrice);

        int result = businessDao.updateBusiness(oldBusiness);

        if (result > 0) {
            System.out.println("商家信息修改成功！");
            business.setBusinessName(businessName);
            business.setBusinessAddress(businessAddress);
            business.setBusinessExplain(businessExplain);
            business.setStarPrice(starPrice);
            business.setDeliveryPrice(deliveryPrice);
        } else {
            System.out.println("商家信息修改失败！");
        }
    }

    // 修改密码
    private void updatePassword(Business business) {
        Business oldBusiness = businessDao.getBusinessById(business.getBusinessId());

        if (oldBusiness == null) {
            System.out.println("商家不存在！");
            return;
        }

        System.out.print("请输入旧密码：");
        String oldPassword = sc.next();

        if (!oldBusiness.getPassword().equals(oldPassword)) {
            System.out.println("旧密码错误！");
            return;
        }

        System.out.print("请输入新密码：");
        String newPassword = sc.next();

        oldBusiness.setPassword(newPassword);

        int result = businessDao.updateBusiness(oldBusiness);

        if (result > 0) {
            System.out.println("密码修改成功！");
            business.setPassword(newPassword);
        } else {
            System.out.println("密码修改失败！");
        }
    }

    // 打印商家列表
    private void printBusinessList(List<Business> list) {
        System.out.println("--------------------商家列表--------------------");
        System.out.println("ID\t密码\t名称\t\t地址\t\t介绍\t\t起送费\t配送费");

        if (list == null || list.isEmpty()) {
            System.out.println("暂无商家数据");
            return;
        }

        for (Business b : list) {
            System.out.println(
                    b.getBusinessId() + "\t" +
                            b.getPassword() + "\t" +
                            b.getBusinessName() + "\t" +
                            b.getBusinessAddress() + "\t" +
                            b.getBusinessExplain() + "\t" +
                            b.getStarPrice() + "\t" +
                            b.getDeliveryPrice()
            );
        }

        System.out.println("------------------------------------------------");
    }
}