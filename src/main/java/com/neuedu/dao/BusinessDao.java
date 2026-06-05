package com.neuedu.dao;

import com.neuedu.po.Business;
import java.util.List;

public interface BusinessDao {

    // 查询商家列表，可以按名称、地址模糊查询
    List<Business> listBusinesses(String businessName, String businessAddress);

    // 新增商家，默认密码 123
    int addBusiness(String businessName);

    // 修改商家信息
    int updateBusiness(Business business);

    // 删除商家
    int deleteBusiness(int businessId);

    // 根据商家ID查询商家
    Business getBusinessById(int businessId);
}