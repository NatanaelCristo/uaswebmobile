package com.example.uaswebmobile.util;

import android.content.Context;
import cn.pedant.SweetAlert.SweetAlertDialog;

public class SweetAlertHelper {
    
    public static void showSuccess(Context context, String title, String message) {
        new SweetAlertDialog(context, SweetAlertDialog.SUCCESS_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .show();
    }
    
    public static void showError(Context context, String title, String message) {
        new SweetAlertDialog(context, SweetAlertDialog.ERROR_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .show();
    }
    
    public static void showWarning(Context context, String title, String message) {
        new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .show();
    }
    
    public static void showInfo(Context context, String title, String message) {
        new SweetAlertDialog(context, SweetAlertDialog.NORMAL_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .show();
    }
    
    public static void showSuccessWithCallback(Context context, String title, String message, SweetAlertDialog.OnSweetClickListener callback) {
        new SweetAlertDialog(context, SweetAlertDialog.SUCCESS_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .setConfirmClickListener(callback)
                .show();
    }
    
    public static void showConfirmDialog(Context context, String title, String message, 
                                        String confirmText, String cancelText,
                                        SweetAlertDialog.OnSweetClickListener confirmCallback) {
        new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                .setTitleText(title)
                .setContentText(message)
                .setConfirmText(confirmText)
                .setCancelText(cancelText)
                .setConfirmClickListener(confirmCallback)
                .show();
    }
}

