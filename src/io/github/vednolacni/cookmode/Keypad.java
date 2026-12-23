// SPDX-License-Identifier: Apache-2.0
package io.github.vednolacni.cookmode;

import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The letters for searching, drawn by the plugin. A kiosk may have no Android keyboard, or one without Č, Š and Ž, and
 * opening one resizes the overlay on a tablet that redraws slowly. Main thread only.
 *
 * <p>Laid out like a phone's: three rows of even letter keys, a shorter row set in by half a key at each end, the third
 * between a key that clears the words and one that erases a letter, and under them Close, a wide space and Search. On a
 * wide screen the keys keep a phone's proportions in the middle rather than stretching across it.
 */
final class Keypad {
    /** What the keys do. */
    interface Keys {
        void typed(String letter);
        void erase();
        /** All the words gone at once. */
        void clear();
        void close();
        void search();
    }

    private static final int GAP_DP = 5;
    /** The widest the keys get, which on a tablet in landscape keeps a key about as wide as it is tall and a half. */
    static final int WIDEST_DP = 860;

    private final Parts parts;
    private final Keys keys;
    private final int height;
    private final LinearLayout view;

    Keypad(Parts parts, Strings strings, int keyHeightDp, Keys keys) {
        this.parts = parts;
        this.keys = keys;
        height = parts.px(keyHeightDp);
        view = parts.column();
        view.setPadding(0, parts.px(GAP_DP), 0, parts.px(GAP_DP));
        view.setVisibility(View.GONE);
        String[][] rows = strings.language.keyboard();
        int width = rows[0].length;
        float[] sides = widths(width, rows[1].length, rows[2].length);
        view.addView(letters(rows[0], 0), rowAt());
        view.addView(letters(rows[1], sides[0]), rowAt());
        LinearLayout third = parts.row();
        third.addView(icon("mdi:close", strings.cancel, keys::clear, false), keyAt(sides[1], false));
        for (String letter : rows[2]) third.addView(word(letter, false, () -> keys.typed(letter)), keyAt(1, true));
        third.addView(icon("mdi:backspace-outline", strings.erase, keys::erase, true), keyAt(sides[1], true));
        view.addView(third, rowAt());
        LinearLayout last = parts.row();
        last.addView(word(strings.close, false, keys::close), keyAt(2, false));
        last.addView(word(strings.space, false, () -> keys.typed(" ")), keyAt(width - 5, true));
        last.addView(word(strings.search, true, keys::search), keyAt(3, true));
        view.addView(last, rowAt());
    }

    /**
     * How wide, in keys, the space at each end of the second row is, and the clear and erase keys either side of the
     * third, for rows of these lengths to line up with the first: 10, 9 and 7 letters are half a key and a key and a half.
     */
    static float[] widths(int first, int second, int third) {
        return new float[] {(first - second) / 2f, Math.max(1f, (first - third) / 2f)};
    }

    View view() {
        return view;
    }

    boolean open() {
        return view.getVisibility() == View.VISIBLE;
    }

    void show(boolean open) {
        view.setVisibility(open ? View.VISIBLE : View.GONE);
    }

    /** A row of letters, set in by inset keys at each end. */
    private LinearLayout letters(String[] letters, float inset) {
        LinearLayout row = parts.row();
        if (inset > 0) row.addView(new View(parts.context()), keyAt(inset, false));
        for (int i = 0; i < letters.length; i++) {
            String letter = letters[i];
            row.addView(word(letter, false, () -> keys.typed(letter)), keyAt(1, i > 0 || inset > 0));
        }
        if (inset > 0) row.addView(new View(parts.context()), keyAt(inset, false));
        return row;
    }

    private TextView word(String label, boolean filled, Runnable action) {
        // White on KS's teal is 4.37:1, enough only for large text, which at this size means bold.
        TextView key = parts.text(label, label.length() == 1 ? 22 : 18, filled ? 700 : 500, filled ? "onPrimary" : "onSurface", 1);
        key.setGravity(Gravity.CENTER);
        key.setBackground(parts.ripple(filled ? parts.theme().color("primary") : parts.theme().color("surfaceContainerHigh"), parts.theme().radiusControl()));
        Parts.onTap(key, action);
        return key;
    }

    /** A key with a picture rather than a word, a shade darker than the letters. Erase repeats while held. */
    private ImageView icon(String icon, String label, Runnable action, boolean repeats) {
        ImageView key = parts.iconButton(icon, label, "onSurface", 24, repeats ? () -> {} : action);
        key.setBackground(parts.ripple(parts.theme().color("surfaceContainerHighest"), parts.theme().radiusControl()));
        key.setScaleType(ImageView.ScaleType.CENTER);
        if (repeats) parts.repeating(key, action);
        return key;
    }

    private LinearLayout.LayoutParams keyAt(float weight, boolean gap) {
        LinearLayout.LayoutParams at = new LinearLayout.LayoutParams(0, height, weight);
        if (gap) at.setMarginStart(parts.px(GAP_DP));
        return at;
    }

    private LinearLayout.LayoutParams rowAt() {
        LinearLayout.LayoutParams at = parts.wide();
        at.topMargin = parts.px(GAP_DP);
        return at;
    }
}
