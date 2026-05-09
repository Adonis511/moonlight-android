package com.limelight.preferences;

import com.limelight.R;
import com.limelight.utils.TvOptionSheet;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.preference.DialogPreference;
import android.util.AttributeSet;
import android.widget.Toast;

import static com.limelight.binding.input.virtual_controller.VirtualControllerConfigurationLoader.OSC_PREFERENCE;

public class ConfirmDeleteOscPreference extends DialogPreference {

    public ConfirmDeleteOscPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public ConfirmDeleteOscPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ConfirmDeleteOscPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ConfirmDeleteOscPreference(Context context) {
        super(context);
    }

    @Override
    protected void onClick() {
        if (!(getContext() instanceof Activity) || ((Activity) getContext()).isFinishing()) {
            super.onClick();
            return;
        }
        Activity activity = (Activity) getContext();

        CharSequence dlgTitle = getDialogTitle();
        String titleStr = (dlgTitle != null && dlgTitle.length() > 0) ? dlgTitle.toString() : getTitle().toString();
        CharSequence dlgMsg = getDialogMessage();
        String msgStr = (dlgMsg != null && dlgMsg.length() > 0) ? dlgMsg.toString() : null;

        final String yes = activity.getString(R.string.yes);
        final String no = activity.getString(R.string.no);

        TvOptionSheet.show(activity, titleStr, msgStr,
                new String[]{yes, no},
                new Runnable[]{
                        new Runnable() {
                            @Override
                            public void run() {
                                getContext().getSharedPreferences(OSC_PREFERENCE, Context.MODE_PRIVATE).edit().clear().apply();
                                Toast.makeText(getContext(), R.string.toast_reset_osc_success, Toast.LENGTH_SHORT).show();
                            }
                        },
                        new Runnable() {
                            @Override
                            public void run() {
                            }
                        }
                },
                null,
                null,
                false,
                -1);
    }
}
