package com.fpd.demo.service;

import com.sun.jna.Library;

public interface FpdPlugin extends Library {
    String Initialize(String pszParams);
    String Connect(String pszParams);
    String Ready(String pszParams);
    String Cancel(String pszParams);
    String GetImage(String pszParams);
    String GetStatus(String pszParams);
    String Terminate(String pszParams);
    String Help(String pszParams);
}
