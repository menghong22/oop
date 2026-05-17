package com.posapp;

import com.posapp.model.User;

public class Main {
    public static void main(String[] args) {
        // In Main.java:
    AppContext context = new AppContext();

    LoginDialog loginDlg = new LoginDialog(null, context.getAuthController());
    User user = loginDlg.showLogin();  // Blocks until login or close

    if (user != null) {
        MainFrame frame = new MainFrame(context, user);
        frame.setVisible(true);
    } else {
        System.exit(0);
    }
        
    }
}