package com.app.starline.utils;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class IconUtil {

    private static final int DEFAULT_SIZE = 24;

    private static final Map<String, Icon> CACHE =
            new ConcurrentHashMap<>();

    private IconUtil() {
    }

    public static Icon get(String name) {
        return get(name, DEFAULT_SIZE, DEFAULT_SIZE);
    }

    public static Icon get(String name, int width, int height) {

        String cacheKey = name + "@" + width + "x" + height;

        Icon cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        String path = "/icons/" + name + ".svg";

        URL url = IconUtil.class.getResource(path);

        Icon icon;

        if (url == null) {

            System.err.println(
                    "[IconUtil] File tidak ditemukan : "
                            + path);

            icon = createPlaceholderIcon(width, height);

        } else {

            try {

                System.out.println(
                        "[IconUtil] SVG ditemukan : "
                                + url);

                icon = new FlatSVGIcon(url).derive(width, height);

            } catch (Exception e) {

                System.err.println(
                        "[IconUtil] Gagal parsing SVG : "
                                + path);

                e.printStackTrace();

                icon = createPlaceholderIcon(width, height);
            }
        }

        CACHE.put(cacheKey, icon);

        return icon;
    }

    /**
     * Kembalikan icon berwarna PUTIH — dipakai untuk icon di dalam header
     * biru (pnlHeader) supaya kontras dan terlihat jelas.
     *
     * Memakai FlatSVGIcon.ColorFilter(color -> Color.WHITE) yang
     * mengganti semua warna stroke/fill icon menjadi putih saat render,
     * tanpa mengubah file SVG aslinya.
     *
     * Catatan: ColorFilter di-cache terpisah dari versi default supaya
     * kedua versi (warna asli & putih) bisa hidup berdampingan di cache.
     */
    public static Icon getWhite(String name, int width, int height) {

        String cacheKey = name + "@" + width + "x" + height + "_white";

        Icon cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        String path = "/icons/" + name + ".svg";

        URL url = IconUtil.class.getResource(path);

        Icon icon;

        if (url == null) {

            System.err.println(
                    "[IconUtil] File tidak ditemukan : "
                            + path);

            icon = createPlaceholderIcon(width, height);

        } else {

            try {

                FlatSVGIcon svgIcon = new FlatSVGIcon(url).derive(width, height);
                svgIcon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> Color.WHITE));
                icon = svgIcon;

            } catch (Exception e) {

                System.err.println(
                        "[IconUtil] Gagal parsing SVG (white) : "
                                + path);

                e.printStackTrace();

                icon = createPlaceholderIcon(width, height);
            }
        }

        CACHE.put(cacheKey, icon);

        return icon;
    }

    private static ImageIcon createPlaceholderIcon(int width, int height) {

        BufferedImage img = new BufferedImage(
                width,
                height,
                BufferedImage.TYPE_INT_ARGB);

        return new ImageIcon(img);
    }
}