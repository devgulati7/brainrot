package com.antibrainrot.dpcprototype;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class DpcReceiver extends DeviceAdminReceiver {
    private static final String TAG = "DpcPrototype";

    @Override
    public void onEnabled(Context context, Intent intent) {
        super.onEnabled(context, intent);
        Log.i(TAG, "DpcReceiver onEnabled");
    }
}
