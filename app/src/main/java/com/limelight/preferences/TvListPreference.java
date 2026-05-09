package com.limelight.preferences;

import com.limelight.R;
import com.limelight.utils.TvOptionSheet;

import android.app.Activity;
import android.content.Context;
import android.preference.ListPreference;
import android.util.AttributeSet;

/**
 * {@link ListPreference} that shows {@link TvOptionSheet} instead of the system list dialog.
 */
public class TvListPreference extends ListPreference {

    public TvListPreference(Context context) {
        super(context);
    }

    public TvListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public TvListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public TvListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onClick() {
        Context ctx = getContext();
        if (!(ctx instanceof Activity) || ((Activity) ctx).isFinishing()) {
            super.onClick();
            return;
        }
        Activity activity = (Activity) ctx;

        CharSequence[] entries = getEntries();
        CharSequence[] values = getEntryValues();
        if (entries == null || values == null || entries.length == 0 || entries.length != values.length) {
            super.onClick();
            return;
        }

        final int n = entries.length;
        final String[] labels = new String[n];
        String currentValue = getValue();
        int highlightIndex = -1;
        for (int i = 0; i < n; i++) {
            labels[i] = entries[i].toString();
            if (currentValue != null && currentValue.equals(values[i].toString())) {
                highlightIndex = i;
            }
        }
        final Runnable[] callbacks = new Runnable[n];
        for (int i = 0; i < n; i++) {
            final int idx = i;
            callbacks[i] = new Runnable() {
                @Override
                public void run() {
                    String val = values[idx].toString();
                    if (callChangeListener(val)) {
                        setValue(val);
                    }
                }
            };
        }

        CharSequence dlgMsg = getDialogMessage();
        CharSequence message = (dlgMsg != null && dlgMsg.length() > 0) ? dlgMsg : null;

        TvOptionSheet.show(activity, getTitle(), message, labels, callbacks,
                activity.getString(R.string.applist_menu_cancel), null, false, highlightIndex);
    }
}
