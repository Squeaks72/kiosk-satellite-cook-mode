// SPDX-License-Identifier: Apache-2.0
package io.github.vednolacni.cookmode;

import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

/**
 * The button that puts the recipe's ingredients on the shopping list, under Ingredients on the recipe's page and in the
 * ingredients beside a step. A quiet pill, so Start cooking stays the page's main thing, but a whole finger high. Once
 * the ingredients are on the list it says so, and how many, in place of its label.
 */
final class ShopButton {
    private final Parts parts;
    private final TextView view;
    private Model.Shop shown;

    ShopButton(Parts parts, Ui.Actions actions, Strings strings) {
        this.parts = parts;
        view = parts.pill(strings.addToList, "mdi:cart-plus", false, actions::addToShoppingList);
        view.setMinHeight(parts.px(56));
        view.setMaxLines(2);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        view.setVisibility(View.GONE);
    }

    View view() {
        return view;
    }

    void show(Model model) {
        view.setVisibility(model.shop == Model.Shop.NONE ? View.GONE : View.VISIBLE);
        if (!model.shopText.contentEquals(view.getText())) view.setText(model.shopText);
        if (model.shop == shown) return;
        shown = model.shop;
        String icon = shown == Model.Shop.ADDED ? "mdi:cart-check" : shown == Model.Shop.ADDING ? "mdi:cart-arrow-right" : "mdi:cart-plus";
        Drawable glyph = parts.icon(icon, "onPrimaryContainer");
        if (glyph != null) glyph.setBounds(0, 0, parts.px(22), parts.px(22));
        view.setCompoundDrawablesRelative(glyph, null, null, null);
        view.setAlpha(shown == Model.Shop.ADDING ? 0.7f : 1f);
        view.setContentDescription(model.shopText);
    }
}
