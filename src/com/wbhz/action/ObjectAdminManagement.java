/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.action;

import java.util.logging.Logger;

import com.wbhz.entity.Admin;
import com.wbhz.entity.MyMessage;
import com.wbhz.service.AdminService;
import com.wbhz.service.impl.AdminServiceImpl;

public class ObjectAdminManagement
{
    private static Logger logger = Logger.getLogger("com.wbhz.action.ObjectAdminManagement.class");
    private Admin admin;
    private String[] hobby;
    private AdminService adminService = new AdminServiceImpl();

    public String[] getHobby()
    {
        return hobby;
    }

    public void setHobby(String[] hobby)
    {
        this.hobby = hobby;
    }

    public Admin getAdmin()
    {
        return admin;
    }

    public void setAdmin(Admin admin)
    {
        this.admin = admin;
    }

    public String Regist()
    {
        // 登录名，密码，姓名已经自动填充到admin对象中

        // 用户名不能重复
        Object Result = adminService.Login(admin).getObj();
        if (Result == null)
        {
            // 代表没有找到，可以注册的//手动的处理爱好
            String String = "";
            if (hobby != null && hobby.length > 0)
            {
                for (int Index = 0; Index < hobby.length; Index++)
                {
                    if (Index == hobby.length - 1)
                    {
                        String += hobby[Index];
                    }
                    else
                    {
                        String += hobby[Index] + ",";
                    }
                }
            }
            admin.setAdminHobby(String);
            MyMessage MessageValue = adminService.Regist(admin);
            if (MessageValue.isSuccess())
            {
                return "success";
            }
            else
            {
                return "input";
            }
        }
        else
        {
            // 用户名已经存在不能注册
            return "error";
        }
    }
}
