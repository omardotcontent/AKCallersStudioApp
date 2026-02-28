package me.omaromar93.akcallersstudioapp.Utilities;

import com.sun.jna.Native;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinUser;
import com.sun.jna.win32.W32APIOptions;

public final class WindowsAPI {

    private static WinDef.HWND hwnd;

    public interface MyUser32 extends User32 {
        MyUser32 INSTANCE = Native.load("user32", MyUser32.class, W32APIOptions.DEFAULT_OPTIONS);

        void ReleaseCapture();
    }

    public static void dragWindow(final WinDef.HWND hwnd) {
        final int WM_NCLBUTTONDOWN = 0xA1;
        final int HTCAPTION = 0x2;

        MyUser32.INSTANCE.ReleaseCapture();
        MyUser32.INSTANCE.SendMessage(hwnd, WM_NCLBUTTONDOWN, new WinDef.WPARAM(HTCAPTION), new WinDef.LPARAM(0));
    }

    public static WinDef.HWND getHwnd() {
        return hwnd;
    }

    public static void hideWindowsBar(final String title) {
        hwnd = User32.INSTANCE.FindWindow(null, title);
        if (hwnd == null) {
            System.err.println("Window not found: " + title);
            return;
        }
        System.out.println("Window found");

        // Get current window style
        final int currentStyle = User32.INSTANCE.GetWindowLong(hwnd, WinUser.GWL_STYLE);

        // Retain borders and resize capabilities, remove title bar and system menu
        final int newStyle = (currentStyle & ~(WinUser.WS_CAPTION | WinUser.WS_SYSMENU)) | WinUser.WS_THICKFRAME | WinUser.WS_BORDER;

        // Set the new window style
        User32.INSTANCE.SetWindowLong(hwnd, WinUser.GWL_STYLE, newStyle);

        // Redraw the window with the new style
        User32.INSTANCE.SetWindowPos(hwnd, null, 0, 0, 0, 0,
                WinUser.SWP_NOMOVE | WinUser.SWP_NOSIZE | WinUser.SWP_NOZORDER | WinUser.SWP_FRAMECHANGED | WinUser.SWP_DRAWFRAME);

    }
}
