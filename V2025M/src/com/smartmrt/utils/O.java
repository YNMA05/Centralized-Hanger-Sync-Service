package com.smartmrt.utils;
//for decryption of strings
public class O
{

    public static String DS(String arg0)
    {
        int k = 0;
        int l = arg0.length() - 4;
        StringBuffer stringbuffer = new StringBuffer(arg0.length() - 4);
        k = arg0.charAt(0) << 24 | (arg0.charAt(1) & 0xff) << 16 | (arg0.charAt(2) & 0xff) << 8 | arg0.charAt(3) & 0xff;
        for(int i = 4; i < arg0.length(); i++)
        {
            char c1 = '\0';
            char c = '\u8000';
            for(int j = 0; j < 16; j++)
            {
                if((k & 1) == 1)
                {
                    k = (k ^ 0x80000057) >> 1 | 0x80000000;
                    c1 |= c;
                } else
                {
                    k >>= 1;
                }
                c >>= '\001';
            }

            stringbuffer.append((char)(arg0.charAt(i) ^ c1));
        }

        String s = new String(stringbuffer);
        return s;
    }
}
