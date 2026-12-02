/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.dao.impl;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public class BaseDao
{

    private static String DRIVER;
    private static String URL;
    private static String USER_NAME;
    private static String PASSWORD;

    static
    {
        // 读取配置文件给4个属性复制
        InputStream Is = BaseDao.class.getClassLoader().getResourceAsStream("db.properties"); // 获得配置文件流
        Properties Pointer = new Properties();
        try
        {
            Pointer.load(Is); // 加载配置文件进行解析
            DRIVER = Pointer.getProperty("db.mysql.driver");
            USER_NAME = Pointer.getProperty("db.mysql.username");
            PASSWORD = Pointer.getProperty("db.mysql.password");
            URL = Pointer.getProperty("db.mysql.url");
        }
        catch (IOException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
    }

    // 获得连接
    public static Connection getConnection()
    {
        // （1）加载驱动
        try
        {
            Class.forName(DRIVER);
        }
        catch (ClassNotFoundException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        // （2）获得连接
        Connection Conn = null;
        try
        {
            Conn = DriverManager.getConnection(URL, USER_NAME, PASSWORD);
        }
        catch (SQLException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        return Conn;
    }

    // 关闭连接
    public static void CloseAll(Connection Conn, PreparedStatement Pstmt, ResultSet Rs)
    {
        if (Rs != null)
        {
            try
            {
                Rs.close();
            }
            catch (SQLException FifthValue)
            {
                // TODO Auto-generated catch block
                FifthValue.printStackTrace();
            }
        }
        if (Pstmt != null)
        {
            try
            {
                Pstmt.close();
            }
            catch (SQLException FifthValue)
            {
                // TODO Auto-generated catch block
                FifthValue.printStackTrace();
            }
        }
        if (Conn != null)
        {
            try
            {
                Conn.close();
            }
            catch (SQLException FifthValue)
            {
                // TODO Auto-generated catch block
                FifthValue.printStackTrace();
            }
        }
    }

    // 因为增删改的语句一致，抽象出相同的方法
    // 传入sql语句与参数（动态参数，如何确定数据类型?）
    // 因为数据类型不确定（int，小数，日期，字符串，使用的类型是Object）
    public static int execute(String Sql, Object... objects)
    {
        int Count = 0; // 执行sql语句后影响的行数
        // 获得Connection
        Connection Conn = getConnection();
        PreparedStatement Pstmt = null;
        // 获得数据库操作对象
        try
        {
            Pstmt = Conn.prepareStatement(Sql);
            // 判断是否有参数
            if (objects == null || objects.length == 0)
            {
                // 没有参数，不需要做参数的添加
            }
            else
            {
                for (int Index = 0; Index < objects.length; Index++)
                {
                    Pstmt.setObject((Index + 1), objects[Index]);
                }
            }
            // 执行sql语句（增删改）
            Count = Pstmt.executeUpdate();
        }
        catch (SQLException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        finally
        {
            CloseAll(Conn, Pstmt, null); // 关闭连接
        }
        return Count;
    }
    // 返回一个集合

    /**
     * @param sql     要执行的sql语句
     * @param clazz   要反射的类对象
     * @param objects where条件对应的参数值的集合
     * @return 返回对应类型的查询后的集合List
     */
    public static <T> List<T> getList(String Sql, Class<T> Clazz, Object... objects)
    {
        List<T> ListValue = new ArrayList<T>();
        // 获得Connection
        Connection Conn = getConnection();
        PreparedStatement Pstmt = null;
        ResultSet Rs = null; // 结果集
        try
        {
            Pstmt = Conn.prepareStatement(Sql);
            // 判断是否有参数
            if (objects == null || objects.length == 0)
            {
                // 没有参数，不需要做参数的添加
            }
            else
            {
                for (int Index = 0; Index < objects.length; Index++)
                {
                    Pstmt.setObject((Index + 1), objects[Index]);
                }
            }
            // 执行sql语句（查询）
            Rs = Pstmt.executeQuery();
            // 数据封装
            ResultSetMetaData Rsmd = Rs.getMetaData(); // 获得列的相关属性
            int Count = Rsmd.getColumnCount();         // 获得有多少列
            String[] FieldNames = new String[Count];
            // 获得列名转化
            for (int Index = 0; Index < Count; Index++)
            {
                String ColumnName = Rsmd.getColumnName(Index + 1);
                String[] ColumnNameTemp = ColumnName.split("_");
                // 字符串拼接
                StringBuffer Sb = new StringBuffer(ColumnNameTemp[0]);
                for (int InnerIndex = 1; InnerIndex < ColumnNameTemp.length; InnerIndex++)
                {
                    Sb.append(ColumnNameTemp[InnerIndex].substring(0, 1).toUpperCase()); // 第一个字母变大写
                    Sb.append(ColumnNameTemp[InnerIndex].substring(1));                  // 其他字母固定不变
                }
                FieldNames[Index] = Sb.toString();
            }
            //(5)读取结果集，由于结果集的函数不知道，只能使用while循环读取,
            // 结果集的读取，默认是只进只读的，不能回头读取
            // rs.next() 可以读取到下一行
            while (Rs.next())
            {
                T Object = Clazz.newInstance(); // 表面是 T，实际上是传入的类型
                // 获得属性，获得set方法进行赋值
                for (int Index = 0; Index < FieldNames.length; Index++)
                {
                    // 对每一个属性，通过属性名，获得属性的类型，并且获得对应set方法
                    String MethodName = "set" + FieldNames[Index].substring(0, 1).toUpperCase() +
                                        FieldNames[Index].substring(1); // set方法名
                    // System.out.println(methodName);
                    // 获得属性的类型
                    // clazz.getDeclaredField(fieldNames[i]);//通过名字获得属性
                    Class FieldType = Clazz.getDeclaredField(FieldNames[Index]).getType(); // 获得属性的类型
                    // 有了方法名，有了数据类型，就可以获得对应的方法
                    Method MethodValue = Clazz.getDeclaredMethod(MethodName, FieldType); // 成功获得了方法
                    // 调用方法给属性赋值，通过类型判断，调用ResultSet的哪一个方法
                    String FieldTypeName = FieldType.getName(); //
                    if (FieldTypeName.toLowerCase().contains("int") || FieldTypeName.toLowerCase().contains("integer"))
                    {
                        MethodValue.invoke(Object, Rs.getInt(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("string"))
                    {
                        MethodValue.invoke(Object, Rs.getString(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("double"))
                    {
                        MethodValue.invoke(Object, Rs.getDouble(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("float"))
                    {
                        MethodValue.invoke(Object, Rs.getFloat(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("short"))
                    {
                        MethodValue.invoke(Object, Rs.getShort(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("byte"))
                    {
                        MethodValue.invoke(Object, Rs.getByte(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("boolean") ||
                             FieldTypeName.toLowerCase().contains("bool"))
                    {
                        MethodValue.invoke(Object, Rs.getBoolean(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("char") ||
                             FieldTypeName.toLowerCase().contains("character"))
                    {
                        // 字符
                        MethodValue.invoke(Object, Rs.getCharacterStream(Index + 1));
                    }
                    else if (FieldTypeName.toLowerCase().contains("date"))
                    {
                        // 日期  rs.getDate(i+1) 返回的java.sql.Date,不是常用的java.util.Date,需要转换
                        MethodValue.invoke(Object, new Date(Rs.getTimestamp(Index + 1).getTime()));
                    }
                }
                ListValue.add(Object);
            }
        }
        catch (SQLException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (InstantiationException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (IllegalAccessException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (NoSuchFieldException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (SecurityException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (NoSuchMethodException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (IllegalArgumentException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        catch (InvocationTargetException FifthValue)
        {
            // TODO Auto-generated catch block
            FifthValue.printStackTrace();
        }
        finally
        {
            CloseAll(Conn, Pstmt, Rs); // 关闭连接
        }
        return ListValue;
    }
}
