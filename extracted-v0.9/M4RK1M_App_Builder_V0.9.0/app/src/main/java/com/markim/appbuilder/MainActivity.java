package com.markim.appbuilder;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.ClipData;
import android.view.DragEvent;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.InputType;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.HorizontalScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(18, 21, 28);
    private final int PANEL = Color.rgb(29, 34, 44);
    private final int BLUE = Color.rgb(45, 125, 245);
    private final int WHITE = Color.rgb(240, 244, 250);
    private final int MUTED = Color.rgb(160, 170, 185);
    private LinearLayout root;
    private LinearLayout content;
    private SharedPreferences prefs;
    private String selectedTemplateType = "All";
    private static final int PICK_IMAGE_REQUEST = 610;
    private static final int EXPORT_BACKUP_REQUEST = 611;
    private static final int IMPORT_BACKUP_REQUEST = 612;
    private static final int PICK_COMPONENT_IMAGE_REQUEST = 613;
    private int pendingComponentImageIndex = -1;
    private String activeProjectId = "";
    private String editorTemplate = "";
    private String calculatorExpression = "";
    private TextView calculatorLiveDisplay;
    private String pendingImageField = "";
    private EditText customizeName, customizeTagline;
    private ImageView customizeLogoPreview, customizeHeroPreview;
    private TextView customizePreviewBrand, customizePreviewTagline, customizePreviewButton;
    private LinearLayout customizePreviewPanel;
    private LinearLayout customizeComponentsPreview;
    private String customizePrimary = "#2D7DF5";
    private String customizeLogoUri = "";
    private String customizeHeroUri = "";
    private JSONArray editorScreens = new JSONArray();
    private JSONArray editorSections = new JSONArray();
    private JSONObject templatePreviewValues = new JSONObject();
    private LinearLayout editorScreenList;
    private LinearLayout editorSectionList;
    private LinearLayout pageSelectorList;
    private String selectedScreenId = "";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("builder_projects", MODE_PRIVATE);
        showDashboard();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setBackground(shape(BLUE, 14));
        b.setPadding(18, 10, 18, 10);
        b.setMinHeight(48);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private LinearLayout page(String title, String subtitle) {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(16, 12, 16, 10);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(4, 4, 4, 10);

        Button menu = new Button(this);
        menu.setText("☰");
        menu.setTextSize(21);
        menu.setTextColor(WHITE);
        menu.setAllCaps(false);
        menu.setMinWidth(48);
        menu.setMinHeight(48);
        menu.setBackground(shape(PANEL, 14));
        menu.setOnClickListener(v -> showNavigationDrawer());
        top.addView(menu, new LinearLayout.LayoutParams(48, 48));

        ImageView workspaceLogo = new ImageView(this);
        workspaceLogo.setImageResource(R.drawable.logo_markim);
        workspaceLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(36, 36);
        logoParams.leftMargin = 10;
        logoParams.rightMargin = 3;
        top.addView(workspaceLogo, logoParams);

        LinearLayout brandStack = new LinearLayout(this);
        brandStack.setOrientation(LinearLayout.VERTICAL);
        brandStack.setPadding(5, 0, 0, 0);
        brandStack.addView(text("M4RK1M", 16, WHITE, true));
        brandStack.addView(text("APP BUILDER", 10, BLUE, true));
        top.addView(brandStack, new LinearLayout.LayoutParams(0, -2, 1));
        TextView version = text("V0.8.4", 11, MUTED, true);
        version.setPadding(10, 7, 10, 7);
        version.setBackground(shape(PANEL, 12));
        top.addView(version);
        root.addView(top);

        View line = new View(this);
        line.setBackgroundColor(Color.rgb(47, 55, 70));
        root.addView(line, new LinearLayout.LayoutParams(-1, 1));

        TextView heading = text(title, 25, WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = 16;
        root.addView(heading, hp);
        TextView sub = text(subtitle, 13, MUTED, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 5;
        root.addView(sub, sp);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, 16, 0, 104);
        scroll.addView(content);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 0, 1);
        cp.topMargin = 4;
        root.addView(scroll, cp);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(5, 5, 5, 5);
        nav.setBackground(shape(PANEL, 18));
        nav.setElevation(8f);
        String[] labels = {"⌂  Home", "▦  Templates", "▤  Projects"};
        Runnable[] actions = {this::showDashboard, this::showTemplates, this::showProjects};
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            Button n = new Button(this);
            n.setText(labels[i]);
            n.setTextSize(11);
            n.setPadding(3, 0, 3, 0);
            n.setAllCaps(false);
            n.setTextColor(WHITE);
            n.setBackground(shape(i == currentNavIndex(title) ? Color.rgb(39, 78, 135) : Color.TRANSPARENT, 14));
            n.setMinHeight(48);
            n.setOnClickListener(v -> actions[index].run());
            nav.addView(n, new LinearLayout.LayoutParams(0, 50, 1));
        }
        root.addView(nav);
        setContentView(root);
        return content;
    }

    private int currentNavIndex(String title) {
        if (title.toLowerCase().contains("template") || title.toLowerCase().contains("preview")) return 1;
        if (title.toLowerCase().contains("project")) return 2;
        return 0;
    }

    private void showNavigationDrawer() {
        String[] items = {"Dashboard", "My Projects", "Template Library", "About V0.8.4"};
        new AlertDialog.Builder(this)
            .setTitle("M4RK1M Workspace")
            .setItems(items, (dialog, which) -> {
                if (which == 0) showDashboard();
                else if (which == 1) showProjects();
                else if (which == 2) showTemplates();
                else new AlertDialog.Builder(this).setTitle("M4RK1M App Builder V0.6.0")
                    .setMessage("A mobile-first app creation workspace with premium templates and a visual customizer for project names, branding, colors and images.")
                    .setPositiveButton("Got it", null).show();
            }).show();
    }

    private void card(String title, String desc, String actionLabel, Runnable action) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(16, 15, 16, 15);
        box.setBackground(shape(PANEL, 18));
        TextView h = text(title, 18, WHITE, true);
        box.addView(h);
        TextView d = text(desc, 13, MUTED, false);
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.topMargin = 6;
        box.addView(d, dp);
        if (actionLabel != null) {
            Button b = button(actionLabel, action);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
            bp.topMargin = 12;
            box.addView(b, bp);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = 12;
        content.addView(box, p);
    }

    private void showDashboard() {
        page("Your workspace", "Create and organize Android app ideas from your phone.");
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(18, 20, 18, 20);
        hero.setBackground(shape(Color.rgb(29, 66, 119), 20));
        hero.addView(text("TURN YOUR IDEA INTO AN APP", 10, Color.rgb(190, 216, 255), true));
        TextView heroTitle = text("Build without coding.", 24, WHITE, true);
        LinearLayout.LayoutParams htp = new LinearLayout.LayoutParams(-1, -2);
        htp.topMargin = 8;
        hero.addView(heroTitle, htp);
        TextView heroDesc = text("Start with a professional template, preview the design, and create your project.", 13, Color.rgb(220, 231, 248), false);
        LinearLayout.LayoutParams hdp = new LinearLayout.LayoutParams(-1, -2);
        hdp.topMargin = 7;
        hero.addView(heroDesc, hdp);
        Button start = button("Explore templates  →", this::showTemplates);
        LinearLayout.LayoutParams stp = new LinearLayout.LayoutParams(-1, -2);
        stp.topMargin = 15;
        hero.addView(start, stp);
        content.addView(hero, new LinearLayout.LayoutParams(-1, -2));

        sectionLabel("QUICK ACCESS");
        card("Template Library", "Explore Ready-made and Advanced app layouts with sample previews.", "Browse templates", this::showTemplates);
        card("My Projects", "Open the projects saved on this device.", "View projects", this::showProjects);

        sectionLabel("WHAT'S NEW IN V0.6.0");
        card("Mobile-first workspace", "A cleaner WordPress-inspired mobile dashboard with a navigation drawer and bottom navigation.", null, null);
        card("Visual template gallery", "Browse image-led template cards with individual branding, photography and distinct app identities.", null, null);
        card("Twelve distinct mobile designs", "Store, restaurant, booking, finance, inventory, fishing, school, portfolio, services and more.", null, null);
        card("Visual App Customizer", "Edit each saved project's app name, tagline, brand color, logo and hero image with a live preview.", null, null);
    }

    private void sectionLabel(String label) {
        TextView t = text(label, 10, BLUE, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 18;
        p.bottomMargin = 9;
        content.addView(t, p);
    }

    private String[][] templates() {
        return new String[][] {
            {"Online Store", "Product browsing, categories, cart and order summary.", "Ready-made"},
            {"Restaurant Ordering", "Restaurant menu, featured meals and order details.", "Advanced"},
            {"Booking & Appointment", "Service list, available slots and booking summary.", "Advanced"},
            {"Business Manager", "Business overview with sales, expenses and activity.", "Advanced"},
            {"Expense Tracker", "Balance overview, spending categories and transactions.", "Ready-made"},
            {"Inventory Manager", "Product stock, low-stock alerts and item list.", "Advanced"},
            {"Fishing Logbook", "Fishing trips, catches, locations and trip notes.", "Ready-made"},
            {"School Manager", "Student overview, class schedule and announcements.", "Advanced"},
            {"Personal Portfolio", "Profile, featured work and contact section.", "Ready-made"},
            {"Service Business", "Services, business profile and customer inquiries.", "Ready-made"},
            {"Business Card", "A profile page with a name, role and contact actions.", "Ready-made"},
            {"Simple Calculator", "A calculator layout with a display and number keys.", "Ready-made"}
        };
    }

    private void showTemplates() {
        page("Template library", "Choose a starting point for your next app.");
        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.HORIZONTAL);
        filters.setPadding(0, 0, 0, 12);
        String[] types = {"All", "Ready-made", "Advanced"};
        for (String type : types) {
            Button b = new Button(this);
            b.setText(type);
            b.setTextSize(11);
            b.setAllCaps(false);
            b.setTextColor(WHITE);
            b.setMinHeight(44);
            b.setPadding(10, 0, 10, 0);
            b.setBackground(shape(selectedTemplateType.equals(type) ? BLUE : PANEL, 16));
            b.setOnClickListener(v -> {
                selectedTemplateType = type;
                showTemplates();
            });
            LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(0, 44, 1);
            fp.setMargins(3, 0, 3, 0);
            filters.addView(b, fp);
        }
        content.addView(filters);

        int shown = 0;
        for (String[] item : templates()) {
            if (!selectedTemplateType.equals("All") && !selectedTemplateType.equals(item[2])) continue;
            shown++;
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(15, 14, 15, 14);
            box.setBackground(shape(PANEL, 18));

            ImageView galleryPhoto = new ImageView(this);
            galleryPhoto.setImageResource(templatePhotoResource(item[0]));
            galleryPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            galleryPhoto.setBackground(shape(Color.rgb(12, 18, 29), 14));
            galleryPhoto.setClipToOutline(true);
            LinearLayout.LayoutParams galleryPhotoParams = new LinearLayout.LayoutParams(-1, 118);
            galleryPhotoParams.bottomMargin = 12;
            box.addView(galleryPhoto, galleryPhotoParams);

            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            ImageView thumb = new ImageView(this);
            thumb.setImageResource(templateLogoResource(item[0]));
            thumb.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams thumbParams = new LinearLayout.LayoutParams(62, 62);
            thumbParams.rightMargin = 2;
            row.addView(thumb, thumbParams);
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            details.setPadding(11, 0, 0, 0);
            details.addView(text(item[0], 16, WHITE, true));
            TextView type = text(item[2].toUpperCase(), 9, item[2].equals("Advanced") ? Color.rgb(105, 174, 255) : Color.rgb(102, 210, 177), true);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
            tp.topMargin = 4;
            details.addView(type, tp);
            row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
            box.addView(row);
            TextView desc = text(item[1], 12, MUTED, false);
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
            dp.topMargin = 11;
            box.addView(desc, dp);
            Button preview = button("Preview template  →", () -> showPreview(item[0]));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
            bp.topMargin = 12;
            box.addView(preview, bp);
            LinearLayout.LayoutParams outer = new LinearLayout.LayoutParams(-1, -2);
            outer.bottomMargin = 11;
            content.addView(box, outer);
        }
        if (shown == 0) card("No templates found", "Choose another template category.", null, null);
        TextView note = text("Each new project starts with a template-specific set of screens and editable content blocks. Use the visual editor to customize pages; standalone APK export is not included yet.", 11, MUTED, false);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = 5;
        content.addView(note, np);
    }

    private String templateIcon(String name) {
        if (name.contains("Store")) return "▣";
        if (name.contains("Restaurant")) return "♨";
        if (name.contains("Booking")) return "▦";
        if (name.contains("Manager")) return "▤";
        if (name.contains("Expense")) return "₱";
        if (name.contains("Inventory")) return "▥";
        if (name.contains("Fishing")) return "♧";
        if (name.contains("School")) return "▣";
        if (name.contains("Portfolio")) return "◇";
        if (name.contains("Service")) return "⚙";
        if (name.contains("Card")) return "◎";
        return "＋";
    }

    private void showPreview(String template) {
        page(template + " preview", "Premium sample design • Your project has not been created yet.");

        LinearLayout device = new LinearLayout(this);
        device.setOrientation(LinearLayout.VERTICAL);
        device.setPadding(7, 7, 7, 7);
        device.setBackground(shape(Color.rgb(5, 8, 14), 30));

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setPadding(15, 13, 15, 16);
        screen.setBackground(shape(Color.rgb(247, 248, 251), 23));
        device.addView(screen, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout status = new LinearLayout(this);
        status.setGravity(Gravity.CENTER_VERTICAL);
        TextView time = text("9:41", 10, Color.rgb(70, 78, 92), true);
        status.addView(time, new LinearLayout.LayoutParams(0, -2, 1));
        status.addView(text("●  ●  ▰", 9, Color.rgb(70, 78, 92), true));
        screen.addView(status);

        renderSample(screen, template);
        addSpace(screen, 13);
        TextView disclaimer = text("SAMPLE PREVIEW  ·  Illustrative content", 9,
            Color.rgb(135, 145, 160), true);
        disclaimer.setGravity(Gravity.CENTER);
        screen.addView(disclaimer);

        LinearLayout.LayoutParams deviceParams = new LinearLayout.LayoutParams(-1, -2);
        deviceParams.bottomMargin = 14;
        content.addView(device, deviceParams);

        card("Ready to use this layout?", "Create a local project with template-specific pages and editable starter components. Standalone APK export is not included yet.", "Use this template", () -> createProject(template));
        Button back = button("Back to templates", this::showTemplates);
        content.addView(back, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addSpace(LinearLayout parent, int height) {
        View spacer = new View(this);
        parent.addView(spacer, new LinearLayout.LayoutParams(1, height));
    }

    private TextView previewText(String value, int size, int color, boolean bold) {
        TextView t = text(value, size, color, bold);
        t.setIncludeFontPadding(true);
        return t;
    }

    private void previewHeading(LinearLayout parent, String title, String subtitle, int titleColor, int subColor) {
        TextView h = previewText(title, 22, titleColor, true);
        parent.addView(h);
        TextView sub = previewText(subtitle, 11, subColor, false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 3;
        parent.addView(sub, p);
    }

    private LinearLayout previewPanel(LinearLayout parent, int color, int padding, int radius) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(padding, padding, padding, padding);
        panel.setBackground(shape(color, radius));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 10;
        parent.addView(panel, p);
        return panel;
    }

    private GradientDrawable gradient(int first, int second, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{first, second});
        d.setCornerRadius(radius);
        return d;
    }

    private TextView previewChip(String label, int bg, int fg) {
        TextView chip = previewText(label, 10, fg, true);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(11, 8, 11, 8);
        chip.setBackground(shape(bg, 18));
        return chip;
    }

    private void previewSection(LinearLayout parent, String title, int color) {
        TextView t = previewText(title, 14, color, true);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 15;
        parent.addView(t, p);
    }

    private void previewAction(LinearLayout parent, String label, int bg, int fg) {
        TextView b = previewText(label, 11, fg, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(12, 12, 12, 12);
        b.setBackground(shape(bg, 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 11;
        parent.addView(b, p);
    }

    private void previewTopBar(LinearLayout parent, String brand, String right, int brandColor, int rightColor) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView mark = new ImageView(this);
        mark.setImageResource(brandLogoResource(brand));
        mark.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams markParams = new LinearLayout.LayoutParams(31, 31);
        markParams.rightMargin = 8;
        row.addView(mark, markParams);

        LinearLayout brandStack = new LinearLayout(this);
        brandStack.setOrientation(LinearLayout.VERTICAL);
        brandStack.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = previewText(brand, 12, brandColor, true);
        brandStack.addView(name);
        TextView tag = previewText("MOBILE APP", 7, brandColor, false);
        tag.setAlpha(0.70f);
        brandStack.addView(tag);
        row.addView(brandStack, new LinearLayout.LayoutParams(0, -2, 1));
        TextView action = previewText(right, 9, rightColor, true);
        action.setGravity(Gravity.CENTER);
        action.setPadding(7, 6, 7, 6);
        action.setBackground(shape(Color.argb(24, rightColor == Color.WHITE ? 120 : Color.red(rightColor),
            rightColor == Color.WHITE ? 150 : Color.green(rightColor), rightColor == Color.WHITE ? 190 : Color.blue(rightColor)), 9));
        row.addView(action);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 8;
        p.bottomMargin = 12;
        parent.addView(row, p);
    }

    private void previewPillRow(LinearLayout parent, String[] labels, int bg, int fg) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < labels.length; i++) {
            TextView c = previewChip(labels[i], i == 0 ? fg : bg, i == 0 ? Color.WHITE : fg);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(2, 0, 4, 0);
            row.addView(c, p);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 10;
        parent.addView(row, p);
    }

    private void previewStat(LinearLayout parent, String value, String label, int bg, int valueColor, int labelColor) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(11, 11, 9, 11);
        tile.setBackground(shape(bg, 13));
        tile.addView(previewText(value, 19, valueColor, true));
        TextView l = previewText(label, 9, labelColor, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = 2;
        tile.addView(l, lp);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
        p.setMargins(3, 0, 3, 0);
        parent.addView(tile, p);
    }

    private void previewInfoRow(LinearLayout parent, String title, String detail, String value,
                                int bg, int titleColor, int detailColor, int valueColor) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(10, 10, 10, 10);
        row.setBackground(shape(bg, 12));
        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.addView(previewText(title, 11, titleColor, true));
        TextView sub = previewText(detail, 9, detailColor, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 2;
        left.addView(sub, sp);
        row.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(previewText(value, 11, valueColor, true));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 7;
        parent.addView(row, p);
    }

    private void previewBottomBar(LinearLayout parent, String[] items, int bg, int fg, int active) {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(3, 8, 3, 7);
        bar.setBackground(shape(bg, 13));
        for (int i = 0; i < items.length; i++) {
            boolean selected = i == active;
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            ImageView icon = new ImageView(this);
            icon.setImageResource(navIconResource(items[i]));
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setColorFilter(selected ? fg : Color.rgb(135, 143, 154));
            cell.addView(icon, new LinearLayout.LayoutParams(17, 17));
            TextView label = previewText(items[i], 7, selected ? fg : Color.rgb(135, 143, 154), selected);
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-1, -2);
            labelParams.topMargin = 3;
            cell.addView(label, labelParams);
            bar.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 13;
        parent.addView(bar, p);
    }

    private void previewProductTile(LinearLayout parent, String symbol, String title, String price,
                                    int artBg, int textColor, int priceColor) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(7, 7, 7, 9);
        tile.setBackground(shape(Color.WHITE, 13));
        TextView art = previewText(symbol, 30, textColor, true);
        art.setGravity(Gravity.CENTER);
        art.setBackground(shape(artBg, 10));
        tile.addView(art, new LinearLayout.LayoutParams(-1, 75));
        TextView name = previewText(title, 10, textColor, true);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = 7;
        tile.addView(name, np);
        TextView cost = previewText(price, 11, priceColor, true);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = 2;
        tile.addView(cost, cp);
        LinearLayout.LayoutParams outer = new LinearLayout.LayoutParams(0, -2, 1);
        outer.setMargins(3, 0, 3, 0);
        parent.addView(tile, outer);
    }

    private void previewPhotoProductTile(LinearLayout parent, int photoResource, String title, String price,
                                         int titleColor, int priceColor) {
        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(6, 6, 6, 8);
        tile.setBackground(shape(Color.WHITE, 12));
        ImageView image = createPreviewImage(photoResource, 76, 9);
        tile.addView(image, new LinearLayout.LayoutParams(-1, 76));
        TextView name = previewText(title, 9, titleColor, true);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = 6;
        tile.addView(name, np);
        TextView cost = previewText(price, 10, priceColor, true);
        tile.addView(cost);
        LinearLayout.LayoutParams outer = new LinearLayout.LayoutParams(0, -2, 1);
        outer.setMargins(3, 0, 3, 0);
        parent.addView(tile, outer);
    }

    private ImageView createPreviewImage(int resourceId, int height, int radius) {
        ImageView image = new ImageView(this);
        image.setImageResource(resourceId);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(shape(Color.rgb(225, 230, 237), radius));
        image.setClipToOutline(true);
        image.setAdjustViewBounds(false);
        image.setLayoutParams(new LinearLayout.LayoutParams(-1, height));
        return image;
    }

    private void addPreviewImage(LinearLayout parent, int resourceId, int height, int radius) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, height);
        params.topMargin = 9;
        parent.addView(createPreviewImage(resourceId, height, radius), params);
    }

    private int templatePhotoResource(String template) {
        if ("Online Store".equals(template)) return R.drawable.photo_store;
        if ("Restaurant Ordering".equals(template)) return R.drawable.photo_food;
        if ("Booking & Appointment".equals(template)) return R.drawable.photo_salon;
        if ("Business Manager".equals(template)) return R.drawable.photo_inventory;
        if ("Expense Tracker".equals(template)) return R.drawable.photo_inventory_goods;
        if ("Inventory Manager".equals(template)) return R.drawable.photo_inventory_rice;
        if ("Fishing Logbook".equals(template)) return R.drawable.photo_river;
        if ("School Manager".equals(template)) return R.drawable.photo_school;
        if ("Personal Portfolio".equals(template)) return R.drawable.photo_portfolio;
        if ("Service Business".equals(template)) return R.drawable.photo_service;
        if ("Business Card".equals(template)) return R.drawable.photo_portfolio;
        return R.drawable.logo_calculator;
    }

    private int templateLogoResource(String template) {
        if ("Online Store".equals(template)) return R.drawable.logo_store;
        if ("Restaurant Ordering".equals(template)) return R.drawable.logo_restaurant;
        if ("Booking & Appointment".equals(template)) return R.drawable.logo_booking;
        if ("Business Manager".equals(template)) return R.drawable.logo_business;
        if ("Expense Tracker".equals(template)) return R.drawable.logo_expense;
        if ("Inventory Manager".equals(template)) return R.drawable.logo_inventory;
        if ("Fishing Logbook".equals(template)) return R.drawable.logo_fishing;
        if ("School Manager".equals(template)) return R.drawable.logo_school;
        if ("Personal Portfolio".equals(template)) return R.drawable.logo_portfolio;
        if ("Service Business".equals(template)) return R.drawable.logo_service;
        if ("Business Card".equals(template)) return R.drawable.logo_card;
        return R.drawable.logo_calculator;
    }

    private int brandLogoResource(String brand) {
        String b = brand.toUpperCase();
        if (b.contains("MUSE")) return R.drawable.logo_store;
        if (b.contains("SAVOR")) return R.drawable.logo_restaurant;
        if (b.contains("ATELIER") && b.contains("BEAUTY")) return R.drawable.logo_booking;
        if (b.contains("NORTHSTAR")) return R.drawable.logo_business;
        if (b.contains("POCKET")) return R.drawable.logo_expense;
        if (b.contains("STOCKROOM")) return R.drawable.logo_inventory;
        if (b.contains("TIDELINE")) return R.drawable.logo_fishing;
        if (b.contains("CAMPUS")) return R.drawable.logo_school;
        if (b.contains("ALEX MORGAN")) return R.drawable.logo_portfolio;
        if (b.contains("SERVICE CO")) return R.drawable.logo_service;
        if (b.contains("PERSONAL")) return R.drawable.logo_card;
        return R.drawable.logo_calculator;
    }

    private int navIconResource(String label) {
        String key = label.toLowerCase().trim();
        if (key.equals("home")) return R.drawable.ic_home;
        if (key.equals("explore") || key.equals("discover") || key.equals("search")) return R.drawable.ic_search;
        if (key.equals("shop") || key.equals("cart") || key.equals("orders")) return R.drawable.ic_cart;
        if (key.equals("saved") || key.equals("notes")) return R.drawable.ic_note;
        if (key.equals("account") || key.equals("profile") || key.equals("me")) return R.drawable.ic_profile;
        if (key.equals("menu") || key.equals("more") || key.equals("overview") || key.equals("dashboard")) return R.drawable.ic_grid;
        if (key.equals("offers")) return R.drawable.ic_offer;
        if (key.equals("bookings") || key.equals("schedule")) return R.drawable.ic_booking;
        if (key.equals("messages")) return R.drawable.ic_messages;
        if (key.equals("sales")) return R.drawable.ic_sales;
        if (key.equals("stock") || key.equals("products") || key.equals("inventory")) return R.drawable.ic_stock;
        if (key.equals("activity") || key.equals("stats") || key.equals("reports")) return R.drawable.ic_chart;
        if (key.equals("budget")) return R.drawable.ic_budget;
        if (key.equals("scan")) return R.drawable.ic_scan;
        if (key.equals("journal") || key.equals("logs")) return R.drawable.ic_journal;
        if (key.equals("spots") || key.equals("map")) return R.drawable.ic_map;
        if (key.equals("classes") || key.equals("lessons")) return R.drawable.ic_book;
        if (key.equals("tasks") || key.equals("grades")) return R.drawable.ic_check;
        if (key.equals("work") || key.equals("portfolio")) return R.drawable.ic_work;
        if (key.equals("about")) return R.drawable.ic_about;
        if (key.equals("services") || key.equals("service")) return R.drawable.ic_service;
        if (key.equals("contact")) return R.drawable.ic_contact;
        if (key.equals("links")) return R.drawable.ic_link;
        return R.drawable.ic_grid;
    }

    private void previewPhotoRow(LinearLayout parent, int resourceId, String title, String detail, String value,
                                 int bg, int titleColor, int detailColor, int valueColor) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(8, 8, 10, 8);
        row.setBackground(shape(bg, 13));
        ImageView photo = createPreviewImage(resourceId, 62, 10);
        row.addView(photo, new LinearLayout.LayoutParams(66, 62));
        LinearLayout textStack = new LinearLayout(this);
        textStack.setOrientation(LinearLayout.VERTICAL);
        textStack.setPadding(10, 0, 4, 0);
        textStack.addView(previewText(title, 11, titleColor, true));
        TextView sub = previewText(detail, 9, detailColor, false);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 3;
        textStack.addView(sub, sp);
        row.addView(textStack, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(previewText(value, 10, valueColor, true));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = 7;
        parent.addView(row, rp);
    }

    private void addLegendRow(LinearLayout parent, int color, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        View dot = new View(this);
        dot.setBackground(shape(color, 20));
        row.addView(dot, new LinearLayout.LayoutParams(8, 8));
        TextView name = previewText(label, 9, Color.rgb(220, 236, 228), false);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, -2, 1);
        nameParams.leftMargin = 7;
        row.addView(name, nameParams);
        row.addView(previewText(value, 9, Color.WHITE, true));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 5;
        parent.addView(row, p);
    }

    private class TrendLineView extends View {
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        TrendLineView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float[] values = {0.70f, 0.58f, 0.64f, 0.39f, 0.48f, 0.26f, 0.34f, 0.12f};
            float width = getWidth();
            float height = getHeight();
            Path line = new Path();
            for (int i = 0; i < values.length; i++) {
                float x = 3 + (width - 6) * i / (values.length - 1f);
                float y = 4 + (height - 8) * values[i];
                if (i == 0) line.moveTo(x, y); else line.lineTo(x, y);
            }
            Path fill = new Path(line);
            fill.lineTo(width - 3, height - 2);
            fill.lineTo(3, height - 2);
            fill.close();
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(Color.argb(42, 89, 204, 255));
            canvas.drawPath(fill, fillPaint);
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(3f);
            linePaint.setStrokeCap(Paint.Cap.ROUND);
            linePaint.setStrokeJoin(Paint.Join.ROUND);
            linePaint.setColor(Color.rgb(100, 211, 255));
            canvas.drawPath(line, linePaint);
        }
    }

    private class RingChartView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        RingChartView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float pad = 8;
            float size = Math.min(getWidth(), getHeight()) - pad * 2;
            RectF oval = new RectF((getWidth()-size)/2f, (getHeight()-size)/2f,
                (getWidth()+size)/2f, (getHeight()+size)/2f);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(16);
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setColor(Color.rgb(42, 67, 58));
            canvas.drawArc(oval, 0, 360, false, paint);
            int[] colors = {Color.rgb(57,205,148), Color.rgb(44,148,255), Color.rgb(255,177,64), Color.rgb(224,98,101)};
            float[] sweeps = {162, 108, 54, 36};
            float start = -90;
            for (int i=0;i<sweeps.length;i++) {
                paint.setColor(colors[i]);
                canvas.drawArc(oval, start, sweeps[i]-3, false, paint);
                start += sweeps[i];
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(13);
            paint.setTypeface(Typeface.DEFAULT_BOLD);
            canvas.drawText("₱42.6k", getWidth()/2f, getHeight()/2f+4, paint);
        }
    }

    private void renderSample(LinearLayout screen, String template) {
        if ("Online Store".equals(template)) {
            renderStore(screen);
        } else if ("Restaurant Ordering".equals(template)) {
            renderRestaurant(screen);
        } else if ("Booking & Appointment".equals(template)) {
            renderBooking(screen);
        } else if ("Business Manager".equals(template)) {
            renderBusiness(screen);
        } else if ("Expense Tracker".equals(template)) {
            renderExpenses(screen);
        } else if ("Inventory Manager".equals(template)) {
            renderInventory(screen);
        } else if ("Fishing Logbook".equals(template)) {
            renderFishing(screen);
        } else if ("School Manager".equals(template)) {
            renderSchool(screen);
        } else if ("Personal Portfolio".equals(template)) {
            renderPortfolio(screen);
        } else if ("Service Business".equals(template)) {
            renderServices(screen);
        } else if ("Business Card".equals(template)) {
            renderBusinessCard(screen);
        } else {
            renderCalculator(screen);
        }
    }

    private void renderStore(LinearLayout s) {
        s.setBackground(shape(Color.rgb(248, 246, 240), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "MUSE  /  OBJECTS", "♡   BAG (2)", Color.rgb(31, 40, 38), Color.rgb(31, 40, 38));
        addPreviewImage(s, R.drawable.photo_store, 126, 15);
        TextView eyebrow = previewText("CURATED EVERYDAY ESSENTIALS", 8, Color.rgb(147, 113, 79), true);
        s.addView(eyebrow);
        TextView title = previewText("Find your\nnext favorite.", 27, Color.rgb(31, 40, 38), true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = 5;
        s.addView(title, tp);
        LinearLayout hero = previewPanel(s, Color.rgb(224, 230, 216), 13, 15);
        hero.setBackground(gradient(Color.rgb(219, 229, 211), Color.rgb(241, 220, 199), 15));
        hero.addView(previewText("NEW SEASON  /  2026", 8, Color.rgb(66, 82, 65), true));
        hero.addView(previewText("Designed for\neveryday living.", 16, Color.rgb(35, 53, 42), true));
        previewAction(hero, "EXPLORE COLLECTION  →", Color.rgb(36, 57, 44), Color.WHITE);
        previewPillRow(s, new String[]{"All", "Bags", "Home", "Style"}, Color.rgb(232, 230, 222), Color.rgb(46, 63, 51));
        previewSection(s, "Trending now", Color.rgb(31, 40, 38));
        LinearLayout products = new LinearLayout(this);
        products.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.topMargin = 8;
        s.addView(products, pp);
        previewPhotoProductTile(products, R.drawable.photo_store_bag, "City leather tote", "₱1,250", Color.rgb(46, 63, 51), Color.rgb(166, 100, 64));
        previewPhotoProductTile(products, R.drawable.photo_store_bottle, "Minimal bottle", "₱390", Color.rgb(46, 63, 51), Color.rgb(166, 100, 64));
        previewBottomBar(s, new String[]{"Home", "Explore", "Saved", "Account"}, Color.rgb(238, 236, 230), Color.rgb(41, 65, 48), 0);
    }

    private void renderRestaurant(LinearLayout s) {
        s.setBackground(shape(Color.rgb(255, 248, 239), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "SAVOR  ✦  KITCHEN", "⌕   ♡", Color.rgb(75, 43, 28), Color.rgb(75, 43, 28));
        TextView welcome = previewText("Good afternoon, Jamie", 10, Color.rgb(145, 112, 91), false);
        s.addView(welcome);
        TextView h = previewText("What sounds\ndelicious today?", 24, Color.rgb(70, 40, 27), true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = 4;
        s.addView(h, hp);
        LinearLayout hero = previewPanel(s, Color.rgb(179, 75, 41), 14, 17);
        hero.setBackground(gradient(Color.rgb(184, 77, 42), Color.rgb(226, 139, 75), 17));
        TextView tag = previewText("CHEF'S PICK  ·  TODAY", 8, Color.rgb(255, 228, 202), true);
        hero.addView(tag);
        ImageView dish = createPreviewImage(R.drawable.photo_food, 108, 12);
        LinearLayout.LayoutParams dishParams = new LinearLayout.LayoutParams(-1, 108);
        dishParams.topMargin = 8;
        dishParams.bottomMargin = 9;
        hero.addView(dish, dishParams);
        hero.addView(previewText("Smoky chicken ramen", 16, Color.WHITE, true));
        hero.addView(previewText("Rich broth • made fresh daily", 9, Color.rgb(255, 235, 218), false));
        previewAction(hero, "Order this  ·  ₱189", Color.rgb(255, 245, 231), Color.rgb(104, 51, 31));
        previewSection(s, "Explore menu", Color.rgb(70, 40, 27));
        previewPillRow(s, new String[]{"Rice bowls", "Noodles", "Drinks"}, Color.rgb(246, 231, 215), Color.rgb(151, 73, 42));
        previewSection(s, "Popular choices", Color.rgb(70, 40, 27));
        previewPhotoRow(s, R.drawable.photo_food_menu1, "Crispy chicken bowl", "Best seller  ·  15 min", "₱149", Color.WHITE, Color.rgb(70, 40, 27), Color.rgb(154, 128, 109), Color.rgb(183, 76, 42));
        previewPhotoRow(s, R.drawable.photo_food_menu2, "Chef's special noodles", "Customer favorite  ·  12 min", "₱169", Color.WHITE, Color.rgb(70, 40, 27), Color.rgb(154, 128, 109), Color.rgb(183, 76, 42));
        previewBottomBar(s, new String[]{"Menu", "Offers", "Orders", "Profile"}, Color.rgb(250, 237, 222), Color.rgb(179, 75, 41), 0);
    }

    private void renderBooking(LinearLayout s) {
        s.setBackground(shape(Color.rgb(248, 247, 252), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "ATELIER  /  BEAUTY", "HELP", Color.rgb(67, 49, 92), Color.rgb(125, 98, 157));
        s.addView(previewText("YOUR MOMENT, YOUR TIME", 8, Color.rgb(139, 112, 166), true));
        previewHeading(s, "Book a little\ntime for yourself.", "Choose your service and preferred schedule", Color.rgb(54, 43, 70), Color.rgb(132, 124, 145));
        LinearLayout hero = previewPanel(s, Color.rgb(233, 224, 244), 13, 15);
        ImageView salonPhoto = createPreviewImage(R.drawable.photo_salon, 108, 12);
        LinearLayout.LayoutParams salonParams = new LinearLayout.LayoutParams(-1, 108);
        salonParams.bottomMargin = 10;
        hero.addView(salonPhoto, salonParams);
        hero.addView(previewText("✦  FEATURED SERVICE", 8, Color.rgb(112, 81, 147), true));
        hero.addView(previewText("Signature haircut", 17, Color.rgb(61, 47, 78), true));
        hero.addView(previewText("45 minutes  ·  From ₱350", 10, Color.rgb(123, 108, 140), false));
        previewAction(hero, "Choose this service  →", Color.rgb(103, 76, 137), Color.WHITE);
        previewSection(s, "Select a date", Color.rgb(54, 43, 70));
        LinearLayout dates = new LinearLayout(this);
        dates.setOrientation(LinearLayout.HORIZONTAL);
        String[] days = {"MON\n08", "TUE\n09", "WED\n10", "THU\n11"};
        for (int i = 0; i < days.length; i++) {
            TextView day = previewText(days[i], 9, i == 1 ? Color.WHITE : Color.rgb(77, 62, 94), true);
            day.setGravity(Gravity.CENTER);
            day.setPadding(4, 9, 4, 9);
            day.setBackground(shape(i == 1 ? Color.rgb(103, 76, 137) : Color.rgb(238, 234, 244), 11));
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(0, -2, 1);
            dp.setMargins(2, 0, 2, 0);
            dates.addView(day, dp);
        }
        LinearLayout.LayoutParams datesP = new LinearLayout.LayoutParams(-1, -2);
        datesP.topMargin = 8;
        s.addView(dates, datesP);
        previewSection(s, "Available time", Color.rgb(54, 43, 70));
        previewPillRow(s, new String[]{"9:30 AM", "11:00 AM", "2:30 PM"}, Color.rgb(238, 234, 244), Color.rgb(103, 76, 137));
        previewAction(s, "Continue to booking  →", Color.rgb(103, 76, 137), Color.WHITE);
        previewBottomBar(s, new String[]{"Discover", "Bookings", "Messages", "Me"}, Color.rgb(240, 237, 246), Color.rgb(103, 76, 137), 1);
    }

    private void renderBusiness(LinearLayout s) {
        s.setBackground(shape(Color.rgb(14, 23, 39), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "NORTHSTAR  /  BUSINESS", "•••", Color.WHITE, Color.rgb(139, 164, 197));
        s.addView(previewText("MONDAY, DECEMBER 01", 8, Color.rgb(139, 164, 197), true));
        previewHeading(s, "Good morning, Alex", "Here is your business snapshot.", Color.WHITE, Color.rgb(151, 166, 188));
        LinearLayout revenue = previewPanel(s, Color.rgb(30, 80, 151), 14, 15);
        revenue.setBackground(gradient(Color.rgb(28, 83, 157), Color.rgb(35, 117, 181), 15));
        revenue.addView(previewText("TOTAL REVENUE  ·  THIS MONTH", 8, Color.rgb(214, 231, 255), true));
        revenue.addView(previewText("₱248,560.00", 26, Color.WHITE, true));
        revenue.addView(previewText("↗  12.8%  vs. last month", 9, Color.rgb(202, 247, 224), true));
        TrendLineView trend = new TrendLineView();
        LinearLayout.LayoutParams trendParams = new LinearLayout.LayoutParams(-1, 48);
        trendParams.topMargin = 7;
        revenue.addView(trend, trendParams);
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = 9;
        s.addView(metrics, mp);
        previewStat(metrics, "₱82.4k", "Net profit", Color.rgb(28, 43, 62), Color.rgb(108, 221, 174), Color.rgb(169, 184, 204));
        previewStat(metrics, "1,284", "Orders", Color.rgb(28, 43, 62), Color.WHITE, Color.rgb(169, 184, 204));
        LinearLayout metrics2 = new LinearLayout(this);
        metrics2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams m2p = new LinearLayout.LayoutParams(-1, -2);
        m2p.topMargin = 6;
        s.addView(metrics2, m2p);
        previewStat(metrics2, "356", "Customers", Color.rgb(28, 43, 62), Color.WHITE, Color.rgb(169, 184, 204));
        previewStat(metrics2, "18", "Low stock", Color.rgb(28, 43, 62), Color.rgb(255, 192, 108), Color.rgb(169, 184, 204));
        previewSection(s, "Latest activity", Color.WHITE);
        previewInfoRow(s, "New order #1048", "Today  ·  10:42 AM", "+ ₱1,250", Color.rgb(28, 43, 62), Color.WHITE, Color.rgb(155, 171, 192), Color.rgb(108, 221, 174));
        previewInfoRow(s, "Supplier payment", "Yesterday", "- ₱4,800", Color.rgb(28, 43, 62), Color.WHITE, Color.rgb(155, 171, 192), Color.rgb(255, 192, 108));
        previewBottomBar(s, new String[]{"Overview", "Sales", "Stock", "More"}, Color.rgb(26, 39, 57), Color.rgb(93, 172, 255), 0);
    }

    private void renderExpenses(LinearLayout s) {
        s.setBackground(shape(Color.rgb(12, 29, 26), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "POCKET  /  FINANCE", "◉", Color.rgb(233, 247, 239), Color.rgb(128, 190, 157));
        s.addView(previewText("YOUR FINANCIAL OVERVIEW", 8, Color.rgb(128, 190, 157), true));
        LinearLayout balance = previewPanel(s, Color.rgb(25, 64, 53), 15, 16);
        balance.addView(previewText("TOTAL BALANCE", 8, Color.rgb(177, 218, 195), true));
        balance.addView(previewText(templatePreviewValue("current_balance", "₱42,680.50"), 27, Color.WHITE, true));
        balance.addView(previewText("↗  8.4% this month", 9, Color.rgb(141, 224, 177), true));
        previewPillRow(s, new String[]{"Week", "Month", "Year"}, Color.rgb(29, 54, 47), Color.rgb(117, 205, 159));
        previewSection(s, "Spending breakdown", Color.rgb(235, 246, 239));
        LinearLayout chart = previewPanel(s, Color.rgb(20, 43, 37), 12, 12);
        LinearLayout chartRow = new LinearLayout(this);
        chartRow.setGravity(Gravity.CENTER_VERTICAL);
        RingChartView ring = new RingChartView();
        chartRow.addView(ring, new LinearLayout.LayoutParams(112, 112));
        LinearLayout legend = new LinearLayout(this);
        legend.setOrientation(LinearLayout.VERTICAL);
        legend.setPadding(12, 0, 0, 0);
        addLegendRow(legend, Color.rgb(57, 205, 148), "Food", "45%");
        addLegendRow(legend, Color.rgb(44, 148, 255), "Transport", "30%");
        addLegendRow(legend, Color.rgb(255, 177, 64), "Shopping", "15%");
        addLegendRow(legend, Color.rgb(224, 98, 101), "Others", "10%");
        chartRow.addView(legend, new LinearLayout.LayoutParams(0, -2, 1));
        chart.addView(chartRow, new LinearLayout.LayoutParams(-1, -2));
        previewSection(s, "Recent transactions", Color.rgb(235, 246, 239));
        previewInfoRow(s, "Grocery store", "Food  ·  Today", "- ₱850", Color.rgb(24, 47, 40), Color.WHITE, Color.rgb(153, 182, 166), Color.rgb(255, 164, 139));
        previewInfoRow(s, "Monthly salary", "Income  ·  Nov 30", "+ ₱18,000", Color.rgb(24, 47, 40), Color.WHITE, Color.rgb(153, 182, 166), Color.rgb(112, 223, 164));
        previewBottomBar(s, new String[]{"Home", "Activity", "Budget", "Profile"}, Color.rgb(21, 43, 36), Color.rgb(112, 223, 164), 0);
    }

    private void renderInventory(LinearLayout s) {
        s.setBackground(shape(Color.rgb(244, 246, 249), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "STOCKROOM", "＋  ADD ITEM", Color.rgb(29, 43, 61), Color.rgb(34, 116, 105));
        previewHeading(s, "Inventory", "Manage products, quantities and restocks", Color.rgb(29, 43, 61), Color.rgb(116, 128, 143));
        LinearLayout search = previewPanel(s, Color.WHITE, 10, 11);
        search.addView(previewText("⌕   Search products or SKU", 10, Color.rgb(139, 148, 160), false));
        previewPhotoRow(s, R.drawable.photo_inventory_rice, "Premium rice 25 kg", "SKU 0012  ·  Grocery", "86 pcs",
            Color.WHITE, Color.rgb(29, 43, 61), Color.rgb(129, 139, 152), Color.rgb(34, 116, 105));
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = 9;
        s.addView(metrics, mp);
        previewStat(metrics, "248", "Total items", Color.WHITE, Color.rgb(34, 116, 105), Color.rgb(117, 128, 143));
        previewStat(metrics, templatePreviewValue("restock_alerts", "12"), "Restock alert", Color.rgb(255, 240, 218), Color.rgb(185, 111, 31), Color.rgb(145, 110, 71));
        previewPillRow(s, new String[]{"All stock", "Low stock", "Categories"}, Color.rgb(231, 235, 240), Color.rgb(34, 116, 105));
        previewSection(s, "Stock status", Color.rgb(29, 43, 61));
        previewPhotoRow(s, R.drawable.photo_inventory_oil, "Cooking oil 1 L", "SKU 0028  ·  Reorder soon", "4 pcs",
            Color.rgb(255, 246, 231), Color.rgb(29, 43, 61), Color.rgb(153, 127, 91), Color.rgb(190, 117, 35));
        previewPhotoRow(s, R.drawable.photo_inventory_goods, "Canned goods bundle", "SKU 0041  ·  Warehouse B", "128 pcs",
            Color.WHITE, Color.rgb(29, 43, 61), Color.rgb(129, 139, 152), Color.rgb(34, 116, 105));
        previewBottomBar(s, new String[]{"Overview", "Products", "Scan", "Reports"}, Color.rgb(255, 255, 255), Color.rgb(34, 116, 105), 1);
    }

    private void renderFishing(LinearLayout s) {
        s.setBackground(shape(Color.rgb(7, 31, 39), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "TIDELINE  /  FISHING", "⌖  MAP", Color.rgb(226, 246, 245), Color.rgb(91, 205, 194));
        LinearLayout hero = previewPanel(s, Color.rgb(15, 75, 82), 14, 16);
        hero.setBackground(gradient(Color.rgb(11, 75, 83), Color.rgb(24, 116, 112), 16));
        hero.addView(previewText("YOUR OUTDOOR JOURNAL", 8, Color.rgb(166, 225, 215), true));
        ImageView riverPhoto = createPreviewImage(R.drawable.photo_river, 112, 12);
        LinearLayout.LayoutParams riverParams = new LinearLayout.LayoutParams(-1, 112);
        riverParams.topMargin = 7;
        riverParams.bottomMargin = 9;
        hero.addView(riverPhoto, riverParams);
        hero.addView(previewText("Every trip tells\na story.", 23, Color.WHITE, true));
        hero.addView(previewText("Save your catches, spots and memories.", 9, Color.rgb(199, 235, 226), false));
        previewAction(hero, "＋  Log a fishing trip", Color.rgb(207, 244, 229), Color.rgb(13, 73, 70));
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = 8;
        s.addView(metrics, mp);
        previewStat(metrics, "24", "Trips logged", Color.rgb(17, 51, 59), Color.rgb(104, 220, 202), Color.rgb(162, 192, 194));
        previewStat(metrics, "68", "Total catches", Color.rgb(17, 51, 59), Color.WHITE, Color.rgb(162, 192, 194));
        previewSection(s, "Recent fishing spots", Color.WHITE);
        previewInfoRow(s, "Ilaya River", "Freshwater  ·  Today, 6:20 AM", "4 catches", Color.rgb(17, 51, 59), Color.WHITE, Color.rgb(146, 185, 187), Color.rgb(104, 220, 202));
        previewInfoRow(s, "Burgos River", "Freshwater  ·  Nov 28", "2 catches", Color.rgb(17, 51, 59), Color.WHITE, Color.rgb(146, 185, 187), Color.rgb(104, 220, 202));
        previewSection(s, "Latest catch", Color.WHITE);
        previewPhotoRow(s, R.drawable.photo_river, "Ilaya River", "Recent fishing spot  ·  Saved today", "MAP",
            Color.rgb(17, 51, 59), Color.WHITE, Color.rgb(151, 191, 191), Color.rgb(104, 220, 202));
        previewBottomBar(s, new String[]{"Journal", "Spots", "Stats", "Profile"}, Color.rgb(16, 48, 56), Color.rgb(104, 220, 202), 0);
    }

    private void renderSchool(LinearLayout s) {
        s.setBackground(shape(Color.rgb(247, 245, 255), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "CAMPUS  /  LEARN", "☰", Color.rgb(52, 42, 96), Color.rgb(104, 83, 174));
        LinearLayout hero = previewPanel(s, Color.rgb(79, 62, 145), 14, 16);
        hero.setBackground(gradient(Color.rgb(75, 60, 143), Color.rgb(119, 92, 184), 16));
        hero.addView(previewText("MONDAY  ·  DECEMBER 01", 8, Color.rgb(221, 215, 255), true));
        ImageView studentPhoto = createPreviewImage(R.drawable.photo_school, 100, 12);
        LinearLayout.LayoutParams studentPhotoParams = new LinearLayout.LayoutParams(-1, 100);
        studentPhotoParams.topMargin = 8;
        studentPhotoParams.bottomMargin = 8;
        hero.addView(studentPhoto, studentPhotoParams);
        hero.addView(previewText("Welcome back,\nTaylor! ✦", 23, Color.WHITE, true));
        hero.addView(previewText("Ready for a great week of learning?", 9, Color.rgb(228, 222, 255), false));
        LinearLayout metrics = new LinearLayout(this);
        metrics.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = 9;
        s.addView(metrics, mp);
        previewStat(metrics, "05", "Classes today", Color.WHITE, Color.rgb(92, 69, 164), Color.rgb(124, 117, 145));
        previewStat(metrics, "02", "Assignments", Color.WHITE, Color.rgb(217, 132, 65), Color.rgb(124, 117, 145));
        previewSection(s, "Today's schedule", Color.rgb(52, 42, 96));
        previewInfoRow(s, "Mathematics", "Room 204  ·  8:00–9:00 AM", "08:00", Color.WHITE, Color.rgb(52, 42, 96), Color.rgb(133, 125, 155), Color.rgb(92, 69, 164));
        previewInfoRow(s, "Science", "Laboratory  ·  9:30–10:30 AM", "09:30", Color.WHITE, Color.rgb(52, 42, 96), Color.rgb(133, 125, 155), Color.rgb(92, 69, 164));
        previewInfoRow(s, "English", "Room 112  ·  11:00 AM", "11:00", Color.WHITE, Color.rgb(52, 42, 96), Color.rgb(133, 125, 155), Color.rgb(92, 69, 164));
        previewSection(s, "Campus notice", Color.rgb(52, 42, 96));
        previewPanel(s, Color.rgb(239, 234, 252), 11, 12).addView(previewText("Library study area closes at 5:00 PM today.", 10, Color.rgb(84, 68, 125), true));
        previewBottomBar(s, new String[]{"Home", "Classes", "Tasks", "Profile"}, Color.WHITE, Color.rgb(92, 69, 164), 0);
    }

    private void renderPortfolio(LinearLayout s) {
        s.setBackground(shape(Color.rgb(239, 235, 226), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "ALEX MORGAN  /  DESIGN", "MENU", Color.rgb(35, 36, 33), Color.rgb(128, 101, 71));
        TextView eyebrow = previewText("INDEPENDENT DESIGNER  ·  MANILA", 8, Color.rgb(137, 103, 74), true);
        s.addView(eyebrow);
        TextView title = previewText("I make ideas\nfeel impossible\nto ignore.", 28, Color.rgb(31, 34, 30), true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = 7;
        s.addView(title, tp);
        LinearLayout art = previewPanel(s, Color.rgb(189, 198, 175), 0, 12);
        ImageView portfolioPhoto = createPreviewImage(R.drawable.photo_portfolio, 146, 12);
        art.addView(portfolioPhoto, new LinearLayout.LayoutParams(-1, 146));
        s.addView(previewText("Brand systems  /  Digital products  /  Art direction", 9, Color.rgb(90, 91, 79), false));
        previewSection(s, "Selected work  —  2026", Color.rgb(31, 34, 30));
        previewInfoRow(s, "01  /  Northstar identity", "Brand strategy & visual system", "↗", Color.rgb(255, 253, 247), Color.rgb(31, 34, 30), Color.rgb(125, 119, 104), Color.rgb(137, 103, 74));
        previewInfoRow(s, "02  /  Forma mobile", "Product design & prototype", "↗", Color.rgb(255, 253, 247), Color.rgb(31, 34, 30), Color.rgb(125, 119, 104), Color.rgb(137, 103, 74));
        previewAction(s, "LET'S WORK TOGETHER  ↗", Color.rgb(37, 45, 36), Color.WHITE);
        previewBottomBar(s, new String[]{"Work", "About", "Notes", "Contact"}, Color.rgb(229, 224, 213), Color.rgb(48, 60, 45), 0);
    }

    private void renderServices(LinearLayout s) {
        s.setBackground(shape(Color.rgb(247, 248, 250), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "ATELIER  /  SERVICE CO.", "☎  CALL", Color.rgb(31, 42, 55), Color.rgb(227, 111, 52));
        LinearLayout hero = previewPanel(s, Color.rgb(30, 43, 58), 14, 16);
        hero.setBackground(gradient(Color.rgb(28, 43, 59), Color.rgb(57, 73, 86), 16));
        ImageView servicePhoto = createPreviewImage(R.drawable.photo_service, 104, 12);
        LinearLayout.LayoutParams servicePhotoParams = new LinearLayout.LayoutParams(-1, 104);
        servicePhotoParams.bottomMargin = 9;
        hero.addView(servicePhoto, servicePhotoParams);
        hero.addView(previewText("BEAUTY & WELLNESS SERVICES", 8, Color.rgb(255, 184, 132), true));
        hero.addView(previewText("Feel your best.\nMake time for you.", 23, Color.WHITE, true));
        hero.addView(previewText("Trusted local professionals for beauty and wellness.", 9, Color.rgb(202, 212, 221), false));
        previewAction(hero, "Request a service  →", Color.rgb(230, 111, 51), Color.WHITE);
        LinearLayout trust = new LinearLayout(this);
        trust.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trp = new LinearLayout.LayoutParams(-1, -2);
        trp.topMargin = 10;
        s.addView(trust, trp);
        previewStat(trust, "4.9★", "Client rating", Color.WHITE, Color.rgb(218, 104, 47), Color.rgb(124, 134, 145));
        previewStat(trust, "1.2k+", "Jobs completed", Color.WHITE, Color.rgb(31, 42, 55), Color.rgb(124, 134, 145));
        previewSection(s, "Our services", Color.rgb(31, 42, 55));
        previewInfoRow(s, "Signature haircut", "Styling  ·  Consultation", "From ₱350", Color.WHITE, Color.rgb(31, 42, 55), Color.rgb(128, 139, 151), Color.rgb(218, 104, 47));
        previewInfoRow(s, "Relaxing massage", "Wellness  ·  60 minutes", "From ₱650", Color.WHITE, Color.rgb(31, 42, 55), Color.rgb(128, 139, 151), Color.rgb(218, 104, 47));
        previewInfoRow(s, "Glow facial", "Skin care  ·  Treatment", "From ₱550", Color.WHITE, Color.rgb(31, 42, 55), Color.rgb(128, 139, 151), Color.rgb(218, 104, 47));
        previewBottomBar(s, new String[]{"Home", "Services", "Bookings", "Contact"}, Color.WHITE, Color.rgb(218, 104, 47), 0);
    }

    private void renderBusinessCard(LinearLayout s) {
        s.setBackground(shape(Color.rgb(19, 22, 27), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "PERSONAL  /  PROFILE", "•••", Color.rgb(230, 218, 184), Color.rgb(190, 170, 120));
        LinearLayout card = previewPanel(s, Color.rgb(34, 39, 46), 15, 17);
        card.setBackground(gradient(Color.rgb(45, 50, 57), Color.rgb(24, 30, 35), 17));
        ImageView avatar = new ImageView(this);
        avatar.setImageResource(R.drawable.logo_markim);
        avatar.setScaleType(ImageView.ScaleType.FIT_CENTER);
        avatar.setBackground(shape(Color.rgb(13, 37, 67), 40));
        LinearLayout.LayoutParams avp = new LinearLayout.LayoutParams(74, 74);
        avp.bottomMargin = 13;
        card.addView(avatar, avp);
        card.addView(previewText("JORDAN MILLER", 20, Color.rgb(244, 237, 218), true));
        card.addView(previewText("Founder  ·  Creative Consultant", 10, Color.rgb(188, 181, 164), false));
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(83, 79, 68));
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, 1);
        vp.topMargin = 14;
        vp.bottomMargin = 12;
        card.addView(divider, vp);
        card.addView(previewText("Crafting meaningful brands and digital experiences.", 11, Color.rgb(222, 216, 200), false));
        previewAction(card, "SAVE CONTACT  ↓", Color.rgb(205, 185, 137), Color.rgb(35, 37, 37));
        previewSection(s, "CONNECT", Color.rgb(236, 224, 190));
        previewInfoRow(s, "Email", "hello@example.com", "↗", Color.rgb(34, 39, 46), Color.WHITE, Color.rgb(161, 161, 151), Color.rgb(205, 185, 137));
        previewInfoRow(s, "Website", "jordanmiller.example", "↗", Color.rgb(34, 39, 46), Color.WHITE, Color.rgb(161, 161, 151), Color.rgb(205, 185, 137));
        previewBottomBar(s, new String[]{"Profile", "Links", "Contact"}, Color.rgb(34, 39, 46), Color.rgb(205, 185, 137), 0);
    }

    private void renderCalculator(LinearLayout s) {
        s.setBackground(shape(Color.rgb(17, 21, 29), 18));
        s.setPadding(13, 12, 13, 13);
        previewTopBar(s, "CALC  /  PRO", "◷  HISTORY", Color.rgb(220, 228, 240), Color.rgb(113, 153, 221));
        TextView mode = previewText("STANDARD CALCULATOR", 8, Color.rgb(124, 147, 181), true);
        s.addView(mode);
        LinearLayout display = previewPanel(s, Color.rgb(25, 32, 44), 15, 15);
        display.addView(previewText("1,284 × 24", 11, Color.rgb(131, 149, 176), false));
        TextView result = previewText("30,816", 34, Color.WHITE, true);
        calculatorLiveDisplay = result;
        calculatorExpression = "";
        result.setGravity(Gravity.RIGHT);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
        rp.topMargin = 7;
        display.addView(result, rp);
        String[][] keys = {{"AC", "±", "%", "÷"}, {"7", "8", "9", "×"}, {"4", "5", "6", "−"}, {"1", "2", "3", "+"}, {"⌫", "0", ".", "="}};
        for (int r = 0; r < keys.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lineP = new LinearLayout.LayoutParams(-1, -2);
            lineP.topMargin = 7;
            s.addView(line, lineP);
            for (int c = 0; c < keys[r].length; c++) {
                String key = keys[r][c];
                boolean operator = c == 3 || "=".equals(key);
                boolean utility = r == 0;
                int bg = operator ? Color.rgb(48, 111, 204) : (utility ? Color.rgb(44, 54, 70) : Color.rgb(31, 39, 53));
                int fg = operator || utility ? Color.WHITE : Color.rgb(226, 233, 244);
                TextView cell = previewText(key, 16, fg, true);
                cell.setGravity(Gravity.CENTER);
                cell.setBackground(shape(bg, 12));
                cell.setOnClickListener(v -> onCalculatorKey(key));
                LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(0, 49, 1);
                kp.setMargins(3, 0, 3, 0);
                line.addView(cell, kp);
            }
        }
        TextView hint = previewText("History    •    Scientific    •    Converter", 9, Color.rgb(123, 143, 170), false);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = 15;
        s.addView(hint, hp);
    }

    private void createProject(String template) {
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Enter project name");
        input.setText(template + " Project");
        new AlertDialog.Builder(this)
            .setTitle("New " + template)
            .setMessage("Give your project a name.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (dialog, which) -> {
                String name = input.getText().toString().trim();
                if (name.isEmpty()) name = template + " Project";
                try {
                    JSONArray list = new JSONArray(prefs.getString("projects", "[]"));
                    JSONObject obj = new JSONObject();
                    obj.put("id", String.valueOf(System.currentTimeMillis()));
                    obj.put("name", name);
                    obj.put("template", template);
                    obj.put("created", System.currentTimeMillis());
                    seedTemplateStructure(obj, template);
                    list.put(obj);
                    prefs.edit().putString("projects", list.toString()).apply();
                    Toast.makeText(this, "Project saved on this device", Toast.LENGTH_SHORT).show();
                    showProjects();
                } catch (JSONException e) {
                    Toast.makeText(this, "Could not save project", Toast.LENGTH_LONG).show();
                }
            }).show();
    }

    private void seedTemplateStructure(JSONObject project, String template) throws JSONException {
        String[] screenNames;
        String[][] blocks;
        if ("Online Store".equals(template)) {
            screenNames = new String[]{"Home", "Shop", "Product Details", "Cart", "Account"};
            blocks = new String[][]{{"Banner|Find your next favorite.|Discover our latest collection.", "Image|Featured collection|Choose a product photo from Gallery.", "Card|Trending products|Show your best-selling products here.", "Button|Shop now|Browse the collection."}, {"Text|Shop by category|Organize products into easy-to-browse categories.", "Card|Product listing|Add product names, prices and descriptions."}, {"Image|Product photo|Add a clear product image.", "Text|Product details|Describe materials, sizes and features.", "Button|Add to cart|Select an action for this button."}, {"Text|Your cart|Review selected products before checkout.", "Button|Continue to checkout|Connect your checkout flow."}, {"Text|My account|Customer profile and order history."}};
        } else if ("Restaurant Ordering".equals(template)) {
            screenNames = new String[]{"Menu", "Food Details", "My Order", "Contact"};
            blocks = new String[][]{{"Banner|Welcome to our kitchen|Fresh meals made daily.", "Image|Chef's special|Add a photo of today's featured meal.", "Card|Popular dishes|List your meals and prices.", "Button|View menu|Browse the food menu."}, {"Image|Dish photo|Add a food photo.", "Text|Dish description|Ingredients and serving details.", "Button|Add to order|Add this dish to an order."}, {"Text|Your order|Review selected food items.", "Button|Place order|Continue to order confirmation."}, {"Text|Visit us|Add address, opening hours and contact details.", "Button|Call restaurant|Set the restaurant phone number."}};
        } else if ("Booking & Appointment".equals(template)) {
            screenNames = new String[]{"Services", "Book a Slot", "My Bookings", "Profile"};
            blocks = new String[][]{{"Banner|Book your next appointment|Choose a service and a time that works for you.", "Image|Featured service|Add a photo of your service.", "Card|Our services|Describe available services and prices.", "Button|Book now|Continue to the booking page."}, {"Text|Choose a date|Add your booking instructions.", "Card|Available time slots|List your available schedules.", "Button|Confirm booking|Connect your booking action."}, {"Text|Upcoming bookings|Show booking status and details.", "Card|Booking history|Keep past appointments here."}, {"Text|Your profile|Add customer information.", "Button|Contact support|Add your contact destination."}};
        } else if ("Business Manager".equals(template)) {
            screenNames = new String[]{"Overview", "Sales", "Inventory", "Customers", "Reports"};
            blocks = new String[][]{{"Banner|Business overview|Your daily operations at a glance.", "Card|Revenue summary|Add your sales summary.", "Card|Recent activity|Track important business updates."}, {"Text|Sales records|Record transactions and payments.", "Button|Add sale|Create a sales entry."}, {"Card|Stock levels|Track product quantities and restocking.", "Button|Add inventory item|Create a stock item."}, {"Text|Customer directory|Store customer names and contact details."}, {"Card|Business reports|Review performance and trends."}};
        } else if ("Expense Tracker".equals(template)) {
            screenNames = new String[]{"Overview", "Transactions", "Budgets", "Reports"};
            blocks = new String[][]{{"Banner|Your money at a glance|Track income, spending and savings.", "Card|Current balance|Add your starting balance.", "Card|Spending breakdown|Group expenses by category."}, {"Text|Recent transactions|Record income and expenses.", "Button|Add transaction|Create a transaction."}, {"Card|Monthly budgets|Set limits for spending categories."}, {"Card|Expense reports|Review monthly spending."}};
        } else if ("Inventory Manager".equals(template)) {
            screenNames = new String[]{"Stock Overview", "Products", "Restock", "Suppliers"};
            blocks = new String[][]{{"Banner|Inventory overview|Monitor stock and low-stock alerts.", "Card|Total items|Add your current stock summary.", "Card|Restock alerts|Track products that need replenishment."}, {"Image|Product image|Add a product photo.", "Text|Product details|Name, SKU, quantity and price."}, {"Text|Restock list|List products that need restocking.", "Button|Record restock|Add incoming stock."}, {"Text|Supplier directory|Store supplier contact information."}};
        } else if ("Fishing Logbook".equals(template)) {
            screenNames = new String[]{"Fishing Log", "New Catch", "Spots", "Statistics"};
            blocks = new String[][]{{"Banner|Fishing journal|Keep a record of every trip.", "Card|Recent catches|Review your latest fishing records."}, {"Image|Catch photo|Add a photo of your catch.", "Text|Catch details|Species, weight, bait and date.", "Button|Save catch|Save this fishing entry."}, {"Image|Fishing spot|Add a location photo.", "Text|Spot notes|Record conditions and location notes."}, {"Card|Trip statistics|Review catch totals and trip history."}};
        } else if ("School Manager".equals(template)) {
            screenNames = new String[]{"Dashboard", "Students", "Classes", "Attendance", "Announcements"};
            blocks = new String[][]{{"Banner|School dashboard|Manage classes and student records.", "Card|Enrollment summary|Add current enrollment figures.", "Card|Today's attendance|Review attendance updates."}, {"Text|Student directory|Manage student profiles."}, {"Card|Class list|Organize sections and subjects."}, {"Text|Attendance records|Track daily attendance."}, {"Text|School announcements|Share notices with students and parents."}};
        } else if ("Personal Portfolio".equals(template)) {
            screenNames = new String[]{"Home", "About Me", "Projects", "Contact"};
            blocks = new String[][]{{"Image|Profile / hero photo|Add a portrait or cover image.", "Banner|Hello, I'm [Your Name]|Introduce yourself and your work.", "Button|View my work|Go to your projects."}, {"Text|About me|Write your background and interests."}, {"Image|Project preview|Add a screenshot or project photo.", "Card|Featured projects|Describe your best work."}, {"Text|Get in touch|Add your email and contact details.", "Button|Contact me|Set an email or website action."}};
        } else if ("Service Business".equals(template)) {
            screenNames = new String[]{"Services", "Service Details", "Book Service", "Contact"};
            blocks = new String[][]{{"Banner|Professional services|Describe what your business offers.", "Image|Service photo|Add a photo of your work.", "Card|Our services|List service options and prices."}, {"Image|Work gallery|Add a service photo.", "Text|Service description|Explain what's included."}, {"Text|Request a service|Add booking instructions.", "Button|Send request|Set your booking destination."}, {"Text|Business contact|Add address, hours and phone.", "Button|Call now|Set your business phone number."}};
        } else if ("Business Card".equals(template)) {
            screenNames = new String[]{"Profile", "Services", "Contact"};
            blocks = new String[][]{{"Image|Profile photo or logo|Add your portrait or business logo.", "Banner|Your Name / Business|Add a short professional introduction.", "Text|Professional title|Describe your role or business."}, {"Card|What I offer|List your main services."}, {"Button|Call me|Set your phone number.", "Button|Visit website|Set your website URL."}};
        } else if ("Simple Calculator".equals(template)) {
            screenNames = new String[]{"Calculator"};
            blocks = new String[][]{{"Text|0|Calculator display. Use the keypad in the live preview."}};
        } else {
            screenNames = new String[]{"Home", "About", "Contact"};
            blocks = new String[][]{{"Banner|Welcome|Introduce your app.", "Text|Overview|Describe what this app does."}, {"Text|About|Add background information."}, {"Text|Contact|Add contact details."}};
        }
        JSONArray screens = new JSONArray();
        String[] ids = new String[screenNames.length];
        for (int i = 0; i < screenNames.length; i++) {
            ids[i] = "screen_" + project.optString("id") + "_" + i;
            JSONObject screen = new JSONObject();
            screen.put("screenId", ids[i]); screen.put("name", screenNames[i]);
            screen.put("inNavigation", true); screen.put("enabled", true); screens.put(screen);
        }
        JSONArray sections = new JSONArray();
        for (int pageIndex = 0; pageIndex < blocks.length; pageIndex++) {
            for (String definition : blocks[pageIndex]) {
                String[] parts = definition.split("\\|", 3);
                JSONObject section = new JSONObject();
                section.put("componentType", parts[0]); section.put("title", parts[1]);
                section.put("content", parts.length > 2 ? parts[2] : "");
                section.put("screenId", ids[pageIndex]); section.put("enabled", true);
                section.put("textSize", 16); section.put("textColor", "#202938");
                section.put("backgroundColor", "#FFFFFF"); section.put("cornerRadius", 14);
                section.put("padding", 14); section.put("alignment", "Left");
                section.put("buttonAction", "None"); section.put("buttonTarget", "");
                sections.put(section);
            }
        }
        project.put("appScreens", screens);
        project.put("appSections", sections);
    }

    private void showProjects() {
        page("My projects", "Open and customize projects saved on this device.");
        card("Backup projects", "Export all your saved projects into one JSON backup file.", "Export backup", this::exportProjectsBackup);
        card("Restore projects", "Import a previous backup. Restoring replaces the projects currently on this device.", "Choose backup", this::chooseProjectsBackup);
        try {
            JSONArray list = new JSONArray(prefs.getString("projects", "[]"));
            if (list.length() == 0) {
                card("No projects yet", "Choose a template to create your first project.", "Browse templates", this::showTemplates);
                return;
            }
            for (int i = list.length() - 1; i >= 0; i--) {
                JSONObject obj = list.getJSONObject(i);
                String projectName = obj.optString("name", "Untitled Project");
                String projectId = obj.optString("id", String.valueOf(obj.optLong("created", i)));
                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setPadding(16, 15, 16, 15);
                box.setBackground(shape(PANEL, 18));
                box.addView(text(projectName, 18, WHITE, true));
                TextView details = text("Template: " + obj.optString("template", "Unknown") + "  •  " + (obj.has("appName") ? "Customized" : "Not customized yet"), 12, MUTED, false);
                LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
                dp.topMargin = 6;
                box.addView(details, dp);
                Button edit = button("Customize app  →", () -> showCustomizer(projectId));
                LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, -2);
                ep.topMargin = 12;
                box.addView(edit, ep);
                Button delete = button("Delete project", () -> deleteProject(projectName));
                delete.setBackground(shape(Color.rgb(75, 43, 52), 14));
                LinearLayout.LayoutParams delp = new LinearLayout.LayoutParams(-1, -2);
                delp.topMargin = 7;
                box.addView(delete, delp);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
                bp.bottomMargin = 12;
                content.addView(box, bp);
            }
        } catch (JSONException e) {
            card("Project data unavailable", "Local project data could not be read.", null, null);
        }
    }

    private JSONObject findProject(String projectId) {
        try {
            JSONArray list = new JSONArray(prefs.getString("projects", "[]"));
            for (int i = 0; i < list.length(); i++) {
                JSONObject obj = list.getJSONObject(i);
                String id = obj.optString("id", String.valueOf(obj.optLong("created", i)));
                if (projectId.equals(id)) return obj;
            }
        } catch (JSONException ignored) { }
        return null;
    }

    private void showCustomizer(String projectId) {
        JSONObject project = findProject(projectId);
        if (project == null) {
            Toast.makeText(this, "Project not found", Toast.LENGTH_SHORT).show();
            showProjects();
            return;
        }
        activeProjectId = projectId;
        editorTemplate = project.optString("template", "");
        templatePreviewValues = project.optJSONObject("templatePreviewValues");
        if (templatePreviewValues == null) templatePreviewValues = new JSONObject();
        calculatorExpression = "";
        customizePrimary = project.optString("primaryColor", "#2D7DF5");
        customizeLogoUri = project.optString("logoUri", "");
        customizeHeroUri = project.optString("heroUri", "");
        page("Visual App Customizer", "Customize the identity and appearance of your app.");

        sectionLabel("APP IDENTITY");
        customizeName = new EditText(this);
        customizeName.setSingleLine(true);
        customizeName.setTextColor(WHITE);
        customizeName.setHintTextColor(MUTED);
        customizeName.setHint("App name");
        customizeName.setText(project.optString("appName", project.optString("name", "My App")));
        customizeName.setPadding(14, 12, 14, 12);
        customizeName.setBackground(shape(PANEL, 12));
        content.addView(customizeName, new LinearLayout.LayoutParams(-1, 54));

        customizeTagline = new EditText(this);
        customizeTagline.setSingleLine(false);
        customizeTagline.setTextColor(WHITE);
        customizeTagline.setHintTextColor(MUTED);
        customizeTagline.setHint("Short app description or tagline");
        customizeTagline.setText(project.optString("tagline", "Your app, your identity."));
        customizeTagline.setPadding(14, 12, 14, 12);
        customizeTagline.setBackground(shape(PANEL, 12));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
        tp.topMargin = 10;
        content.addView(customizeTagline, tp);

        sectionLabel("BRAND COLOR");
        LinearLayout swatches = new LinearLayout(this);
        swatches.setOrientation(LinearLayout.HORIZONTAL);
        String[] colors = {"#2D7DF5", "#7856D8", "#149B75", "#E47735", "#D94B63", "#111827"};
        for (String color : colors) {
            Button swatch = new Button(this);
            swatch.setText(" ");
            swatch.setBackground(shape(Color.parseColor(color), 18));
            swatch.setMinWidth(0);
            swatch.setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, 48, 1);
            cp.setMargins(3, 0, 3, 0);
            swatches.addView(swatch, cp);
            swatch.setOnClickListener(v -> {
                customizePrimary = color;
                updateCustomizerPreview();
            });
        }
        content.addView(swatches);

        sectionLabel("APP IMAGES");
        Button logoPick = button("Choose app logo / icon image", () -> pickCustomizerImage("logoUri"));
        content.addView(logoPick, new LinearLayout.LayoutParams(-1, -2));
        Button heroPick = button("Choose cover / banner image", () -> pickCustomizerImage("heroUri"));
        LinearLayout.LayoutParams hbp = new LinearLayout.LayoutParams(-1, -2);
        hbp.topMargin = 8;
        content.addView(heroPick, hbp);

        loadEditorStructure(project);

        sectionLabel("APP SCREENS");
        TextView screenHint = text("Add, rename, reorder, or remove the screens in your app.", 12, MUTED, false);
        content.addView(screenHint);
        editorScreenList = new LinearLayout(this);
        editorScreenList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams screenListParams = new LinearLayout.LayoutParams(-1, -2);
        screenListParams.topMargin = 8;
        content.addView(editorScreenList, screenListParams);
        Button addScreen = button("+ Add Screen", () -> showEditorItemDialog(true, -1));
        LinearLayout.LayoutParams addScreenParams = new LinearLayout.LayoutParams(-1, -2);
        addScreenParams.topMargin = 8;
        content.addView(addScreen, addScreenParams);
        Button navigationSettings = button("Configure Navigation", this::showNavigationSettings);
        LinearLayout.LayoutParams navigationParams = new LinearLayout.LayoutParams(-1, -2);
        navigationParams.topMargin = 8;
        content.addView(navigationSettings, navigationParams);
        renderEditorItems(true);

        sectionLabel("PAGE EDITOR · SELECT A PAGE");
        TextView pageEditorHint = text("Choose a page to edit its own content and preview.", 12, MUTED, false);
        content.addView(pageEditorHint);
        pageSelectorList = new LinearLayout(this);
        pageSelectorList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams selectorParams = new LinearLayout.LayoutParams(-1, -2);
        selectorParams.topMargin = 8;
        content.addView(pageSelectorList, selectorParams);
        renderPageSelector();

        sectionLabel("CONTENT SECTIONS");
        TextView sectionHint = text("Tap + to add a component, or long-press a component and drag it onto the Live Page canvas. Hold a block to reorder it.", 12, MUTED, false);
        content.addView(sectionHint);
        LinearLayout componentPalette = new LinearLayout(this);
        componentPalette.setOrientation(LinearLayout.HORIZONTAL);
        componentPalette.setPadding(0, 8, 0, 8);
        String[] quickTypes = {"Text", "Image", "Button", "Card", "Banner", "Divider"};
        for (String quickType : quickTypes) {
            Button quick = smallEditorButton("+ " + quickType, () -> addQuickComponent(quickType));
            quick.setOnLongClickListener(v -> {
                ClipData dragData = ClipData.newPlainText("M4RK1M component", quickType);
                View.DragShadowBuilder shadow = new View.DragShadowBuilder(v);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    v.startDragAndDrop(dragData, shadow, quickType, 0);
                } else {
                    v.startDrag(dragData, shadow, quickType, 0);
                }
                Toast.makeText(this, "Drag " + quickType + " onto the Live Page canvas", Toast.LENGTH_SHORT).show();
                return true;
            });
            LinearLayout.LayoutParams quickParams = new LinearLayout.LayoutParams(-2, 42);
            quickParams.rightMargin = 6;
            componentPalette.addView(quick, quickParams);
        }
        HorizontalScrollView paletteScroll = new HorizontalScrollView(this);
        paletteScroll.setHorizontalScrollBarEnabled(false);
        paletteScroll.setFillViewport(false);
        paletteScroll.addView(componentPalette);
        content.addView(paletteScroll, new LinearLayout.LayoutParams(-1, 54));
        editorSectionList = new LinearLayout(this);
        editorSectionList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams sectionListParams = new LinearLayout.LayoutParams(-1, -2);
        sectionListParams.topMargin = 8;
        content.addView(editorSectionList, sectionListParams);
        Button addSection = button("+ Add Content Section", () -> showEditorItemDialog(false, -1));
        LinearLayout.LayoutParams addSectionParams = new LinearLayout.LayoutParams(-1, -2);
        addSectionParams.topMargin = 8;
        content.addView(addSection, addSectionParams);
        renderEditorItems(false);

        sectionLabel("LIVE PREVIEW");
        customizePreviewPanel = new LinearLayout(this);
        customizePreviewPanel.setOrientation(LinearLayout.VERTICAL);
        customizePreviewPanel.setPadding(16, 16, 16, 16);
        customizePreviewPanel.setBackground(shape(Color.WHITE, 18));
        LinearLayout brandLine = new LinearLayout(this);
        brandLine.setGravity(Gravity.CENTER_VERTICAL);
        customizeLogoPreview = new ImageView(this);
        customizeLogoPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        customizeLogoPreview.setBackground(shape(Color.rgb(225, 234, 248), 12));
        brandLine.addView(customizeLogoPreview, new LinearLayout.LayoutParams(48, 48));
        customizePreviewBrand = text("My App", 18, Color.rgb(24, 32, 44), true);
        LinearLayout.LayoutParams brandTextParams = new LinearLayout.LayoutParams(0, -2, 1);
        brandTextParams.leftMargin = 12;
        brandLine.addView(customizePreviewBrand, brandTextParams);
        customizePreviewPanel.addView(brandLine);
        customizeHeroPreview = new ImageView(this);
        customizeHeroPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        customizeHeroPreview.setBackground(shape(Color.rgb(224, 231, 241), 12));
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, 118);
        heroParams.topMargin = 14;
        customizePreviewPanel.addView(customizeHeroPreview, heroParams);
        TextView previewLabel = text("YOUR APP PREVIEW", 9, Color.GRAY, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-1, -2);
        labelParams.topMargin = 14;
        customizePreviewPanel.addView(previewLabel, labelParams);
        customizePreviewTagline = text("Your app, your identity.", 17, Color.rgb(30, 38, 52), true);
        LinearLayout.LayoutParams taglineParams = new LinearLayout.LayoutParams(-1, -2);
        taglineParams.topMargin = 5;
        customizePreviewPanel.addView(customizePreviewTagline, taglineParams);
        customizePreviewButton = text("GET STARTED  →", 12, Color.WHITE, true);
        customizePreviewButton.setGravity(Gravity.CENTER);
        customizePreviewButton.setPadding(12, 13, 12, 13);
        LinearLayout.LayoutParams previewButtonParams = new LinearLayout.LayoutParams(-1, -2);
        previewButtonParams.topMargin = 14;
        customizePreviewPanel.addView(customizePreviewButton, previewButtonParams);
        content.addView(customizePreviewPanel, new LinearLayout.LayoutParams(-1, -2));

        sectionLabel("COMPONENT PREVIEW");
        TextView componentHint = text("Preview how your configured content blocks will look.", 12, MUTED, false);
        content.addView(componentHint);
        customizeComponentsPreview = new LinearLayout(this);
        customizeComponentsPreview.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams componentPreviewParams = new LinearLayout.LayoutParams(-1, -2);
        componentPreviewParams.topMargin = 8;
        content.addView(customizeComponentsPreview, componentPreviewParams);
        customizeComponentsPreview.setOnDragListener((target, event) -> handleComponentCanvasDrop(event));
        renderComponentPreview();

        customizeName.addTextChangedListener(previewWatcher());
        customizeTagline.addTextChangedListener(previewWatcher());
        updateCustomizerPreview();

        Button save = button("Save customization", this::saveCustomization);
        LinearLayout.LayoutParams saveParams = new LinearLayout.LayoutParams(-1, -2);
        saveParams.topMargin = 16;
        content.addView(save, saveParams);
        Button back = button("Back to projects", this::showProjects);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-1, -2);
        backParams.topMargin = 8;
        content.addView(back, backParams);
    }

    private void loadEditorStructure(JSONObject project) {
        editorScreens = project.optJSONArray("appScreens");
        editorSections = project.optJSONArray("appSections");
        if ("Simple Calculator".equals(editorTemplate)
                && (editorScreens == null || editorScreens.length() == 0
                || "Home".equalsIgnoreCase(editorScreens.optJSONObject(0) == null ? "" : editorScreens.optJSONObject(0).optString("name", "")))) {
            editorScreens = new JSONArray();
            editorSections = new JSONArray();
            try {
                String id = "screen_" + activeProjectId + "_calculator";
                JSONObject calcScreen = new JSONObject();
                calcScreen.put("screenId", id); calcScreen.put("name", "Calculator");
                calcScreen.put("inNavigation", false); calcScreen.put("enabled", true);
                editorScreens.put(calcScreen);
                JSONObject display = new JSONObject();
                display.put("componentType", "Text"); display.put("title", "0");
                display.put("content", "Calculator display. Use the keypad in the live preview.");
                display.put("screenId", id); display.put("enabled", true);
                display.put("textSize", 32); display.put("textColor", "#FFFFFF");
                display.put("backgroundColor", "#11151D"); display.put("cornerRadius", 14);
                display.put("padding", 14); display.put("alignment", "Right");
                editorSections.put(display);
            } catch (JSONException ignored) { }
        }
        if (editorScreens == null || editorScreens.length() == 0) {
            editorScreens = new JSONArray();
            String[] defaults = {"Home", "About", "Contact"};
            for (int i = 0; i < defaults.length; i++) {
                JSONObject item = new JSONObject();
                try {
                    item.put("name", defaults[i]);
                    item.put("inNavigation", true);
                    item.put("enabled", true);
                    editorScreens.put(item);
                } catch (JSONException ignored) { }
            }
        } else {
            editorScreens = cloneArray(editorScreens);
        }
        selectedScreenId = "";
        for (int i = 0; i < editorScreens.length(); i++) {
            JSONObject screen = editorScreens.optJSONObject(i);
            if (screen == null) continue;
            if (!screen.has("screenId")) {
                try { screen.put("screenId", "screen_" + System.currentTimeMillis() + "_" + i); }
                catch (JSONException ignored) { }
            }
            if (selectedScreenId.isEmpty()) selectedScreenId = screen.optString("screenId", "");
        }
        if (editorSections == null || editorSections.length() == 0) {
            editorSections = new JSONArray();
            String[] defaults = {"Hero Banner", "Featured Content", "About Section"};
            for (String name : defaults) {
                JSONObject item = new JSONObject();
                try {
                    item.put("title", name);
                    item.put("content", "");
                    item.put("enabled", true);
                    editorSections.put(item);
                } catch (JSONException ignored) { }
            }
        } else {
            editorSections = cloneArray(editorSections);
        }
        for (int i = 0; i < editorSections.length(); i++) {
            JSONObject section = editorSections.optJSONObject(i);
            if (section != null && !section.has("screenId")) {
                try { section.put("screenId", selectedScreenId); }
                catch (JSONException ignored) { }
            }
        }
    }

    private JSONArray cloneArray(JSONArray source) {
        JSONArray copy = new JSONArray();
        if (source == null) return copy;
        for (int i = 0; i < source.length(); i++) {
            JSONObject original = source.optJSONObject(i);
            if (original != null) {
                try { copy.put(new JSONObject(original.toString())); }
                catch (JSONException ignored) { }
            }
        }
        return copy;
    }

    private void renderEditorItems(boolean screens) {
        LinearLayout list = screens ? editorScreenList : editorSectionList;
        JSONArray items = screens ? editorScreens : editorSections;
        if (list == null || items == null) return;
        list.removeAllViews();
        for (int i = 0; i < items.length(); i++) {
            final int index = i;
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            String label = screens ? item.optString("name", "Screen") : item.optString("title", "Content Section");
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(14, 12, 14, 12);
            card.setBackground(shape(PANEL, 12));
            TextView title = text((i + 1) + ". " + label, 14, WHITE, true);
            card.addView(title);
            TextView dragHint = text("☷  Hold and drag to reorder", 10, MUTED, false);
            LinearLayout.LayoutParams dragHintParams = new LinearLayout.LayoutParams(-1, -2);
            dragHintParams.topMargin = 3;
            card.addView(dragHint, dragHintParams);
            final boolean dragScreens = screens;
            card.setOnLongClickListener(v -> {
                ClipData data = ClipData.newPlainText("M4RK1M item", "reorder");
                int[] dragInfo = new int[]{dragScreens ? 1 : 0, index};
                View.DragShadowBuilder shadow = new View.DragShadowBuilder(card);
                if (android.os.Build.VERSION.SDK_INT >= 24) {
                    card.startDragAndDrop(data, shadow, dragInfo, 0);
                } else {
                    card.startDrag(data, shadow, dragInfo, 0);
                }
                return true;
            });
            card.setOnDragListener((target, event) -> {
                if (event.getAction() == DragEvent.ACTION_DRAG_STARTED) return event.getLocalState() instanceof int[];
                if (event.getAction() == DragEvent.ACTION_DRAG_ENTERED) {
                    target.setAlpha(0.65f);
                    return true;
                }
                if (event.getAction() == DragEvent.ACTION_DRAG_EXITED) {
                    target.setAlpha(1f);
                    return true;
                }
                if (event.getAction() == DragEvent.ACTION_DROP) {
                    target.setAlpha(1f);
                    Object state = event.getLocalState();
                    if (state instanceof int[]) {
                        int[] info = (int[]) state;
                        if (info[0] == (dragScreens ? 1 : 0)) reorderEditorItem(dragScreens, info[1], index);
                    }
                    return true;
                }
                if (event.getAction() == DragEvent.ACTION_DRAG_ENDED) target.setAlpha(1f);
                return true;
            });
            LinearLayout actionStack = new LinearLayout(this);
            actionStack.setOrientation(LinearLayout.VERTICAL);
            LinearLayout primaryActions = new LinearLayout(this);
            primaryActions.setOrientation(LinearLayout.HORIZONTAL);
            primaryActions.setGravity(Gravity.CENTER_VERTICAL);
            Button edit = smallEditorButton("Edit", () -> showEditorItemDialog(screens, index));
            if (!screens) {
                Button design = smallEditorButton("Design", () -> showComponentDesignDialog(index));
                primaryActions.addView(design, new LinearLayout.LayoutParams(0, 42, 1));
            }
            primaryActions.addView(edit, new LinearLayout.LayoutParams(0, 42, 1));
            LinearLayout secondaryActions = new LinearLayout(this);
            secondaryActions.setOrientation(LinearLayout.HORIZONTAL);
            secondaryActions.setGravity(Gravity.CENTER_VERTICAL);
            Button up = smallEditorButton("Move Up  ↑", () -> moveEditorItem(screens, index, -1));
            Button down = smallEditorButton("Move Down  ↓", () -> moveEditorItem(screens, index, 1));
            Button remove = smallEditorButton("Remove", () -> removeEditorItem(screens, index));
            secondaryActions.addView(up, new LinearLayout.LayoutParams(0, 42, 1));
            secondaryActions.addView(down, new LinearLayout.LayoutParams(0, 42, 1));
            secondaryActions.addView(remove, new LinearLayout.LayoutParams(0, 42, 1));
            actionStack.addView(primaryActions);
            LinearLayout.LayoutParams secondaryParams = new LinearLayout.LayoutParams(-1, -2);
            secondaryParams.topMargin = 5;
            actionStack.addView(secondaryActions, secondaryParams);
            LinearLayout.LayoutParams actionParams = new LinearLayout.LayoutParams(-1, -2);
            actionParams.topMargin = 8;
            card.addView(actionStack, actionParams);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
            cardParams.bottomMargin = 7;
            list.addView(card, cardParams);
        }
        if (items.length() == 0) {
            TextView empty = text("No items yet. Use the Add button to create one.", 12, MUTED, false);
            list.addView(empty);
        }
    }

    private void addQuickComponent(String type) {
        if (selectedScreenId == null || selectedScreenId.isEmpty()) {
            Toast.makeText(this, "Select a page first", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            JSONObject item = new JSONObject();
            item.put("title", type + " Component");
            item.put("content", "Edit this content to customize your " + type.toLowerCase() + " component.");
            item.put("componentType", type);
            item.put("screenId", selectedScreenId);
            item.put("enabled", true);
            item.put("textSize", 16);
            item.put("textColor", "#202938");
            item.put("backgroundColor", "#FFFFFF");
            item.put("cornerRadius", 14);
            item.put("padding", 14);
            item.put("alignment", "Left");
            item.put("buttonAction", "None");
            item.put("buttonTarget", "");
            editorSections.put(item);
            renderEditorItems(false);
            renderComponentPreview();
            Toast.makeText(this, type + " component added to " + (findScreenById(selectedScreenId) == null ? "page" : findScreenById(selectedScreenId).optString("name", "page")), Toast.LENGTH_SHORT).show();
            if ("Image".equals(type)) pickComponentImage(editorSections.length() - 1);
        } catch (JSONException ignored) {
            Toast.makeText(this, "Could not add component", Toast.LENGTH_SHORT).show();
        }
    }

    private void reorderEditorItem(boolean screens, int from, int to) {
        JSONArray source = screens ? editorScreens : editorSections;
        if (source == null || from < 0 || to < 0 || from >= source.length() || to >= source.length() || from == to) return;
        java.util.ArrayList<JSONObject> list = new java.util.ArrayList<>();
        for (int i = 0; i < source.length(); i++) {
            JSONObject obj = source.optJSONObject(i);
            if (obj != null) list.add(obj);
        }
        if (from >= list.size() || to >= list.size()) return;
        JSONObject picked = list.remove(from);
        list.add(to, picked);
        JSONArray reordered = new JSONArray();
        for (JSONObject obj : list) {
            reordered.put(obj);
        }
        if (screens) {
            editorScreens = reordered;
        } else {
            editorSections = reordered;
        }
        renderEditorItems(screens);
        if (screens) renderPageSelector();
        renderComponentPreview();
        Toast.makeText(this, "Order updated", Toast.LENGTH_SHORT).show();
    }

    private void renderPageSelector() {
        if (pageSelectorList == null) return;
        pageSelectorList.removeAllViews();
        for (int i = 0; i < editorScreens.length(); i++) {
            JSONObject screen = editorScreens.optJSONObject(i);
            if (screen == null || !screen.optBoolean("enabled", true)) continue;
            String id = screen.optString("screenId", "");
            String name = screen.optString("name", "Page " + (i + 1));
            Button choose = smallEditorButton((id.equals(selectedScreenId) ? "●  " : "○  ") + name + "   ·   Edit page",
                    () -> {
                        selectedScreenId = id;
                        renderPageSelector();
                        renderComponentPreview();
                        Toast.makeText(this, "Editing " + name, Toast.LENGTH_SHORT).show();
                    });
            choose.setTextColor(id.equals(selectedScreenId) ? Color.WHITE : MUTED);
            choose.setBackground(shape(id.equals(selectedScreenId) ? Color.rgb(39, 78, 135) : PANEL, 12));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, 46);
            params.bottomMargin = 6;
            pageSelectorList.addView(choose, params);
        }
        if (pageSelectorList.getChildCount() == 0) {
            pageSelectorList.addView(text("Add a screen to start editing pages.", 12, MUTED, false));
        }
    }

    private boolean handleComponentCanvasDrop(DragEvent event) {
        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                return event.getLocalState() instanceof String || event.getLocalState() instanceof int[];
            case DragEvent.ACTION_DRAG_ENTERED:
                if (customizeComponentsPreview != null) customizeComponentsPreview.setAlpha(0.72f);
                return true;
            case DragEvent.ACTION_DRAG_EXITED:
            case DragEvent.ACTION_DRAG_ENDED:
                if (customizeComponentsPreview != null) customizeComponentsPreview.setAlpha(1f);
                return true;
            case DragEvent.ACTION_DROP:
                if (customizeComponentsPreview != null) customizeComponentsPreview.setAlpha(1f);
                Object state = event.getLocalState();
                if (state instanceof String) {
                    addQuickComponent((String) state);
                    return true;
                }
                if (state instanceof int[]) {
                    int[] info = (int[]) state;
                    if (info[0] == 0 && editorSections != null && editorSections.length() > 0) {
                        reorderEditorItem(false, info[1], editorSections.length() - 1);
                        return true;
                    }
                }
                return false;
            default:
                return true;
        }
    }

    private void renderComponentPreview() {
        if (customizeComponentsPreview == null) return;
        customizeComponentsPreview.removeAllViews();
        if ("Simple Calculator".equals(editorTemplate)) {
            renderCalculatorEditorPreview();
            return;
        }
        JSONObject activeScreen = findScreenById(selectedScreenId);
        String activeName = activeScreen == null ? "Page Preview" : activeScreen.optString("name", "Page Preview");
        TextView pageTitle = text(activeName + "  ·  LIVE PAGE", 14, WHITE, true);
        pageTitle.setPadding(2, 4, 2, 10);
        customizeComponentsPreview.addView(pageTitle);
        int themeAccent = templateAccent(editorTemplate);
        LinearLayout templateHeader = new LinearLayout(this);
        templateHeader.setOrientation(LinearLayout.VERTICAL);
        templateHeader.setPadding(15, 14, 15, 14);
        templateHeader.setBackground(shape(themeAccent, 15));
        templateHeader.addView(text(templateBrand(editorTemplate), 9, Color.WHITE, true));
        TextView templateTitle = text(activeName, 21, Color.WHITE, true);
        LinearLayout.LayoutParams templateTitleParams = new LinearLayout.LayoutParams(-1, -2);
        templateTitleParams.topMargin = 5;
        templateHeader.addView(templateTitle, templateTitleParams);
        templateHeader.addView(text(templateSubtitle(editorTemplate), 10, Color.WHITE, false));
        LinearLayout.LayoutParams templateHeaderParams = new LinearLayout.LayoutParams(-1, -2);
        templateHeaderParams.bottomMargin = 10;
        customizeComponentsPreview.addView(templateHeader, templateHeaderParams);
        int visibleSections = 0;
        for (int i = 0; i < editorSections.length(); i++) {
            JSONObject item = editorSections.optJSONObject(i);
            if (item != null && item.optBoolean("enabled", true)
                    && selectedScreenId.equals(item.optString("screenId", selectedScreenId))) visibleSections++;
        }
        if (visibleSections == 0) {
            LinearLayout empty = new LinearLayout(this);
            empty.setPadding(16, 18, 16, 18);
            empty.setGravity(Gravity.CENTER);
            empty.setBackground(shape(PANEL, 14));
            empty.addView(text("This page is empty. Add a content section below to build this page.", 12, MUTED, false));
            customizeComponentsPreview.addView(empty);
        }

        for (int i = 0; i < editorSections.length(); i++) {
            JSONObject item = editorSections.optJSONObject(i);
            if (item == null || !item.optBoolean("enabled", true)
                    || !selectedScreenId.equals(item.optString("screenId", selectedScreenId))) continue;
            String title = item.optString("title", "Content");
            String body = item.optString("content", "");
            String type = item.optString("componentType", "");
            if (type.isEmpty()) {
                String lower = title.toLowerCase();
                if (lower.contains("hero") || lower.contains("banner")) type = "Banner";
                else if (lower.contains("about") || lower.contains("text")) type = "Text";
                else type = "Card";
            }

            int textSize = Math.max(10, Math.min(32, item.optInt("textSize", 16)));
            int radius = Math.max(0, Math.min(32, item.optInt("cornerRadius", 14)));
            int padding = Math.max(8, Math.min(32, item.optInt("padding", 16)));
            int fg = safeColor(item.optString("textColor", "#202938"), Color.rgb(32, 41, 56));
            int bg = safeColor(item.optString("backgroundColor", "#FFFFFF"), Color.WHITE);
            if ("#FFFFFF".equalsIgnoreCase(item.optString("backgroundColor", "#FFFFFF"))) bg = templateSurface(editorTemplate);
            String alignment = item.optString("alignment", "Left");
            int gravity = "Center".equals(alignment) ? Gravity.CENTER
                    : ("Right".equals(alignment) ? Gravity.RIGHT : Gravity.LEFT);

            // Reuse the themeAccent declared once at the start of renderComponentPreview().
            LinearLayout sample = new LinearLayout(this);
            sample.setOrientation(LinearLayout.VERTICAL);
            sample.setPadding(padding, padding, padding, padding);
            sample.setBackground(shape(bg, radius));
            sample.setElevation(2f);
            final int componentIndex = i;
            sample.setOnClickListener(v -> showEditorItemDialog(false, componentIndex));
            sample.setOnLongClickListener(v -> {
                ClipData dragData = ClipData.newPlainText("M4RK1M component", "reorder");
                View.DragShadowBuilder shadow = new View.DragShadowBuilder(sample);
                int[] dragInfo = new int[]{0, componentIndex};
                if (android.os.Build.VERSION.SDK_INT >= 24) sample.startDragAndDrop(dragData, shadow, dragInfo, 0);
                else sample.startDrag(dragData, shadow, dragInfo, 0);
                return true;
            });
            sample.setOnDragListener((target, event) -> {
                if (event.getAction() == DragEvent.ACTION_DRAG_STARTED) return event.getLocalState() instanceof int[];
                if (event.getAction() == DragEvent.ACTION_DRAG_ENTERED) { target.setAlpha(0.65f); return true; }
                if (event.getAction() == DragEvent.ACTION_DRAG_EXITED || event.getAction() == DragEvent.ACTION_DRAG_ENDED) { target.setAlpha(1f); return true; }
                if (event.getAction() == DragEvent.ACTION_DROP) {
                    target.setAlpha(1f);
                    Object state = event.getLocalState();
                    if (state instanceof int[]) {
                        int[] info = (int[]) state;
                        if (info[0] == 0) reorderEditorItem(false, info[1], componentIndex);
                    }
                    return true;
                }
                return true;
            });

            TextView typeLabel = text(type.toUpperCase() + " COMPONENT", 9,
                    safeColor(customizePrimary, BLUE), true);
            typeLabel.setLetterSpacing(0.06f);
            sample.addView(typeLabel);

            if ("Divider".equals(type)) {
                View line = new View(this);
                line.setBackgroundColor(fg);
                LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(-1, 2);
                lineParams.topMargin = 8;
                sample.addView(line, lineParams);
            } else if ("Image".equals(type)) {
                String imagePath = item.optString("imagePath", "");
                ImageView componentImage = new ImageView(this);
                componentImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                componentImage.setBackground(shape(Color.rgb(226, 233, 243), Math.max(4, radius - 3)));
                componentImage.setClipToOutline(true);
                boolean hasImage = !imagePath.isEmpty() && new File(imagePath).isFile();
                if (hasImage) {
                    componentImage.setImageURI(Uri.fromFile(new File(imagePath)));
                } else {
                    componentImage.setImageDrawable(null);
                }
                LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(-1, 160);
                imageParams.topMargin = 8;
                sample.addView(componentImage, imageParams);
                componentImage.setOnClickListener(v -> pickComponentImage(componentIndex));
                if (!hasImage) {
                    TextView imageCaption = text("No image selected · tap Edit to choose from Gallery", 10, Color.rgb(75, 96, 125), false);
                    imageCaption.setGravity(Gravity.CENTER);
                    LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(-1, -2);
                    captionParams.topMargin = 5;
                    sample.addView(imageCaption, captionParams);
                }
                TextView imageTitle = text(title, textSize, fg, true);
                LinearLayout.LayoutParams imageTitleParams = new LinearLayout.LayoutParams(-1, -2);
                imageTitleParams.topMargin = 8;
                sample.addView(imageTitle, imageTitleParams);
                if (!body.isEmpty()) sample.addView(text(body, Math.max(10, textSize - 2), fg, false));
            } else if ("Button".equals(type)) {
                TextView buttonSample = text(title, textSize, Color.WHITE, true);
                buttonSample.setGravity(Gravity.CENTER);
                buttonSample.setPadding(14, 12, 14, 12);
                buttonSample.setBackground(shape(themeAccent, radius));
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-1, -2);
                buttonParams.topMargin = 8;
                sample.addView(buttonSample, buttonParams);
                if (!body.isEmpty()) {
                    TextView description = text(body, 12, fg, false);
                    LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(-1, -2);
                    descParams.topMargin = 7;
                    sample.addView(description, descParams);
                }
            } else if ("Banner".equals(type)) {
                sample.setBackground(shape(themeAccent, radius));
                typeLabel.setTextColor(Color.rgb(224, 238, 255));
                TextView bannerTitle = text(title, textSize + 2, Color.WHITE, true);
                bannerTitle.setGravity(gravity);
                LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
                titleParams.topMargin = 7;
                sample.addView(bannerTitle, titleParams);
                if (!body.isEmpty()) {
                    TextView bannerBody = text(body, 13, Color.WHITE, false);
                    bannerBody.setGravity(gravity);
                    sample.addView(bannerBody);
                }
            } else if ("Text".equals(type)) {
                TextView heading = text(title, textSize, fg, true);
                heading.setGravity(gravity);
                LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(-1, -2);
                headingParams.topMargin = 7;
                sample.addView(heading, headingParams);
                if (!body.isEmpty()) {
                    TextView paragraph = text(body, Math.max(10, textSize - 2), fg, false);
                    paragraph.setGravity(gravity);
                    LinearLayout.LayoutParams paragraphParams = new LinearLayout.LayoutParams(-1, -2);
                    paragraphParams.topMargin = 5;
                    sample.addView(paragraph, paragraphParams);
                }
            } else {
                TextView cardTitle = text(title, textSize, fg, true);
                LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2);
                titleParams.topMargin = 7;
                sample.addView(cardTitle, titleParams);
                if (!body.isEmpty()) {
                    TextView cardBody = text(body, Math.max(10, textSize - 2), fg, false);
                    LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, -2);
                    bodyParams.topMargin = 5;
                    sample.addView(cardBody, bodyParams);
                } else {
                    TextView helper = text("Your content will appear here.", 11, Color.GRAY, false);
                    LinearLayout.LayoutParams helperParams = new LinearLayout.LayoutParams(-1, -2);
                    helperParams.topMargin = 5;
                    sample.addView(helper, helperParams);
                }
            }

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = 10;
            customizeComponentsPreview.addView(sample, params);
        }
        LinearLayout navPreview = new LinearLayout(this);
        navPreview.setOrientation(LinearLayout.HORIZONTAL);
        navPreview.setPadding(6, 7, 6, 7);
        navPreview.setBackground(shape(Color.rgb(238, 242, 248), 12));
        int navCount = 0;
        for (int i = 0; i < editorScreens.length(); i++) {
            JSONObject navScreen = editorScreens.optJSONObject(i);
            if (navScreen == null || !navScreen.optBoolean("enabled", true)
                    || !navScreen.optBoolean("inNavigation", true)) continue;
            final String targetId = navScreen.optString("screenId", "");
            final String targetName = navScreen.optString("name", "Page");
            TextView navItem = text(targetName, 10,
                    targetId.equals(selectedScreenId) ? Color.WHITE : Color.rgb(55, 65, 82), true);
            navItem.setGravity(Gravity.CENTER);
            navItem.setPadding(7, 10, 7, 10);
            navItem.setBackground(shape(targetId.equals(selectedScreenId)
                    ? safeColor(customizePrimary, BLUE) : Color.TRANSPARENT, 9));
            navItem.setOnClickListener(v -> {
                selectedScreenId = targetId;
                renderPageSelector();
                renderComponentPreview();
            });
            navPreview.addView(navItem, new LinearLayout.LayoutParams(0, -2, 1));
            navCount++;
        }
        if (navCount > 0) {
            LinearLayout.LayoutParams navParams = new LinearLayout.LayoutParams(-1, -2);
            navParams.topMargin = 5;
            customizeComponentsPreview.addView(navPreview, navParams);
        }
    }

    private int templateAccent(String template) {
        if ("Online Store".equals(template)) return Color.rgb(43, 75, 58);
        if ("Restaurant Ordering".equals(template)) return Color.rgb(174, 75, 42);
        if ("Booking & Appointment".equals(template)) return Color.rgb(103, 76, 137);
        if ("Business Manager".equals(template)) return Color.rgb(30, 80, 151);
        if ("Expense Tracker".equals(template)) return Color.rgb(25, 83, 62);
        if ("Inventory Manager".equals(template)) return Color.rgb(34, 116, 105);
        if ("Fishing Logbook".equals(template)) return Color.rgb(15, 75, 82);
        if ("School Manager".equals(template)) return Color.rgb(40, 83, 145);
        if ("Personal Portfolio".equals(template)) return Color.rgb(48, 51, 62);
        if ("Service Business".equals(template)) return Color.rgb(25, 105, 119);
        if ("Business Card".equals(template)) return Color.rgb(44, 48, 58);
        return safeColor(customizePrimary, BLUE);
    }

    private int templateSurface(String template) {
        if ("Online Store".equals(template)) return Color.rgb(246, 246, 239);
        if ("Restaurant Ordering".equals(template)) return Color.rgb(255, 246, 237);
        if ("Booking & Appointment".equals(template)) return Color.rgb(247, 243, 251);
        if ("Business Manager".equals(template)) return Color.rgb(239, 245, 253);
        if ("Expense Tracker".equals(template)) return Color.rgb(239, 248, 242);
        if ("Inventory Manager".equals(template)) return Color.rgb(239, 247, 246);
        if ("Fishing Logbook".equals(template)) return Color.rgb(237, 247, 247);
        if ("School Manager".equals(template)) return Color.rgb(241, 246, 253);
        if ("Personal Portfolio".equals(template)) return Color.rgb(244, 244, 246);
        if ("Service Business".equals(template)) return Color.rgb(239, 247, 248);
        if ("Business Card".equals(template)) return Color.rgb(245, 245, 246);
        return Color.WHITE;
    }

    private String templateBrand(String template) {
        if ("Online Store".equals(template)) return "YOUR SHOP  /  COLLECTION";
        if ("Restaurant Ordering".equals(template)) return "YOUR KITCHEN  /  MENU";
        if ("Booking & Appointment".equals(template)) return "YOUR STUDIO  /  BOOKINGS";
        if ("Business Manager".equals(template)) return "BUSINESS  /  OVERVIEW";
        if ("Expense Tracker".equals(template)) return "PERSONAL FINANCE";
        if ("Inventory Manager".equals(template)) return "STOCKROOM  /  INVENTORY";
        if ("Fishing Logbook".equals(template)) return "FISHING JOURNAL";
        if ("School Manager".equals(template)) return "SCHOOL PORTAL";
        if ("Personal Portfolio".equals(template)) return "PERSONAL PORTFOLIO";
        if ("Service Business".equals(template)) return "SERVICE  /  CUSTOMER CARE";
        if ("Business Card".equals(template)) return "DIGITAL BUSINESS CARD";
        return "M4RK1M APP";
    }

    private String templateSubtitle(String template) {
        if ("Online Store".equals(template)) return "Products  •  Categories  •  Orders";
        if ("Restaurant Ordering".equals(template)) return "Fresh menu  •  Orders  •  Pickup";
        if ("Booking & Appointment".equals(template)) return "Services  •  Schedule  •  Appointments";
        if ("Business Manager".equals(template)) return "Sales  •  Operations  •  Reports";
        if ("Expense Tracker".equals(template)) return "Income  •  Expenses  •  Budgets";
        if ("Inventory Manager".equals(template)) return "Products  •  Stock levels  •  Restock";
        if ("Fishing Logbook".equals(template)) return "Trips  •  Catches  •  Fishing spots";
        if ("School Manager".equals(template)) return "Students  •  Classes  •  Attendance";
        if ("Personal Portfolio".equals(template)) return "About  •  Projects  •  Contact";
        if ("Service Business".equals(template)) return "Services  •  Requests  •  Contact";
        if ("Business Card".equals(template)) return "Profile  •  Services  •  Contact";
        return "Build your app page";
    }

    private void renderCalculatorEditorPreview() {
        JSONObject screen = findScreenById(selectedScreenId);
        String displayTitle = "0";
        int displaySectionIndex = -1;
        for (int i = 0; i < editorSections.length(); i++) {
            JSONObject item = editorSections.optJSONObject(i);
            if (item != null && item.optBoolean("enabled", true)
                    && selectedScreenId.equals(item.optString("screenId", selectedScreenId))) {
                displayTitle = item.optString("title", "0");
                displaySectionIndex = i;
                break;
            }
        }
        LinearLayout device = new LinearLayout(this);
        device.setOrientation(LinearLayout.VERTICAL);
        device.setPadding(12, 14, 12, 14);
        device.setBackground(shape(Color.rgb(17, 21, 29), 20));
        device.addView(text("CALC  /  SIMPLE CALCULATOR", 10, Color.rgb(135, 171, 225), true));
        calculatorLiveDisplay = text(calculatorExpression.isEmpty() ? displayTitle : calculatorExpression, 34, Color.WHITE, true);
        calculatorLiveDisplay.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        calculatorLiveDisplay.setSingleLine(true);
        calculatorLiveDisplay.setEllipsize(android.text.TextUtils.TruncateAt.START);
        LinearLayout.LayoutParams displayParams = new LinearLayout.LayoutParams(-1, 82);
        displayParams.topMargin = 10;
        device.addView(calculatorLiveDisplay, displayParams);
        if (displaySectionIndex >= 0) {
            final int editableIndex = displaySectionIndex;
            TextView editHint = text("Tap display to edit its starting value", 9, Color.rgb(140, 158, 183), false);
            editHint.setGravity(Gravity.RIGHT);
            editHint.setOnClickListener(v -> showEditorItemDialog(false, editableIndex));
            device.addView(editHint);
        }
        String[][] keys = {{"AC", "±", "%", "÷"}, {"7", "8", "9", "×"}, {"4", "5", "6", "−"}, {"1", "2", "3", "+"}, {"⌫", "0", ".", "="}};
        for (int r = 0; r < keys.length; r++) {
            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(-1, -2);
            lineParams.topMargin = 7;
            device.addView(line, lineParams);
            for (int c = 0; c < keys[r].length; c++) {
                final String key = keys[r][c];
                boolean op = c == 3 || "=".equals(key);
                boolean utility = r == 0;
                TextView buttonKey = text(key, 18, Color.WHITE, true);
                buttonKey.setGravity(Gravity.CENTER);
                buttonKey.setBackground(shape(op ? Color.rgb(48, 111, 204) : utility ? Color.rgb(55, 66, 84) : Color.rgb(31, 40, 55), 12));
                buttonKey.setOnClickListener(v -> onCalculatorKey(key));
                LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(0, 52, 1);
                keyParams.setMargins(3, 0, 3, 0);
                line.addView(buttonKey, keyParams);
            }
        }
        TextView helper = text("Working keypad · Tap buttons to calculate", 10, Color.rgb(140, 158, 183), false);
        helper.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams helperParams = new LinearLayout.LayoutParams(-1, -2);
        helperParams.topMargin = 12;
        device.addView(helper, helperParams);
        customizeComponentsPreview.addView(device, new LinearLayout.LayoutParams(-1, -2));
    }

    private void onCalculatorKey(String key) {
        if ("AC".equals(key)) calculatorExpression = "";
        else if ("⌫".equals(key)) {
            if (!calculatorExpression.isEmpty()) calculatorExpression = calculatorExpression.substring(0, calculatorExpression.length() - 1);
        } else if ("=".equals(key)) {
            try {
                double result = new CalculatorParser(calculatorExpression).parse();
                calculatorExpression = (result == Math.rint(result)) ? String.valueOf((long) result) : String.valueOf(result);
            } catch (Exception ex) {
                calculatorExpression = "Error";
            }
        } else if ("±".equals(key)) {
            if (!calculatorExpression.isEmpty() && !"Error".equals(calculatorExpression)) calculatorExpression = "-" + calculatorExpression;
        } else if ("%".equals(key)) {
            try { calculatorExpression = String.valueOf(new CalculatorParser(calculatorExpression).parse() / 100d); }
            catch (Exception ex) { calculatorExpression = "Error"; }
        } else {
            if ("Error".equals(calculatorExpression)) calculatorExpression = "";
            calculatorExpression += key;
        }
        if (calculatorLiveDisplay != null) calculatorLiveDisplay.setText(calculatorExpression.isEmpty() ? "0" : calculatorExpression);
    }

    private static class CalculatorParser {
        private final String input;
        private int pos = -1, ch;
        CalculatorParser(String value) { input = value == null ? "" : value.replace("×", "*").replace("÷", "/").replace("−", "-").replace(" ", ""); }
        double parse() {
            nextChar(); double value = expression();
            if (pos < input.length()) throw new IllegalArgumentException("Unexpected character");
            if (input.isEmpty() || !Double.isFinite(value)) throw new IllegalArgumentException("Invalid expression");
            return value;
        }
        void nextChar() { ch = (++pos < input.length()) ? input.charAt(pos) : -1; }
        boolean eat(int c) { while (ch == ' ') nextChar(); if (ch == c) { nextChar(); return true; } return false; }
        double expression() { double x = term(); for (;;) { if (eat('+')) x += term(); else if (eat('-')) x -= term(); else return x; } }
        double term() { double x = factor(); for (;;) { if (eat('*')) x *= factor(); else if (eat('/')) { double d = factor(); if (d == 0) throw new ArithmeticException("Divide by zero"); x /= d; } else return x; } }
        double factor() { if (eat('+')) return factor(); if (eat('-')) return -factor(); double x; int start = pos; if (eat('(')) { x = expression(); if (!eat(')')) throw new IllegalArgumentException("Missing )"); } else { while ((ch >= '0' && ch <= '9') || ch == '.') nextChar(); if (pos == start) throw new IllegalArgumentException("Number expected"); x = Double.parseDouble(input.substring(start, pos)); } return x; }
    }

    private JSONObject findScreenById(String id) {
        if (id == null || id.isEmpty()) return null;
        for (int i = 0; i < editorScreens.length(); i++) {
            JSONObject screen = editorScreens.optJSONObject(i);
            if (screen != null && id.equals(screen.optString("screenId", ""))) return screen;
        }
        return null;
    }

    private int safeColor(String value, int fallback) {
        try { return Color.parseColor(value); }
        catch (Exception ignored) { return fallback; }
    }

    private void showComponentDesignDialog(int index) {
        if (editorSections == null || index < 0 || index >= editorSections.length()) return;
        JSONObject item = editorSections.optJSONObject(index);
        if (item == null) return;
        String[] types = {"Text", "Image", "Button", "Card", "Banner", "Divider"};
        String[] alignments = {"Left", "Center", "Right"};
        String[] actions = {"None", "Open Screen", "Open Website", "Call Phone"};
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(20, 8, 20, 4);
        TextView typeLabel = text("Component type: " + item.optString("componentType", "Card"), 14, Color.BLACK, true);
        form.addView(typeLabel);
        Button typeButton = new Button(this);
        typeButton.setText("Choose component type");
        form.addView(typeButton);
        final String[] selectedType = {item.optString("componentType", "Card")};
        typeButton.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Component type")
            .setSingleChoiceItems(types, Math.max(0, java.util.Arrays.asList(types).indexOf(selectedType[0])), (d, which) -> {
                selectedType[0] = types[which];
                typeLabel.setText("Component type: " + selectedType[0]);
                d.dismiss();
            }).show());

        EditText textSizeInput = designInput("Text size (10–32)", String.valueOf(item.optInt("textSize", 16)));
        EditText textColorInput = designInput("Text color (#202938)", item.optString("textColor", "#202938"));
        EditText bgColorInput = designInput("Background color (#FFFFFF)", item.optString("backgroundColor", "#FFFFFF"));
        EditText radiusInput = designInput("Corner radius (0–32)", String.valueOf(item.optInt("cornerRadius", 14)));
        EditText paddingInput = designInput("Padding (4–32)", String.valueOf(item.optInt("padding", 14)));
        EditText targetInput = designInput("Button target (screen / URL / phone)", item.optString("buttonTarget", ""));
        form.addView(textSizeInput);
        form.addView(textColorInput);
        form.addView(bgColorInput);
        form.addView(radiusInput);
        form.addView(paddingInput);
        form.addView(targetInput);
        Button alignmentButton = new Button(this);
        final String[] alignment = {item.optString("alignment", "Left")};
        alignmentButton.setText("Text alignment: " + alignment[0]);
        alignmentButton.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Text alignment")
            .setItems(alignments, (d, which) -> { alignment[0] = alignments[which]; alignmentButton.setText("Text alignment: " + alignment[0]); }).show());
        form.addView(alignmentButton);
        Button actionButton = new Button(this);
        final String[] action = {item.optString("buttonAction", "None")};
        actionButton.setText("Button action: " + action[0]);
        actionButton.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Button action")
            .setItems(actions, (d, which) -> { action[0] = actions[which]; actionButton.setText("Button action: " + action[0]); }).show());
        form.addView(actionButton);

        new AlertDialog.Builder(this)
            .setTitle("Design component")
            .setView(form)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Apply", (d, which) -> {
                try {
                    item.put("componentType", selectedType[0]);
                    item.put("textSize", clampInt(textSizeInput.getText().toString(), 16, 10, 32));
                    item.put("textColor", normalizeColor(textColorInput.getText().toString(), "#202938"));
                    item.put("backgroundColor", normalizeColor(bgColorInput.getText().toString(), "#FFFFFF"));
                    item.put("cornerRadius", clampInt(radiusInput.getText().toString(), 14, 0, 32));
                    item.put("padding", clampInt(paddingInput.getText().toString(), 14, 4, 32));
                    item.put("alignment", alignment[0]);
                    item.put("buttonAction", action[0]);
                    item.put("buttonTarget", targetInput.getText().toString().trim());
                    renderComponentPreview();
                    Toast.makeText(this, "Component design updated. Save customization to keep it.", Toast.LENGTH_SHORT).show();
                } catch (JSONException ignored) {
                    Toast.makeText(this, "Could not save component design", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    private EditText designInput(String hint, String value) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(Color.BLACK);
        input.setHintTextColor(Color.GRAY);
        input.setText(value);
        input.setHint(hint);
        input.setTextSize(13);
        return input;
    }

    private int clampInt(String value, int fallback, int min, int max) {
        try { return Math.max(min, Math.min(max, Integer.parseInt(value.trim()))); }
        catch (Exception ignored) { return fallback; }
    }

    private String normalizeColor(String value, String fallback) {
        String candidate = value == null ? "" : value.trim();
        try { Color.parseColor(candidate); return candidate; }
        catch (Exception ignored) { return fallback; }
    }

    private Button smallEditorButton(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setTextColor(WHITE);
        b.setMinWidth(0);
        b.setMinHeight(42);
        b.setPadding(5, 0, 5, 0);
        b.setBackground(shape(Color.rgb(45, 57, 75), 10));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void showEditorItemDialog(boolean screens, int index) {
        JSONArray items = screens ? editorScreens : editorSections;
        boolean editing = index >= 0 && index < items.length();
        JSONObject existing = editing ? items.optJSONObject(index) : null;
        EditText nameInput = new EditText(this);
        nameInput.setSingleLine(true);
        nameInput.setTextColor(Color.BLACK);
        nameInput.setHintTextColor(Color.GRAY);
        nameInput.setHint(screens ? "Screen name" : "Section title");
        if (existing != null) nameInput.setText(screens ? existing.optString("name", "") : existing.optString("title", ""));
        LinearLayout dialogContent = new LinearLayout(this);
        dialogContent.setOrientation(LinearLayout.VERTICAL);
        dialogContent.setPadding(20, 8, 20, 4);
        dialogContent.addView(nameInput, new LinearLayout.LayoutParams(-1, 54));
        EditText bodyInput = null;
        if (!screens) {
            bodyInput = new EditText(this);
            bodyInput.setTextColor(Color.BLACK);
            bodyInput.setHintTextColor(Color.GRAY);
            bodyInput.setHint("Section content / description (optional)");
            bodyInput.setMinLines(2);
            bodyInput.setGravity(Gravity.TOP);
            if (existing != null) bodyInput.setText(existing.optString("content", ""));
            LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, -2);
            bodyParams.topMargin = 8;
            dialogContent.addView(bodyInput, bodyParams);
        }
        if (!screens && existing != null && "Image".equals(existing.optString("componentType", ""))) {
            TextView imageHelp = text("IMAGE CONTENT · choose a photo stored locally on this device", 11, Color.DKGRAY, true);
            LinearLayout.LayoutParams helpParams = new LinearLayout.LayoutParams(-1, -2);
            helpParams.topMargin = 10;
            dialogContent.addView(imageHelp, helpParams);
            ImageView imagePreview = new ImageView(this);
            imagePreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imagePreview.setBackground(shape(Color.rgb(225, 230, 238), 10));
            String currentPath = existing.optString("imagePath", "");
            if (!currentPath.isEmpty() && new File(currentPath).isFile()) imagePreview.setImageURI(Uri.fromFile(new File(currentPath)));
            LinearLayout.LayoutParams imagePreviewParams = new LinearLayout.LayoutParams(-1, 150);
            imagePreviewParams.topMargin = 8;
            dialogContent.addView(imagePreview, imagePreviewParams);
            Button chooseImage = new Button(this);
            chooseImage.setText("Choose image from Gallery");
            chooseImage.setOnClickListener(v -> pickComponentImage(index));
            dialogContent.addView(chooseImage, new LinearLayout.LayoutParams(-1, -2));
            Button removeImage = new Button(this);
            removeImage.setText("Remove selected image");
            removeImage.setOnClickListener(v -> {
                try {
                    JSONObject target = editorSections.optJSONObject(index);
                    if (target != null) target.remove("imagePath");
                    imagePreview.setImageDrawable(null);
                    renderComponentPreview();
                } catch (Exception ignored) { }
            });
            dialogContent.addView(removeImage, new LinearLayout.LayoutParams(-1, -2));
        }
        final EditText contentInput = bodyInput;
        new AlertDialog.Builder(this)
            .setTitle((editing ? "Edit " : "Add ") + (screens ? "Screen" : "Content Section"))
            .setView(dialogContent)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (dialog, which) -> {
                String value = nameInput.getText().toString().trim();
                if (value.isEmpty()) {
                    Toast.makeText(this, "Please enter a name or title", Toast.LENGTH_SHORT).show();
                    return;
                }
                try {
                    JSONObject item = editing && existing != null ? new JSONObject(existing.toString()) : new JSONObject();
                    if (screens) {
                        item.put("name", value);
                        if (!item.has("screenId")) item.put("screenId", "screen_" + System.currentTimeMillis());
                        if (!item.has("inNavigation")) item.put("inNavigation", true);
                        if (!item.has("enabled")) item.put("enabled", true);
                    } else {
                        item.put("title", value);
                        item.put("content", contentInput == null ? "" : contentInput.getText().toString().trim());
                        if (!item.has("screenId")) item.put("screenId", selectedScreenId);
                        if (!item.has("componentType")) item.put("componentType", "Card");
                        if (!item.has("textSize")) item.put("textSize", 16);
                        if (!item.has("textColor")) item.put("textColor", "#202938");
                        if (!item.has("backgroundColor")) item.put("backgroundColor", "#FFFFFF");
                        if (!item.has("cornerRadius")) item.put("cornerRadius", 14);
                        if (!item.has("padding")) item.put("padding", 14);
                        if (!item.has("alignment")) item.put("alignment", "Left");
                        if (!item.has("buttonAction")) item.put("buttonAction", "None");
                        if (!item.has("buttonTarget")) item.put("buttonTarget", "");
                        if (!item.has("enabled")) item.put("enabled", true);
                    }
                    if (editing) items.put(index, item); else items.put(item);
                    if (screens && !editing) selectedScreenId = item.optString("screenId", "");
                    else if (screens && selectedScreenId.isEmpty()) selectedScreenId = item.optString("screenId", "");
                    renderEditorItems(screens);
                    if (screens) renderPageSelector();
                    renderComponentPreview();
                    if (!screens) updateCustomizerPreview();
                } catch (JSONException e) {
                    Toast.makeText(this, "Could not update item", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }

    private void removeEditorItem(boolean screens, int index) {
        JSONArray items = screens ? editorScreens : editorSections;
        if (index < 0 || index >= items.length()) return;
        String label = screens ? items.optJSONObject(index).optString("name", "Screen") : items.optJSONObject(index).optString("title", "Section");
        new AlertDialog.Builder(this)
            .setTitle("Remove item?")
            .setMessage("Remove " + label + "?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove", (dialog, which) -> {
                JSONArray next = new JSONArray();
                for (int i = 0; i < items.length(); i++) if (i != index) next.put(items.opt(i));
                if (screens) {
                    String removedId = items.optJSONObject(index) == null ? "" : items.optJSONObject(index).optString("screenId", "");
                    editorScreens = next;
                    if (removedId.equals(selectedScreenId)) selectedScreenId = editorScreens.length() > 0
                            ? editorScreens.optJSONObject(0).optString("screenId", "") : "";
                    JSONArray keptSections = new JSONArray();
                    for (int i = 0; i < editorSections.length(); i++) {
                        JSONObject section = editorSections.optJSONObject(i);
                        if (section != null && !removedId.equals(section.optString("screenId", ""))) keptSections.put(section);
                    }
                    editorSections = keptSections;
                    renderPageSelector();
                } else editorSections = next;
                renderEditorItems(screens);
                renderComponentPreview();
            }).show();
    }

    private void moveEditorItem(boolean screens, int index, int direction) {
        JSONArray items = screens ? editorScreens : editorSections;
        int target = index + direction;
        if (target < 0 || target >= items.length()) return;
        Object current = items.opt(index);
        Object other = items.opt(target);
        try {
            items.put(index, other);
            items.put(target, current);
            renderEditorItems(screens);
            if (screens) renderPageSelector();
            renderComponentPreview();
        } catch (JSONException e) {
            Toast.makeText(this, "Could not reorder items", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNavigationSettings() {
        if (editorScreens == null || editorScreens.length() == 0) {
            Toast.makeText(this, "Add at least one screen first", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[editorScreens.length()];
        boolean[] checked = new boolean[editorScreens.length()];
        for (int i = 0; i < editorScreens.length(); i++) {
            JSONObject item = editorScreens.optJSONObject(i);
            names[i] = item == null ? "Screen " + (i + 1) : item.optString("name", "Screen " + (i + 1));
            checked[i] = item != null && item.optBoolean("inNavigation", true);
        }
        new AlertDialog.Builder(this)
            .setTitle("Show screens in navigation")
            .setMultiChoiceItems(names, checked, (dialog, which, isChecked) -> {
                JSONObject item = editorScreens.optJSONObject(which);
                if (item != null) try { item.put("inNavigation", isChecked); } catch (JSONException ignored) { }
            })
            .setPositiveButton("Done", (dialog, which) -> {
                renderComponentPreview();
                Toast.makeText(this, "Navigation updated. Tap Save customization to keep it.", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private TextWatcher previewWatcher() {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { updateCustomizerPreview(); }
            @Override public void afterTextChanged(Editable e) { }
        };
    }

    private void updateCustomizerPreview() {
        if (customizePreviewPanel == null || customizeName == null) return;
        String name = customizeName.getText().toString().trim();
        String tagline = customizeTagline.getText().toString().trim();
        String displayName = name.isEmpty() ? "My App" : name;
        String displayTagline = tagline.isEmpty() ? "Your app, your identity." : tagline;
        customizePreviewBrand.setText(displayName);
        customizePreviewTagline.setText(displayTagline);
        int color;
        try { color = Color.parseColor(customizePrimary); } catch (Exception e) { color = BLUE; }
        customizePreviewButton.setBackground(shape(color, 12));
        if (!customizeLogoUri.isEmpty()) {
            try { customizeLogoPreview.setImageURI(Uri.parse(customizeLogoUri)); } catch (Exception ignored) { customizeLogoPreview.setImageDrawable(null); }
        } else customizeLogoPreview.setImageResource(R.drawable.logo_markim);
        if (!customizeHeroUri.isEmpty()) {
            try { customizeHeroPreview.setImageURI(Uri.parse(customizeHeroUri)); } catch (Exception ignored) { customizeHeroPreview.setImageDrawable(null); }
        } else customizeHeroPreview.setImageResource(R.drawable.photo_store);

        if ("Business Card".equals(editorTemplate) || "Simple Calculator".equals(editorTemplate)
                || "Inventory Manager".equals(editorTemplate) || "Expense Tracker".equals(editorTemplate)
                || "Business Manager".equals(editorTemplate)) {
            renderTemplateLivePreview(displayName, displayTagline, color);
        } else {
            customizePreviewPanel.setBackground(shape(Color.WHITE, 18));
        }
        renderComponentPreview();
    }

    /** Finds the editable content block backing a template preview element. */
    private int findTemplateSectionIndex(String... keywords) {
        if (editorSections == null) return -1;
        for (int i = 0; i < editorSections.length(); i++) {
            JSONObject section = editorSections.optJSONObject(i);
            if (section == null) continue;
            String haystack = (section.optString("title", "") + " " + section.optString("content", "")).toLowerCase();
            for (String keyword : keywords) {
                if (keyword != null && haystack.contains(keyword.toLowerCase())) return i;
            }
        }
        return -1;
    }

    /** A Live Preview tap edits a matching content block, or a persisted template value. */
    private void bindTemplatePreviewEdit(View view, String... keywords) {
        if (view == null || keywords == null || keywords.length == 0) return;
        view.setClickable(true);
        view.setFocusable(true);
        view.setContentDescription("Tap to edit this Live Preview value");
        view.setOnClickListener(v -> {
            String key = keywords[0].toLowerCase().replaceAll("[^a-z0-9]+", "_");
            String current = templatePreviewValues.optString(key, collectPreviewText(v));
            showTemplateValueDialog(key, keywords[0], current);
        });
    }

    private String collectPreviewText(View view) {
        if (view instanceof TextView) return ((TextView) view).getText().toString();
        if (view instanceof LinearLayout) {
            LinearLayout group = (LinearLayout) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                String value = collectPreviewText(group.getChildAt(i));
                if (!value.trim().isEmpty()) return value;
            }
        }
        return "";
    }

    private String templatePreviewValue(String key, String fallback) {
        return templatePreviewValues == null ? fallback : templatePreviewValues.optString(key, fallback);
    }

    private void showTemplateValueDialog(String key, String label, String currentValue) {
        EditText input = new EditText(this);
        input.setTextColor(Color.BLACK);
        input.setHintTextColor(Color.GRAY);
        input.setSingleLine(true);
        input.setText(currentValue == null ? "" : currentValue);
        new AlertDialog.Builder(this)
                .setTitle("Edit " + label)
                .setMessage("Change the value shown in this template's Live Preview.")
                .setView(input)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        templatePreviewValues.put(key, input.getText().toString().trim());
                        updateCustomizerPreview();
                        Toast.makeText(this, "Live Preview value updated. Tap Save customization to keep it.", Toast.LENGTH_LONG).show();
                    } catch (JSONException ignored) { }
                }).show();
    }

    private String templateSectionTitle(String fallback, String... keywords) {
        int index = findTemplateSectionIndex(keywords);
        JSONObject section = index >= 0 ? editorSections.optJSONObject(index) : null;
        return section == null ? fallback : section.optString("title", fallback);
    }

    private String templateSectionContent(String fallback, String... keywords) {
        int index = findTemplateSectionIndex(keywords);
        JSONObject section = index >= 0 ? editorSections.optJSONObject(index) : null;
        return section == null ? fallback : section.optString("content", fallback);
    }

    private void addTemplateSectionImage(LinearLayout parent, String... keywords) {
        int index = findTemplateSectionIndex(keywords);
        JSONObject section = index >= 0 ? editorSections.optJSONObject(index) : null;
        if (section == null) return;
        String path = section.optString("imagePath", "");
        File imageFile = path.isEmpty() ? null : new File(path);
        if (imageFile == null || !imageFile.isFile()) return;
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImageURI(Uri.fromFile(imageFile));
        image.setBackground(shape(Color.rgb(226, 233, 243), 12));
        image.setClipToOutline(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, 112);
        params.topMargin = 8;
        parent.addView(image, params);
        bindTemplatePreviewEdit(image, keywords);
    }

    /** Draws the actual template-specific Live Preview instead of the old generic app splash card. */
    private void renderTemplateLivePreview(String appName, String tagline, int brandColor) {
        if (customizePreviewPanel == null) return;
        customizePreviewPanel.removeAllViews();
        customizePreviewPanel.setPadding(12, 12, 12, 12);
        TextView liveEditHint = previewText("LIVE PREVIEW  ·  TAP A SECTION TO EDIT", 8, Color.rgb(128, 138, 151), true);
        liveEditHint.setPadding(2, 0, 2, 7);
        customizePreviewPanel.addView(liveEditHint);

        if ("Business Card".equals(editorTemplate)) {
            int dark = Color.rgb(24, 29, 36);
            int gold = Color.rgb(211, 187, 137);
            customizePreviewPanel.setBackground(shape(dark, 18));
            previewTopBar(customizePreviewPanel, appName.toUpperCase(), "•••", Color.WHITE, gold);
            LinearLayout profile = previewPanel(customizePreviewPanel, Color.rgb(39, 46, 55), 15, 16);
            profile.setBackground(gradient(Color.rgb(48, 55, 64), dark, 15));
            ImageView avatar = new ImageView(this);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatar.setBackground(shape(Color.rgb(65, 77, 91), 40));
            if (!customizeLogoUri.isEmpty()) {
                try { avatar.setImageURI(Uri.parse(customizeLogoUri)); } catch (Exception ignored) { avatar.setImageResource(R.drawable.logo_markim); }
            } else avatar.setImageResource(R.drawable.logo_markim);
            avatar.setOnClickListener(v -> pickCustomizerImage("logoUri"));
            avatar.setContentDescription("Tap to change profile photo");
            LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(76, 76);
            avatarParams.bottomMargin = 12;
            profile.addView(avatar, avatarParams);
            TextView profileName = previewText(appName, 21, Color.WHITE, true);
            profile.addView(profileName);
            bindTemplatePreviewEdit(profileName, "your name", "business");
            TextView profileRole = previewText(templateSectionContent(tagline, "professional title"), 11, Color.rgb(206, 198, 180), false);
            profile.addView(profileRole);
            bindTemplatePreviewEdit(profileRole, "professional title", "introduction");
            bindTemplatePreviewEdit(profile, "your name", "professional title", "introduction");
            View line = new View(this);
            line.setBackgroundColor(Color.rgb(88, 88, 82));
            LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(-1, 1);
            lineParams.topMargin = 13; lineParams.bottomMargin = 10;
            profile.addView(line, lineParams);
            previewAction(profile, "SAVE CONTACT  ↓", brandColor, Color.WHITE);
            previewSection(customizePreviewPanel, "CONNECT WITH ME", Color.WHITE);
            previewInfoRow(customizePreviewPanel, templatePreviewValue("email", "Email"), templatePreviewValue("email_address", "hello@example.com"), "↗", Color.rgb(39, 46, 55), Color.WHITE, Color.LTGRAY, gold);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "email", "contact");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("call_me", "Phone"), templatePreviewValue("phone_number", "+63 900 000 0000"), "↗", Color.rgb(39, 46, 55), Color.WHITE, Color.LTGRAY, gold);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "call me", "phone");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("visit_website", "Website"), templatePreviewValue("website_url", "yourwebsite.com"), "↗", Color.rgb(39, 46, 55), Color.WHITE, Color.LTGRAY, gold);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "visit website", "website");
        } else if ("Business Manager".equals(editorTemplate)) {
            int ink = Color.rgb(29, 43, 61);
            int blue = brandColor;
            customizePreviewPanel.setBackground(shape(Color.rgb(242, 246, 251), 18));
            previewTopBar(customizePreviewPanel, appName.toUpperCase(), "+  ADD", ink, blue);
            previewHeading(customizePreviewPanel, templateSectionTitle("Business Overview", "business overview"),
                    templateSectionContent(tagline, "business overview"), ink, Color.rgb(116, 128, 143));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 2), "business overview");
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "business overview");
            LinearLayout metrics = new LinearLayout(this);
            metrics.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams metricParams = new LinearLayout.LayoutParams(-1, -2);
            metricParams.topMargin = 9;
            customizePreviewPanel.addView(metrics, metricParams);
            previewStat(metrics, templatePreviewValue("revenue_summary", "₱84,500"), "Revenue", Color.WHITE, blue, Color.GRAY);
            bindTemplatePreviewEdit(metrics.getChildAt(0), "revenue summary", "sales records");
            previewStat(metrics, templatePreviewValue("recent_activity", "126"), "Orders", Color.WHITE, ink, Color.GRAY);
            bindTemplatePreviewEdit(metrics.getChildAt(1), "recent activity", "sales records");
            previewSection(customizePreviewPanel, "RECENT BUSINESS ACTIVITY", ink);
            previewInfoRow(customizePreviewPanel, templatePreviewValue("sales_records", templateSectionTitle("New sale #1048", "sales records", "add sale")),
                    templateSectionContent("Today  ·  Customer payment", "sales records", "add sale"), "+ ₱1,250",
                    Color.WHITE, ink, Color.GRAY, Color.rgb(36, 151, 105));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "sales records", "add sale");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("stock_levels", "Stock running low"), templatePreviewValue("add_inventory_item", "Inventory  ·  4 products need restock"), templatePreviewValue("stock_alert_count", "4 alerts"),
                    Color.rgb(255, 247, 232), ink, Color.GRAY, Color.rgb(184, 119, 35));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "stock levels", "add inventory item");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("customer_directory", "Customer directory"), templatePreviewValue("customer_details", "Manage customer records and contacts"), templatePreviewValue("customer_action", "OPEN"),
                    Color.WHITE, ink, Color.GRAY, blue);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "customer directory");
        } else if ("Simple Calculator".equals(editorTemplate)) {
            int dark = Color.rgb(17, 21, 29);
            customizePreviewPanel.setBackground(shape(dark, 18));
            previewTopBar(customizePreviewPanel, appName.toUpperCase(), "HISTORY", Color.WHITE, Color.rgb(119, 163, 232));
            TextView subtitle = previewText(tagline, 9, Color.rgb(145, 164, 193), false);
            customizePreviewPanel.addView(subtitle);
            LinearLayout display = previewPanel(customizePreviewPanel, Color.rgb(27, 35, 49), 14, 14);
            TextView zero = previewText("0", 34, Color.WHITE, true);
            zero.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            display.addView(zero, new LinearLayout.LayoutParams(-1, 62));
            String[][] keys = {{"AC", "±", "%", "÷"}, {"7", "8", "9", "×"}, {"4", "5", "6", "−"}, {"1", "2", "3", "+"}, {"⌫", "0", ".", "="}};
            for (int r = 0; r < keys.length; r++) {
                LinearLayout keyRow = new LinearLayout(this);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
                rowParams.topMargin = 6;
                customizePreviewPanel.addView(keyRow, rowParams);
                for (int c = 0; c < keys[r].length; c++) {
                    String key = keys[r][c];
                    TextView keyView = previewText(key, 16, Color.WHITE, true);
                    keyView.setGravity(Gravity.CENTER);
                    keyView.setBackground(shape(c == 3 ? brandColor : (r == 0 ? Color.rgb(58, 69, 87) : Color.rgb(34, 44, 60)), 10));
                    LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(0, 43, 1);
                    keyParams.setMargins(2, 0, 2, 0);
                    keyRow.addView(keyView, keyParams);
                }
            }
        } else if ("Inventory Manager".equals(editorTemplate)) {
            int ink = Color.rgb(29, 43, 61);
            int teal = brandColor;
            customizePreviewPanel.setBackground(shape(Color.rgb(244, 246, 249), 18));
            previewTopBar(customizePreviewPanel, appName.toUpperCase(), "+  ADD ITEM", ink, teal);
            previewHeading(customizePreviewPanel, templateSectionTitle("Inventory", "inventory overview"), templateSectionContent(tagline, "inventory overview"), ink, Color.rgb(116, 128, 143));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "inventory overview");
            addTemplateSectionImage(customizePreviewPanel, "product image", "product details");
            LinearLayout metrics = new LinearLayout(this);
            metrics.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams metricsParams = new LinearLayout.LayoutParams(-1, -2);
            metricsParams.topMargin = 9;
            customizePreviewPanel.addView(metrics, metricsParams);
            previewStat(metrics, templatePreviewValue("total_items", "248"), templateSectionTitle("Total items", "total items"), Color.WHITE, teal, Color.rgb(117, 128, 143));
            bindTemplatePreviewEdit(metrics.getChildAt(metrics.getChildCount() - 1), "total items");
            previewStat(metrics, templatePreviewValue("restock_alerts", "12"), templateSectionTitle("Restock alert", "restock alerts"), Color.rgb(255, 240, 218), Color.rgb(185, 111, 31), Color.rgb(145, 110, 71));
            bindTemplatePreviewEdit(metrics.getChildAt(metrics.getChildCount() - 1), "restock alerts", "restock list");
            previewSection(customizePreviewPanel, "STOCK STATUS", ink);
            previewInfoRow(customizePreviewPanel, templatePreviewValue("product_details", templateSectionTitle("Premium rice 25 kg", "product details", "product image")), templatePreviewValue("product_sku", templateSectionContent("SKU 0012  ·  Grocery", "product details", "product image")), templatePreviewValue("product_quantity", "86 pcs"), Color.WHITE, ink, Color.GRAY, teal);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "product details", "product image");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("restock_list", "Cooking oil 1 L"), "SKU 0028  ·  Reorder soon", "4 pcs", Color.rgb(255, 246, 231), ink, Color.GRAY, Color.rgb(190, 117, 35));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "restock list", "record restock");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("supplier_directory", "Canned goods bundle"), "SKU 0041  ·  Warehouse B", "128 pcs", Color.WHITE, ink, Color.GRAY, teal);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "supplier directory", "stock levels");
            previewPillRow(customizePreviewPanel, new String[]{"All stock", "Low stock", "Categories"}, Color.rgb(231, 235, 240), teal);
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "restock list", "stock levels");
        } else if ("Expense Tracker".equals(editorTemplate)) {
            int green = brandColor;
            customizePreviewPanel.setBackground(shape(Color.rgb(12, 29, 26), 18));
            previewTopBar(customizePreviewPanel, appName.toUpperCase(), "•••", Color.WHITE, Color.rgb(128, 190, 157));
            customizePreviewPanel.addView(previewText(tagline, 9, Color.rgb(153, 196, 174), false));
            LinearLayout balance = previewPanel(customizePreviewPanel, Color.rgb(25, 64, 53), 14, 15);
            balance.addView(previewText("TOTAL BALANCE", 8, Color.rgb(177, 218, 195), true));
            balance.addView(previewText(templatePreviewValue("current_balance", "₱42,680.50"), 27, Color.WHITE, true));
            balance.addView(previewText("↗  8.4% this month", 9, Color.rgb(141, 224, 177), true));
            bindTemplatePreviewEdit(balance, "current balance");
            previewPillRow(customizePreviewPanel, new String[]{"Week", "Month", "Year"}, Color.rgb(29, 54, 47), Color.rgb(117, 205, 159));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "monthly budgets", "spending breakdown");
            LinearLayout totals = new LinearLayout(this);
            totals.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams totalsParams = new LinearLayout.LayoutParams(-1, -2);
            totalsParams.topMargin = 9;
            customizePreviewPanel.addView(totals, totalsParams);
            previewStat(totals, templatePreviewValue("recent_transactions", "₱18,000"), "Income", Color.rgb(24, 47, 40), Color.rgb(112, 223, 164), Color.rgb(153, 182, 166));
            bindTemplatePreviewEdit(totals.getChildAt(totals.getChildCount() - 1), "recent transactions", "add transaction");
            previewStat(totals, templatePreviewValue("spending_breakdown", "₱6,420"), "Expenses", Color.rgb(24, 47, 40), Color.rgb(255, 164, 139), Color.rgb(153, 182, 166));
            bindTemplatePreviewEdit(totals.getChildAt(totals.getChildCount() - 1), "spending breakdown", "monthly budgets");
            previewSection(customizePreviewPanel, "RECENT TRANSACTIONS", Color.WHITE);
            previewInfoRow(customizePreviewPanel, templatePreviewValue("recent_transactions", templateSectionTitle("Grocery store", "recent transactions", "add transaction")), templatePreviewValue("transaction_details", templateSectionContent("Food  ·  Today", "recent transactions", "add transaction")), templatePreviewValue("transaction_amount", "− ₱850"), Color.rgb(24, 47, 40), Color.WHITE, Color.rgb(153, 182, 166), Color.rgb(255, 164, 139));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "recent transactions", "add transaction");
            previewInfoRow(customizePreviewPanel, templatePreviewValue("income_entry", "Monthly salary"), templatePreviewValue("income_details", "Income  ·  Nov 30"), templatePreviewValue("income_amount", "+ ₱18,000"), Color.rgb(24, 47, 40), Color.WHITE, Color.rgb(153, 182, 166), Color.rgb(112, 223, 164));
            bindTemplatePreviewEdit(customizePreviewPanel.getChildAt(customizePreviewPanel.getChildCount() - 1), "current balance", "expense reports");
        }
    }

    private void pickComponentImage(int index) {
        if (index < 0 || index >= editorSections.length()) return;
        pendingComponentImageIndex = index;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_COMPONENT_IMAGE_REQUEST);
    }

    private String copyComponentImageToInternalStorage(Uri source) throws Exception {
        File directory = new File(getFilesDir(), "component_images");
        if (!directory.exists() && !directory.mkdirs()) throw new java.io.IOException("Cannot create image storage folder");
        String extension = ".img";
        String mime = getContentResolver().getType(source);
        if (mime != null && mime.toLowerCase().contains("png")) extension = ".png";
        else if (mime != null && (mime.toLowerCase().contains("jpeg") || mime.toLowerCase().contains("jpg"))) extension = ".jpg";
        else if (mime != null && mime.toLowerCase().contains("webp")) extension = ".webp";
        File destination = new File(directory, "component_" + System.currentTimeMillis() + extension);
        try (InputStream input = getContentResolver().openInputStream(source);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) throw new java.io.IOException("Cannot open selected image");
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            output.flush();
        }
        return destination.getAbsolutePath();
    }

    private void pickCustomizerImage(String field) {
        pendingImageField = field;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (requestCode == PICK_COMPONENT_IMAGE_REQUEST) {
            try {
                String localPath = copyComponentImageToInternalStorage(uri);
                if (pendingComponentImageIndex >= 0 && pendingComponentImageIndex < editorSections.length()) {
                    JSONObject component = editorSections.optJSONObject(pendingComponentImageIndex);
                    if (component != null) {
                        component.put("imagePath", localPath);
                        renderEditorItems(false);
                        renderComponentPreview();
                        updateCustomizerPreview();
                        Toast.makeText(this, "Image added to component. Tap Save customization to keep it.", Toast.LENGTH_LONG).show();
                    }
                }
            } catch (Exception e) {
                Toast.makeText(this, "Could not save image: " + e.getMessage(), Toast.LENGTH_LONG).show();
            } finally {
                pendingComponentImageIndex = -1;
            }
        } else if (requestCode == PICK_IMAGE_REQUEST) {
            try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) { }
            if ("logoUri".equals(pendingImageField)) customizeLogoUri = uri.toString();
            else if ("heroUri".equals(pendingImageField)) customizeHeroUri = uri.toString();
            updateCustomizerPreview();
        } else if (requestCode == EXPORT_BACKUP_REQUEST) {
            writeProjectsBackup(uri);
        } else if (requestCode == IMPORT_BACKUP_REQUEST) {
            confirmRestoreProjectsBackup(uri);
        }
    }


    private void exportProjectsBackup() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "M4RK1M_App_Builder_Backup.json");
        startActivityForResult(intent, EXPORT_BACKUP_REQUEST);
    }

    private void chooseProjectsBackup() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        startActivityForResult(intent, IMPORT_BACKUP_REQUEST);
    }

    private void writeProjectsBackup(Uri uri) {
        try {
            JSONArray projects = new JSONArray(prefs.getString("projects", "[]"));
            JSONObject backup = new JSONObject();
            backup.put("format", "M4RK1M_APP_BUILDER_BACKUP");
            backup.put("backupVersion", 1);
            backup.put("appVersion", "0.8.4");
            backup.put("exportedAt", System.currentTimeMillis());
            backup.put("projects", projects);
            try (OutputStream output = getContentResolver().openOutputStream(uri);
                 OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
                if (output == null) throw new java.io.IOException("Unable to open destination");
                writer.write(backup.toString(2));
                writer.flush();
            }
            Toast.makeText(this, "Project backup exported", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Backup export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void confirmRestoreProjectsBackup(Uri uri) {
        new AlertDialog.Builder(this)
            .setTitle("Restore project backup?")
            .setMessage("This will replace every project currently saved on this device. Export a backup first if you want to keep them.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Restore", (dialog, which) -> restoreProjectsBackup(uri))
            .show();
    }

    private void restoreProjectsBackup(Uri uri) {
        try {
            StringBuilder content = new StringBuilder();
            try (InputStream input = getContentResolver().openInputStream(uri);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                if (input == null) throw new java.io.IOException("Unable to open backup file");
                String line;
                while ((line = reader.readLine()) != null) content.append(line);
            }
            JSONObject backup = new JSONObject(content.toString());
            if (!"M4RK1M_APP_BUILDER_BACKUP".equals(backup.optString("format"))) {
                throw new JSONException("This is not an M4RK1M App Builder backup file");
            }
            JSONArray projects = backup.optJSONArray("projects");
            if (projects == null) throw new JSONException("Backup does not contain a projects list");
            for (int i = 0; i < projects.length(); i++) {
                JSONObject project = projects.optJSONObject(i);
                if (project == null || project.optString("id", "").trim().isEmpty()
                        || project.optString("name", "").trim().isEmpty()) {
                    throw new JSONException("Backup contains an invalid project at item " + (i + 1));
                }
            }
            prefs.edit().putString("projects", projects.toString()).apply();
            Toast.makeText(this, "Restored " + projects.length() + " project(s)", Toast.LENGTH_LONG).show();
            showProjects();
        } catch (Exception e) {
            Toast.makeText(this, "Restore failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveCustomization() {
        String name = customizeName.getText().toString().trim();
        String tagline = customizeTagline.getText().toString().trim();
        if (name.isEmpty()) {
            customizeName.setError("Enter an app name");
            return;
        }
        try {
            JSONArray old = new JSONArray(prefs.getString("projects", "[]"));
            JSONArray updated = new JSONArray();
            boolean found = false;
            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.getJSONObject(i);
                String id = item.optString("id", String.valueOf(item.optLong("created", i)));
                if (activeProjectId.equals(id)) {
                    item.put("appName", name);
                    item.put("tagline", tagline);
                    item.put("primaryColor", customizePrimary);
                    item.put("logoUri", customizeLogoUri);
                    item.put("heroUri", customizeHeroUri);
                    item.put("appScreens", editorScreens);
                    item.put("appSections", editorSections);
                    item.put("templatePreviewValues", templatePreviewValues);
                    item.put("editorVersion", "0.9.0");
                    found = true;
                }
                updated.put(item);
            }
            if (!found) {
                Toast.makeText(this, "Project no longer exists", Toast.LENGTH_SHORT).show();
                showProjects();
                return;
            }
            prefs.edit().putString("projects", updated.toString()).apply();
            Toast.makeText(this, "Customization saved", Toast.LENGTH_SHORT).show();
            showProjects();
        } catch (JSONException e) {
            Toast.makeText(this, "Could not save customization", Toast.LENGTH_LONG).show();
        }
    }

    private void deleteProject(String name) {
        new AlertDialog.Builder(this)
            .setTitle("Delete project?")
            .setMessage("Delete " + name + " from this device?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete", (dialog, which) -> {
                try {
                    JSONArray old = new JSONArray(prefs.getString("projects", "[]"));
                    JSONArray next = new JSONArray();
                    for (int i = 0; i < old.length(); i++) {
                        JSONObject item = old.getJSONObject(i);
                        if (!item.optString("name", "").equals(name)) next.put(item);
                    }
                    prefs.edit().putString("projects", next.toString()).apply();
                    showProjects();
                } catch (JSONException e) {
                    Toast.makeText(this, "Could not update projects", Toast.LENGTH_SHORT).show();
                }
            }).show();
    }
}
