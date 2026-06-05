package com.neuedu;

import com.neuedu.po.Business;
import com.neuedu.view.BusinessView;

public class ElmBusinessEntry {

    public static void main(String[] args) {
        new ElmBusinessEntry().work();
    }

    public void work() {
        BusinessView businessView = new BusinessView();

        Business business = businessView.businessLogin();

        if (business == null) {
            System.out.println("登录失败，程序结束。");
            return;
        }

        businessView.showBusinessMenu(business);
    }
}