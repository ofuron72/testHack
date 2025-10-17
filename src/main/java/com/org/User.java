package com.org;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.StdCallLibrary;

public interface User extends StdCallLibrary {
    User INSTANCE = Native.load("user32", User.class);

    int WM_SETTEXT = 0x000C;

    WinDef.HWND FindWindowW(String lpClassName, String lpWindowName);
    WinDef.HWND FindWindowExW(WinDef.HWND hwndParent, WinDef.HWND hwndChildAfter, String lpszClass, String lpszWindow);

    boolean SetWindowTextW(WinDef.HWND hWnd, char[] lpString);
    WinDef.LRESULT SendMessageW(WinDef.HWND hWnd, int msg, WinDef.WPARAM wParam, char[] lParam);
}
