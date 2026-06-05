package com.neuedu;

import com.neuedu.dao.BusinessDao;
import com.neuedu.dao.impl.BusinessDaoImplJDBC;
import com.neuedu.po.Business;

import java.util.List;

public class TestBusinessDao {

    public static void main(String[] args) {
        BusinessDao businessDao = new BusinessDaoImplJDBC();

        List<Business> list = businessDao.listBusinesses(null, null);

        for (Business b : list) {
            System.out.println(b);
        }
    }
}