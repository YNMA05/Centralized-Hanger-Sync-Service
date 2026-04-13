// $Id: MD5Password.java,v 1.5 2006/01/19 00:56:05 Singapore Machinery Exp $

/*********************************************************
 * Created by Singapore Machinery 
 *  
 * 7 Sep 2004
 * password encryption class
 *********************************************************/

package com.smartmrt.main.security;

import java.security.*;

public class MD5Password
{
    public static String getEncodedPassword(String clearTextPassword)
    throws NoSuchAlgorithmException
    {
        // or SHA instead of MD5
        MessageDigest md = MessageDigest.getInstance("MD5");

        md.update(clearTextPassword.getBytes());

        return HexString.bufferToHex(md.digest());
    }

    public static boolean checkPassword(String clearTextTestPassword,
                                        String encodedActualPassword)
    throws NoSuchAlgorithmException
    {
        String encodedTestPassword = MD5Password.getEncodedPassword(
                                         clearTextTestPassword);

        return (encodedTestPassword.equals(encodedActualPassword));
    }

}
