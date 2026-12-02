/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.dao.impl;

import java.util.List;

import com.wbhz.dao.AdminDao;
import com.wbhz.entity.Admin;

public class AdminDaoImpl2 implements AdminDao
{
    // 查询的sql语句
    public Admin getAdminByLoginName(Admin AdminValue) throws Exception
    {
        String Sql = "select * from t_admin where admin_login_name=?";
        Object[] Params = {AdminValue.getAdminLoginName()};
        List<Admin> ListValue = BaseDao.getList(Sql, Admin.class, Params);
        if (ListValue == null || ListValue.size() == 0)
        {
            return null;
        }
        else
        {
            return ListValue.get(0);
        }
    }

    public int ModifyAdminErrorAndState(Admin AdminValue) throws Exception
    {
        String Sql = "update t_admin set admin_error=?, admin_state=? where admin_id=?";
        Object[] Params = {AdminValue.getAdminError(), AdminValue.getAdminState(), AdminValue.getAdminId()};
        int Count = BaseDao.execute(Sql, Params);
        return Count;
    }

    // 添加的功能
    public int Insert(Admin AdminValue) throws Exception
    {
        String Sql = "insert into t_admin values(null,?,?,?,?,now(),0,0)";
        Object[] Params = {AdminValue.getAdminLoginName(), AdminValue.getAdminPwd(), AdminValue.getAdminName(),
                           AdminValue.getAdminHobby()};
        int Count = BaseDao.execute(Sql, Params);
        return Count;
    }

    public List<Admin> getList() throws Exception
    {
        String Sql = "select * from t_admin";
        List<Admin> ListValue = BaseDao.getList(Sql, Admin.class, null);
        return ListValue;
    }

    // 删除
    public int DeleteAdminById(Admin AdminValue) throws Exception
    {
        String Sql = "delete from t_admin where admin_id=?";
        Object[] Params = {AdminValue.getAdminId()};
        int Count = BaseDao.execute(Sql, Params);
        return Count;
    }

    // 修改
    public int ModifyAdminById(Admin AdminValue) throws Exception
    {
        String Sql = "update t_admin set admin_login_name=?,admin_pwd=?,admin_name=?,admin_hobby=? where admin_id=?";
        Object[] Params = {AdminValue.getAdminLoginName(), AdminValue.getAdminPwd(), AdminValue.getAdminName(),
                           AdminValue.getAdminHobby(), AdminValue.getAdminId()};
        int Count = BaseDao.execute(Sql, Params);
        return Count;
    }

    // 通过Id获得管理员信息
    public Admin getAdminById(Admin AdminValue) throws Exception
    {
        String Sql = "select * from t_admin where admin_id=?";
        Object[] Params = {AdminValue.getAdminId()};
        List<Admin> ListValue = BaseDao.getList(Sql, Admin.class, Params);
        if (ListValue == null || ListValue.size() == 0)
        {
            return null;
        }
        else
        {
            return ListValue.get(0);
        }
    }
}
