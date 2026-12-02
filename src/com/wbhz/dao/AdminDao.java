/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.dao;

import com.wbhz.entity.Admin;

import java.util.List;

public interface AdminDao
{
    // 通过用户名查询对应的记录
    public Admin getAdminByLoginName(Admin AdminValue) throws Exception;

    // 修改错误次数与状态
    public int ModifyAdminErrorAndState(Admin AdminValue) throws Exception;

    // 增加管理员信息
    public int Insert(Admin AdminValue) throws Exception;

    // 获得表中所有的数据
    public List<Admin> getList() throws Exception;

    // 删除管理员信息
    public int DeleteAdminById(Admin AdminValue) throws Exception;

    // 修改管理员信息（登录名，密码，姓名，爱好）
    public int ModifyAdminById(Admin AdminValue) throws Exception;

    // 通过查询对应的记录
    public Admin getAdminById(Admin AdminValue) throws Exception;
}
