package com.winlator.core;

import app.gamenative.BuildConfig;

import java.nio.charset.StandardCharsets;

/**
 * Prebuilt Wine/redirect binaries hard-code upstream's package name in their paths. When this app is
 * built under another package name of the same length, rewrite it in place as archives are extracted.
 */
public abstract class PackageRebase {
    private static final String UPSTREAM = "app.gamenative";
    private static final byte[] FROM = UPSTREAM.getBytes(StandardCharsets.US_ASCII);
    private static final byte[] TO = BuildConfig.APPLICATION_ID.getBytes(StandardCharsets.US_ASCII);

    public static final boolean ENABLED = !UPSTREAM.equals(BuildConfig.APPLICATION_ID) && FROM.length == TO.length;
    /** Larger entries are game data or containers, not binaries with embedded paths. */
    public static final long MAX_SIZE = 32L * 1024 * 1024;

    /** Rewrites every occurrence not followed by '.' (those are Java class names). Returns the count. */
    public static int rewrite(byte[] data, int length) {
        int count = 0;
        int last = length - FROM.length;
        for (int i = 0; i <= last; i++) {
            if (data[i] != FROM[0]) continue;
            int j = 1;
            while (j < FROM.length && data[i + j] == FROM[j]) j++;
            if (j < FROM.length) continue;
            int end = i + FROM.length;
            if (end < length && data[end] == '.') continue;
            System.arraycopy(TO, 0, data, i, TO.length);
            count++;
            i = end - 1;
        }
        return count;
    }

    public static String rewrite(String path) {
        return ENABLED ? path.replace("/" + UPSTREAM + "/", "/" + BuildConfig.APPLICATION_ID + "/") : path;
    }
}
