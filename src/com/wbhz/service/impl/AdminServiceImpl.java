/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.service.impl;

import com.wbhz.dao.AdminDao;
import com.wbhz.dao.impl.AdminDaoImpl2;
import com.wbhz.entity.Admin;
import com.wbhz.entity.MyMessage;
import com.wbhz.service.AdminService;
import com.wbhz.util.Md5;

import java.util.List;

public class AdminServiceImpl implements AdminService
{
    // StrutsPrepareAndExecuteFilter
    private AdminDao adminDao = new AdminDaoImpl2();

    public MyMessage Login(Admin AdminValue)
    {
        MyMessage MessageValue = new MyMessage();
        // 首先通过用户名查找对应管理员信息
        try
        {
            Admin Result = adminDao.getAdminByLoginName(AdminValue);

            if (Result == null)
            {
                // 没有找到，也是提示用户名或密码错误
                MessageValue.setMsg("用户名或密码错误");
                MessageValue.setSuccess(false);
            }
            else
            {
                // 如果找到，(对密码进行加密)比较密码是否正确
                MessageValue.setObj(Result);
                if (Result.getAdminState() == 1)
                {
                    // 该账户已经被锁定，不需要再比较密码了
                    MessageValue.setMsg("该账户已经被锁定,请联系管理员");
                    MessageValue.setSuccess(false);
                }
                else
                {
                    if (Result.getAdminPwd().equalsIgnoreCase(Md5.ToMd5(AdminValue.getAdminPwd())))
                    {
                        // 两次密码相同，登录成功
                        MessageValue.setMsg("登录成功");
                        MessageValue.setSuccess(true);
                        Result.setAdminError(0);
                        MessageValue.setObj(Result);
                    }
                    else
                    {
                        // 密码不同
                        if (Result.getAdminError() <= 3)
                        { // 小于4次
                            Result.setAdminError(Result.getAdminError() + 1);
                            MessageValue.setMsg("登录失败");
                            MessageValue.setSuccess(false);
                        }
                        else
                        {
                            Result.setAdminError(5);
                            Result.setAdminState(1);
                            MessageValue.setMsg("登录失败，由于连续5次密码输入错误，该账户被锁定");
                            MessageValue.setSuccess(true);
                        }
                    }
                    // 修改数据库的
                    adminDao.ModifyAdminErrorAndState(Result);
                }
            }
        }
        catch (Exception FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }

        return MessageValue;
    }

    // 注册
    public MyMessage Regist(Admin AdminValue)
    {
        MyMessage MessageValue = new MyMessage();
        AdminValue.setAdminPwd(Md5.ToMd5(AdminValue.getAdminPwd()));
        int Count = 0;
        try
        {
            Count = adminDao.Insert(AdminValue);
        }
        catch (Exception FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        if (Count == 1)
        {
            // 注册成功
            MessageValue.setSuccess(true);
            MessageValue.setMsg("注册成功");
            System.out.println("注册成功");
        }
        else
        {
            // 注册失败
            MessageValue.setSuccess(false);
            MessageValue.setMsg("注册失败");
            System.out.println("注册失败");
        }
        return MessageValue;
    }

    public List<Admin> getList()
    {
        // TODO Auto-generated method stub
        List<Admin> ListValue = null;
        try
        {
            ListValue = adminDao.getList();
        }
        catch (Exception FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        return ListValue;
    }

    public MyMessage Delete(Admin AdminValue)
    {
        MyMessage MessageValue = new MyMessage();
        int Count = 0;
        try
        {
            Count = adminDao.DeleteAdminById(AdminValue);
        }
        catch (Exception FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        if (Count == 1)
        {
            MessageValue.setSuccess(true);
            MessageValue.setMsg("删除成功");
        }
        else
        {
            MessageValue.setSuccess(false);
            MessageValue.setMsg("删除失败");
        }
        return MessageValue;
    }

    public MyMessage getAdminById(Admin AdminValue)
    {
        MyMessage MessageValue = new MyMessage();
        try
        {
            Admin Result = adminDao.getAdminById(AdminValue);
            if (Result != null)
            {
                MessageValue.setObj(Result);
            }
        }
        catch (Exception FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        return MessageValue;
    }

    @Override public List<Admin> getAll()
    {
        return null;
    }

    public MyMessage Modify(Admin AdminValue)
    {
        MyMessage MessageValue = new MyMessage();
        AdminValue.setAdminPwd(Md5.ToMd5(AdminValue.getAdminPwd())); // 加密
        try
        {
            int Count = adminDao.ModifyAdminById(AdminValue);
            if (Count == 1)
            {
                MessageValue.setSuccess(true);
                MessageValue.setMsg("修改成功");
            }
            else
            {
                MessageValue.setSuccess(false);
                MessageValue.setMsg("修改失败");
            }
        }
        catch (Exception FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        return MessageValue;
    }
}
