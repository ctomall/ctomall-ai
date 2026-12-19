package com.ctomall.ai;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * Serves the downloaded update APK to the system installer without AndroidX.
 * Only files inside the app's private update directory can be served.
 */
public class ApkProvider extends ContentProvider {
    public static final String AUTHORITY = "com.ctomall.ai.apk";
    public static final String MIME = "application/vnd.android.package-archive";

    public static Uri uriFor(File file) {
        return Uri.parse("content://" + AUTHORITY + "/" + Uri.encode(file.getName()));
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (getContext() == null) throw new FileNotFoundException("no context");
        String name = uri.getLastPathSegment();
        if (name == null || !name.matches("update(-[0-9]+\\.apk|\\.apk)")) {
            throw new FileNotFoundException("not an update APK");
        }
        File dir = Updater.downloadDir(getContext());
        File file = new File(dir, name);
        try {
            if (!file.getCanonicalFile().getParentFile().equals(dir.getCanonicalFile())) {
                throw new FileNotFoundException("outside update directory");
            }
        } catch (java.io.IOException error) {
            throw new FileNotFoundException("cannot resolve file");
        }
        if (!file.exists()) throw new FileNotFoundException("update file missing");
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return MIME;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
