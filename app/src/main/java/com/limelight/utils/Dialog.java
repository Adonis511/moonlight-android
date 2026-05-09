package com.limelight.utils;

import java.util.ArrayList;

import android.app.Activity;

import com.limelight.R;

public class Dialog implements Runnable {
    private final String title;
    private final String message;
    private final Activity activity;
    private final Runnable runOnDismiss;

    private static final ArrayList<Dialog> rundownDialogs = new ArrayList<>();

    private Dialog(Activity activity, String title, String message, Runnable runOnDismiss) {
        this.activity = activity;
        this.title = title;
        this.message = message;
        this.runOnDismiss = runOnDismiss;
    }

    public static void closeDialogs() {
        synchronized (rundownDialogs) {
            for (Dialog d : rundownDialogs) {
                TvOptionSheet.dismiss(d.activity);
            }
            rundownDialogs.clear();
        }
    }

    public static void displayDialog(final Activity activity, String title, String message, final boolean endAfterDismiss) {
        activity.runOnUiThread(new Dialog(activity, title, message, new Runnable() {
            @Override
            public void run() {
                if (endAfterDismiss) {
                    activity.finish();
                }
            }
        }));
    }

    public static void displayDialog(Activity activity, String title, String message, Runnable runOnDismiss) {
        activity.runOnUiThread(new Dialog(activity, title, message, runOnDismiss));
    }

    @Override
    public void run() {
        if (activity.isFinishing()) {
            return;
        }

        synchronized (rundownDialogs) {
            rundownDialogs.add(this);
        }

        final String okLabel = activity.getString(android.R.string.ok);
        final String helpLabel = activity.getString(R.string.help);

        final Runnable removeFromList = new Runnable() {
            @Override
            public void run() {
                synchronized (rundownDialogs) {
                    rundownDialogs.remove(Dialog.this);
                }
            }
        };

        Runnable onOk = new Runnable() {
            @Override
            public void run() {
                removeFromList.run();
                runOnDismiss.run();
            }
        };

        Runnable onHelp = new Runnable() {
            @Override
            public void run() {
                removeFromList.run();
                runOnDismiss.run();
                HelpLauncher.launchTroubleshooting(activity);
            }
        };

        TvOptionSheet.show(activity, title, message,
                new String[]{okLabel, helpLabel},
                new Runnable[]{onOk, onHelp},
                null,
                null,
                true,
                -1);
    }
}
