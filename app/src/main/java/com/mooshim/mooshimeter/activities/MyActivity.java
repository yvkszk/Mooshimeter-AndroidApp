package com.mooshim.mooshimeter.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.mooshim.mooshimeter.common.Util;
import com.mooshim.mooshimeter.devices.BLEDeviceBase;
import com.mooshim.mooshimeter.devices.SimulatedMooshimeterDevice;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created by First on 12/4/2015.
 */
public abstract class MyActivity extends Activity {
    // This is the master list of all Mooshimeters
    private final static Map<String,BLEDeviceBase> mMeterDict;
    static {
        mMeterDict = new ConcurrentHashMap<>();
    }

    public static int getNDevices() {
        synchronized (mMeterDict) {
            return mMeterDict.size();
        }
    }
    public static Collection<BLEDeviceBase> getDevices() {
        synchronized (mMeterDict) {
            return mMeterDict.values();
        }
    }
    public static void clearDeviceCache() {
        synchronized (mMeterDict) {
            //If there's a simulated device, keep it
            mMeterDict.clear();
            if(mSim!=null) {
                putDevice(mSim);
            }
        }
    }
    public static BLEDeviceBase getDeviceWithAddress(String addr) {
        synchronized (mMeterDict) {
            return mMeterDict.get(addr);
        }
    }
    public static void putDevice(BLEDeviceBase device) {
        synchronized (mMeterDict) {
            mMeterDict.put(device.getAddress(),device);
        }
    }
    public static void removeDevice(BLEDeviceBase device) {
        synchronized (mMeterDict) {
            if(device != mSim) {
                mMeterDict.remove(device.getAddress());
            }
        }
    }

    protected void pushActivityToStack(BLEDeviceBase d, Class activity_class) {
        Intent intent = new Intent(this, activity_class);
        if(d!=null) {
            intent.putExtra("addr", d.getAddress());
        }
        startActivityForResult(intent, 0);
    }

    protected String cname() {
        return this.getClass().getName();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.d(cname(),"What do I do with this?");
    }

    @Override
    protected void onCreate(Bundle bundle) {
        Log.d(cname(), "onCreate");
        super.onCreate(bundle);
    }

    /*
     * Apps targeting Android 15+ are drawn edge-to-edge, so the content would otherwise end up
     * underneath the status bar, navigation bar and display cutouts.  Pad the content view with
     * whatever system insets are left over after the action bar has taken its share.
     */
    private void applyWindowInsets() {
        final View content = findViewById(android.R.id.content);
        if(content == null) {
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(content, new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                                             | WindowInsetsCompat.Type.displayCutout());
                v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsetsCompat.CONSUMED;
            }
        });
        ViewCompat.requestApplyInsets(content);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);
        applyWindowInsets();
    }

    @Override
    public void setContentView(View view) {
        super.setContentView(view);
        applyWindowInsets();
    }

    @Override
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        super.setContentView(view, params);
        applyWindowInsets();
    }

    @Override
    protected void onStart() {
        Log.d(cname(), "onStart");
        super.onStart();
    }

    private static SimulatedMooshimeterDevice mSim = null;

    @Override
    protected void onResume() {
        Log.d(cname(), "onResume");
        super.onResume();
        if(Util.getPreferenceBoolean(Util.preference_keys.SIMULATED_METER)) {
            if(mSim==null) {
                mSim = new SimulatedMooshimeterDevice(null);
                putDevice(mSim);
            }
        } else {
            mSim = null;
        }
    }

    @Override
    protected void onPause() {
        Log.d(cname(), "onPause");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(cname(), "onStop");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        Log.d(cname(), "onDestroy");
        super.onDestroy();
    }
}
