/*
 * @author: YuZhangWang
 * @date: 2022-02-13 17:36:33
 * @link: https://yuzhang.wang/
 */

package com.wbhz.util;

import java.security.MessageDigest;

public class Md5
{

    public final static String ToMd5(String Text)
    {
        // 修改字符集，可以修改生成的md5的串
        char HexDigits[] = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
        try
        {
            byte[] StringTemp = Text.getBytes();
            MessageDigest MdTemp = MessageDigest.getInstance("MD5");
            MdTemp.update(StringTemp);
            byte[] Md = MdTemp.digest();
            int InnerIndex = Md.length;
            char String[] = new char[InnerIndex * 2];
            int DeepIndex = 0;
            for (int Index = 0; Index < InnerIndex; Index++)
            {
                byte Byte0 = Md[Index];
                String[DeepIndex++] = HexDigits[Byte0 >>> 4 & 0xf];
                String[DeepIndex++] = HexDigits[Byte0 & 0xf];
            }
            // 大写MD5
            String Result = new String(String).toUpperCase();
            System.out.println(Result);
            // 转换为大写字母
            return Result;
        }
        catch (Exception FifthValue)
        {
            return null;
        }
    }

    public static void main(String[] args)
    {
        ToMd5("888888");
    }
}
