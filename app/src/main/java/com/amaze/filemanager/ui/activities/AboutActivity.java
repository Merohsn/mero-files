/*
 * Copyright (C) 2014-2026 Arpit Khurana <arpitkh96@gmail.com>, Vishal Nehra <vishalmeham2@gmail.com>,
 * Emmanuel Messulam<emmanuelbendavid@gmail.com>, Raymond Lai <airwave209gt at gmail.com> and Contributors.
 *
 * This file is part of Amaze File Manager, used under the GNU General Public License v3.0.
 * Mero Files is a fork of Amaze File Manager; see LICENSE.txt.
 */

package com.amaze.filemanager.ui.activities;

import java.io.File;
import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.amaze.filemanager.BuildConfig;
import com.amaze.filemanager.LogHelper;
import com.amaze.filemanager.R;
import com.amaze.filemanager.ui.activities.superclasses.ThemedActivity;
import com.amaze.filemanager.ui.dialogs.share.ShareTask;
import com.amaze.filemanager.ui.theme.AppTheme;
import com.amaze.filemanager.utils.Utils;
import com.mikepenz.aboutlibraries.Libs;
import com.mikepenz.aboutlibraries.LibsBuilder;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;

/** The About screen: who made this app, how to reach him, and the licence it is built on. */
public class AboutActivity extends ThemedActivity implements View.OnClickListener {
  private static final Logger LOG = LoggerFactory.getLogger(AboutActivity.class);

  private static final String DEVELOPER_EMAIL = "amrhassan23@yahoo.com";
  private static final String DEVELOPER_HANDLE = "@AmrHassanESL";
  private static final String URL_UPSTREAM = "https://github.com/TeamAmaze/AmazeFileManager";

  // The companion utilities app is still Amaze's own product, so these point at it unchanged.
  public static final String PACKAGE_AMAZE_UTILS = "com.amaze.fileutilities";
  public static final String URL_AMAZE_UTILS = "market://details?id=" + PACKAGE_AMAZE_UTILS;
  public static final String URL_AMAZE_UTILS_FDROID =
      "https://f-droid.org/en/packages/" + PACKAGE_AMAZE_UTILS + "/";

  @Override
  public void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_about);

    final View root = findViewById(R.id.about_root);
    final Toolbar toolbar = findViewById(R.id.toolbar);
    setSupportActionBar(toolbar);
    if (getSupportActionBar() != null) {
      getSupportActionBar().setDisplayHomeAsUpEnabled(true);
      getSupportActionBar().setTitle(R.string.about_mero_files);
    }
    initStatusBarResources(root);

    final TextView version = findViewById(R.id.about_version);
    version.setText(
        getString(
            R.string.about_version_format, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));

    final TextView email = findViewById(R.id.about_email_value);
    email.setText(DEVELOPER_EMAIL);
    email.setOnClickListener(this);

    final TextView handle = findViewById(R.id.about_handle_value);
    handle.setText(DEVELOPER_HANDLE);
    handle.setOnClickListener(this);

    findViewById(R.id.about_credit_value).setOnClickListener(this);
    findViewById(R.id.about_licenses_value).setOnClickListener(this);
    findViewById(R.id.about_logs_value).setOnClickListener(this);
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    if (item.getItemId() == android.R.id.home) {
      onBackPressed();
    }
    return super.onOptionsItemSelected(item);
  }

  @Override
  public void onClick(View v) {
    final int id = v.getId();
    if (id == R.id.about_email_value) {
      final Intent mail = Utils.buildEmailIntent(this, null, DEVELOPER_EMAIL);
      if (mail.resolveActivity(getPackageManager()) != null) {
        startActivity(mail);
      } else {
        copyToClipboard(DEVELOPER_EMAIL, R.string.about_email_copied);
      }
    } else if (id == R.id.about_handle_value) {
      copyToClipboard(DEVELOPER_HANDLE, R.string.about_handle_copied);
    } else if (id == R.id.about_credit_value) {
      Utils.openURL(URL_UPSTREAM, this);
    } else if (id == R.id.about_licenses_value) {
      showLicenses();
    } else if (id == R.id.about_logs_value) {
      shareLogs();
    }
  }

  private void copyToClipboard(String text, int toastMessage) {
    final ClipboardManager clipboard =
        (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
    if (clipboard != null) {
      clipboard.setPrimaryClip(ClipData.newPlainText(text, text));
    }
    Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
  }

  private void shareLogs() {
    try {
      final File logFile = new File(getCacheDir(), "logs.txt");
      final Uri logUri = FileProvider.getUriForFile(this, getPackageName(), logFile);
      final ArrayList<Uri> logUriList = new ArrayList<>();
      logUriList.add(logUri);
      new ShareTask(this, logUriList, getAppTheme(), getAccent()).execute("*/*");
    } catch (Exception e) {
      LOG.warn("failed to share logs", e);
      Toast.makeText(this, R.string.about_logs_missing, Toast.LENGTH_SHORT).show();
    }
  }

  private void showLicenses() {
    final LibsBuilder libsBuilder =
        new LibsBuilder()
            .withLibraries("apachemina") // Not auto-detected for some reason
            .withActivityTitle(getString(R.string.libraries))
            .withAboutIconShown(true)
            .withAboutVersionShownName(true)
            .withAboutVersionShownCode(false)
            .withAboutDescription(getString(R.string.about_amaze))
            .withAboutSpecial1(getString(R.string.license))
            .withAboutSpecial1Description(getString(R.string.amaze_license))
            .withAboutSpecial2(getString(R.string.unrar_license_title))
            .withAboutSpecial2Description(getString(R.string.unrar_license_text))
            .withLicenseShown(true);

    switch (getAppTheme()) {
      case LIGHT:
        libsBuilder.withActivityStyle(Libs.ActivityStyle.LIGHT_DARK_TOOLBAR);
        break;
      case DARK:
        libsBuilder.withActivityStyle(Libs.ActivityStyle.DARK);
        break;
      case BLACK:
        libsBuilder.withActivityTheme(R.style.AboutLibrariesTheme_Black);
        break;
      default:
        LogHelper.logOnProductionOrCrash("Incorrect value for switch");
    }

    libsBuilder.start(this);
  }
}
