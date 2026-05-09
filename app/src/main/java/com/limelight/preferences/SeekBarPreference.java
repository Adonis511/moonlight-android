package com.limelight.preferences;

import com.limelight.R;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.preference.DialogPreference;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewParent;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Locale;

// Based on a Stack Overflow example: http://stackoverflow.com/questions/1974193/slider-on-my-preferencescreen
public class SeekBarPreference extends DialogPreference {
    private static final String ANDROID_SCHEMA_URL = "http://schemas.android.com/apk/res/android";
    private static final String SEEKBAR_SCHEMA_URL = "http://schemas.moonlight-stream.com/apk/res/seekbar";

    private static final Object OVERLAY_TAG = new Object();

    private SeekBar seekBar;
    private TextView valueText;
    private final Context context;

    private final String dialogMessage;
    private final String suffix;
    private final int defaultValue;
    private final int maxValue;
    private final int minValue;
    private final int stepSize;
    private final int keyStepSize;
    private final int divisor;
    private int currentValue;

    public SeekBarPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;

        int dialogMessageId = attrs.getAttributeResourceValue(ANDROID_SCHEMA_URL, "dialogMessage", 0);
        if (dialogMessageId == 0) {
            dialogMessage = attrs.getAttributeValue(ANDROID_SCHEMA_URL, "dialogMessage");
        } else {
            dialogMessage = context.getString(dialogMessageId);
        }

        int suffixId = attrs.getAttributeResourceValue(ANDROID_SCHEMA_URL, "text", 0);
        if (suffixId == 0) {
            suffix = attrs.getAttributeValue(ANDROID_SCHEMA_URL, "text");
        } else {
            suffix = context.getString(suffixId);
        }

        defaultValue = attrs.getAttributeIntValue(ANDROID_SCHEMA_URL, "defaultValue", PreferenceConfiguration.getDefaultBitrate(context));
        maxValue = attrs.getAttributeIntValue(ANDROID_SCHEMA_URL, "max", 100);
        minValue = attrs.getAttributeIntValue(SEEKBAR_SCHEMA_URL, "min", 1);
        stepSize = attrs.getAttributeIntValue(SEEKBAR_SCHEMA_URL, "step", 1);
        divisor = attrs.getAttributeIntValue(SEEKBAR_SCHEMA_URL, "divisor", 1);
        keyStepSize = attrs.getAttributeIntValue(SEEKBAR_SCHEMA_URL, "keyStep", 0);
    }

    private static void dismissOverlay(Activity activity) {
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            return;
        }
        for (int i = root.getChildCount() - 1; i >= 0; i--) {
            View c = root.getChildAt(i);
            if (OVERLAY_TAG.equals(c.getTag())) {
                root.removeViewAt(i);
                break;
            }
        }
    }

    private LinearLayout buildSliderContent() {
        LinearLayout.LayoutParams params;
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(6, 6, 6, 6);

        TextView splashText = new TextView(context);
        splashText.setPadding(30, 10, 30, 10);
        if (dialogMessage != null) {
            splashText.setText(dialogMessage);
            splashText.setTextColor(0xFFDDDDDD);
            splashText.setTextSize(16);
        }
        layout.addView(splashText);

        valueText = new TextView(context);
        valueText.setGravity(Gravity.CENTER_HORIZONTAL);
        valueText.setTextSize(32);
        valueText.setTextColor(0xFFFFFFFF);
        valueText.setText("0%");
        params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        layout.addView(valueText, params);

        seekBar = new SeekBar(context);
        float density = context.getResources().getDisplayMetrics().density;
        seekBar.setMinimumHeight((int) (48 * density + 0.5f));
        seekBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                ViewParent parent = v.getParent();
                if (parent != null) {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                        case MotionEvent.ACTION_MOVE:
                            parent.requestDisallowInterceptTouchEvent(true);
                            break;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            parent.requestDisallowInterceptTouchEvent(false);
                            break;
                        default:
                            break;
                    }
                }
                return false;
            }
        });
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int value, boolean b) {
                if (value < minValue) {
                    seekBar.setProgress(minValue);
                    return;
                }

                int roundedValue = ((value + (stepSize - 1)) / stepSize) * stepSize;
                if (roundedValue != value) {
                    seekBar.setProgress(roundedValue);
                    return;
                }

                String t;
                if (divisor != 1) {
                    float floatValue = roundedValue / (float) divisor;
                    t = String.format((Locale) null, "%.1f", floatValue);
                } else {
                    t = String.valueOf(value);
                }
                valueText.setText(suffix == null ? t : t.concat(suffix.length() > 1 ? " " + suffix : suffix));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        layout.addView(seekBar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        if (shouldPersist()) {
            currentValue = getPersistedInt(defaultValue);
        }

        seekBar.setMax(maxValue);
        if (keyStepSize != 0) {
            seekBar.setKeyProgressIncrement(keyStepSize);
        }
        seekBar.setProgress(currentValue);

        return layout;
    }

    @Override
    protected View onCreateDialogView() {
        return buildSliderContent();
    }

    @Override
    protected void onClick() {
        if (!(context instanceof Activity)) {
            super.onClick();
            return;
        }
        final Activity activity = (Activity) context;
        if (activity.isFinishing()) {
            return;
        }

        dismissOverlay(activity);

        if (shouldPersist()) {
            currentValue = getPersistedInt(defaultValue);
        }

        final float density = context.getResources().getDisplayMetrics().density;
        final int pad = (int) (16 * density + 0.5f);
        final int margin = (int) (24 * density + 0.5f);
        final int gap = (int) (10 * density + 0.5f);

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setBackgroundColor(0xE6000000);
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);

        final ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        FrameLayout.LayoutParams scrollLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.gravity = Gravity.CENTER_VERTICAL;
        scroll.setLayoutParams(scrollLp);

        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.tv_option_sheet_card);
        card.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.leftMargin = margin;
        cardLp.rightMargin = margin;
        card.setLayoutParams(cardLp);

        TextView titleTv = new TextView(activity);
        CharSequence dlgTitle = getDialogTitle();
        if (dlgTitle != null && dlgTitle.length() > 0) {
            titleTv.setText(dlgTitle);
        } else {
            titleTv.setText(getTitle());
        }
        titleTv.setTextColor(0xFFFFFFFF);
        titleTv.setTextSize(20);
        titleTv.setPadding(0, 0, 0, (int) (8 * density + 0.5f));
        card.addView(titleTv);

        card.addView(buildSliderContent());

        LinearLayout btnCol = new LinearLayout(activity);
        btnCol.setOrientation(LinearLayout.VERTICAL);
        btnCol.setPadding(0, (int) (12 * density + 0.5f), 0, 0);

        Button ok = new Button(activity);
        ok.setText(android.R.string.ok);
        ok.setAllCaps(false);
        ok.setTextColor(0xFFFFFFFF);
        ok.setBackgroundResource(R.drawable.tv_option_sheet_button);
        ok.setMinHeight((int) (52 * density + 0.5f));
        LinearLayout.LayoutParams okLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        ok.setLayoutParams(okLp);

        Button cancel = new Button(activity);
        cancel.setText(android.R.string.cancel);
        cancel.setAllCaps(false);
        cancel.setTextColor(0xFFFFFFFF);
        cancel.setBackgroundResource(R.drawable.tv_option_sheet_button);
        cancel.setMinHeight((int) (52 * density + 0.5f));
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.topMargin = gap;
        cancel.setLayoutParams(cancelLp);

        final Runnable close = new Runnable() {
            @Override
            public void run() {
                dismissOverlay(activity);
            }
        };

        View.OnKeyListener backClose = new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_BACK) {
                    close.run();
                    return true;
                }
                return false;
            }
        };

        ok.setFocusable(true);
        cancel.setFocusable(true);
        ok.setOnKeyListener(backClose);
        cancel.setOnKeyListener(backClose);
        overlay.setOnKeyListener(backClose);

        ok.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (shouldPersist()) {
                    currentValue = seekBar.getProgress();
                    persistInt(seekBar.getProgress());
                    callChangeListener(seekBar.getProgress());
                }
                notifyChanged();
                close.run();
            }
        });
        cancel.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                close.run();
            }
        });

        btnCol.addView(ok);
        btnCol.addView(cancel);
        card.addView(btnCol);

        scroll.addView(card);
        overlay.addView(scroll);

        ViewGroup content = activity.findViewById(android.R.id.content);
        content.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        overlay.post(new Runnable() {
            @Override
            public void run() {
                if (seekBar != null) {
                    seekBar.requestFocus();
                } else {
                    overlay.requestFocus();
                    ok.requestFocus();
                }
            }
        });
    }

    @Override
    protected void onBindDialogView(View v) {
        super.onBindDialogView(v);
        if (seekBar != null) {
            seekBar.setMax(maxValue);
            if (keyStepSize != 0) {
                seekBar.setKeyProgressIncrement(keyStepSize);
            }
            seekBar.setProgress(currentValue);
        }
    }

    @Override
    protected void onSetInitialValue(boolean restore, Object defaultValue) {
        super.onSetInitialValue(restore, defaultValue);
        if (restore) {
            currentValue = shouldPersist() ? getPersistedInt(this.defaultValue) : 0;
        } else {
            currentValue = (Integer) defaultValue;
        }
    }

    public void setProgress(int progress) {
        this.currentValue = progress;
        if (seekBar != null) {
            seekBar.setProgress(progress);
        }
    }

    public int getProgress() {
        return currentValue;
    }
}
