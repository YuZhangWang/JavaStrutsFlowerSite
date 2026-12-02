/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.service;

import com.wbhz.entity.Admin;
import com.wbhz.entity.MyMessage;

import java.util.List;

// 处理t_admin表的业务逻辑
public interface AdminService
{
    // 登录功能
    public MyMessage Login(Admin AdminValue);

    // 注册功能
    public MyMessage Regist(Admin AdminValue);

    // 获得全部
    public List<Admin> getList();

    // 删除
    public MyMessage Delete(Admin AdminValue);

    // 修改
    public MyMessage Modify(Admin AdminValue);

    // 通过Id获得管理员信息
    public MyMessage getAdminById(Admin AdminValue);

    List<Admin> getAll();
}
