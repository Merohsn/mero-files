package com.amaze.filemanager.crashreport;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Log;

/**
 * Saves the last uncaught exception to the app's own storage the moment it happens.
 *
 * <p>This runs before any screen exists, which is the point: a crash during startup never reaches
 * ACRA's report screen, and the only way to see it is a file that Settings can read afterwards.
 */
public final class CrashReportStore {
  private static final String TAG = "CrashReportStore";
  private static final String FOLDER = "crash";
  private static final String NAME = "last-crash.txt";

  private static volatile boolean installed = false;

  private CrashReportStore() {}

  /** Installs the handler once. Anything already installed is kept and still runs afterwards. */
  public static void install(Context context) {
    if (installed) {
      return;
    }
    final Context app = context.getApplicationContext();
    final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
    Thread.setDefaultUncaughtExceptionHandler(
        new Thread.UncaughtExceptionHandler() {
          @Override
          public void uncaughtException(Thread thread, Throwable throwable) {
            try {
              write(app, thread, throwable);
            } catch (Throwable ignored) {
              // saving the report must never replace the crash that caused it
            }
            if (previous != null) {
              previous.uncaughtException(thread, throwable);
            }
          }
        });
    installed = true;
  }

  public static File reportFile(Context context) {
    final File dir = new File(context.getFilesDir(), FOLDER);
    if (!dir.exists()) {
      //noinspection ResultOfMethodCallIgnored
      dir.mkdirs();
    }
    return new File(dir, NAME);
  }

  /** The last saved report, or null when nothing has crashed since it was last cleared. */
  public static String readLastReport(Context context) {
    final File file = reportFile(context);
    if (!file.exists()) {
      return null;
    }
    FileInputStream in = null;
    try {
      in = new FileInputStream(file);
      final byte[] buffer = new byte[(int) file.length()];
      int read = 0;
      while (read < buffer.length) {
        final int step = in.read(buffer, read, buffer.length - read);
        if (step < 0) {
          break;
        }
        read += step;
      }
      return new String(buffer, 0, read, "UTF-8");
    } catch (Exception e) {
      Log.w(TAG, "could not read the crash report", e);
      return null;
    } finally {
      if (in != null) {
        try {
          in.close();
        } catch (Exception ignored) {
          // nothing useful to do
        }
      }
    }
  }

  public static void clear(Context context) {
    final File file = reportFile(context);
    if (file.exists()) {
      //noinspection ResultOfMethodCallIgnored
      file.delete();
    }
  }

  private static void write(Context context, Thread thread, Throwable throwable) {
    final StringWriter text = new StringWriter();
    final PrintWriter out = new PrintWriter(text);
    out.println("Mero Explorer crash report");
    out.println(
        "Time: "
            + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
    out.println("App: " + versionName(context) + " (" + versionCode(context) + ")");
    out.println(
        "Device: "
            + Build.MANUFACTURER
            + " "
            + Build.MODEL
            + ", Android "
            + Build.VERSION.RELEASE
            + " (API "
            + Build.VERSION.SDK_INT
            + ")");
    out.println("Thread: " + thread.getName());
    out.println();
    throwable.printStackTrace(out);
    out.flush();

    FileOutputStream file = null;
    try {
      file = new FileOutputStream(reportFile(context));
      file.write(text.toString().getBytes("UTF-8"));
      file.flush();
    } catch (Exception e) {
      Log.w(TAG, "could not save the crash report", e);
    } finally {
      if (file != null) {
        try {
          file.close();
        } catch (Exception ignored) {
          // nothing useful to do
        }
      }
    }
  }

  private static String versionName(Context context) {
    try {
      final PackageInfo info =
          context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
      return info.versionName == null ? "?" : info.versionName;
    } catch (Exception e) {
      return "?";
    }
  }

  private static int versionCode(Context context) {
    try {
      return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
    } catch (Exception e) {
      return 0;
    }
  }
}
