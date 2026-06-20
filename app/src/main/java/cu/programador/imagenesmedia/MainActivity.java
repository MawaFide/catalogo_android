package cu.programador.imagenesmedia;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int REQ_PICK_DB_FILE = 2001;
    private static final int NAVY = 0xFF0F172A;
    private static final int BLUE = 0xFF2563EB;
    private static final int CYAN = 0xFF06B6D4;
    private static final int GREEN = 0xFF22C55E;
    private static final int SLATE = 0xFF334155;
    private static final int LIGHT = 0xFFF8FAFC;

    private final List<ImageRecord> records = new ArrayList<>();
    private final Map<String, LinkedHashSet<String>> typesByCategory = new LinkedHashMap<>();

    private TextView status;
    private Spinner categorySpinner;
    private Spinner typeSpinner;
    private GridLayout grid;
    private final String[] categories = {"Películas", "Novelas", "Series"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(14), dp(14), dp(14));
        root.setBackground(gradient(0xFFEFF6FF, 0xFFF8FAFC, GradientDrawable.Orientation.TOP_BOTTOM, 0));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        hero.setBackground(gradient(NAVY, 0xFF1E3A8A, GradientDrawable.Orientation.LEFT_RIGHT, dp(24)));
        root.addView(hero, new LinearLayout.LayoutParams(-1, -2));

        TextView brand = new TextView(this);
        brand.setText("Catálogo_Express");
        brand.setTextSize(27);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setTextColor(0xFFFFFFFF);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        hero.addView(brand, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = new TextView(this);
        subtitle.setText("Tu catálogo visual de películas, novelas y series");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFFDCEEFB);
        subtitle.setPadding(0, dp(5), 0, dp(14));
        hero.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));

        Button load = new Button(this);
        load.setText("📂  Cargar archivo SQLite");
        load.setTextColor(0xFFFFFFFF);
        load.setTextSize(15);
        load.setTypeface(Typeface.DEFAULT_BOLD);
        load.setAllCaps(false);
        load.setBackground(gradient(BLUE, CYAN, GradientDrawable.Orientation.LEFT_RIGHT, dp(18)));
        load.setOnClickListener(v -> pickDatabaseFile());
        hero.addView(load, new LinearLayout.LayoutParams(-1, dp(54)));

        status = new TextView(this);
        status.setText("Selecciona imagenes_media.db generado por la app desktop.");
        status.setTextColor(SLATE);
        status.setTextSize(14);
        status.setPadding(dp(14), dp(12), dp(14), dp(12));
        status.setBackground(round(0xFFFFFFFF, dp(16), 0xFFE2E8F0));
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.setMargins(0, dp(12), 0, dp(12));
        root.addView(status, statusLp);

        LinearLayout filters = new LinearLayout(this);
        filters.setOrientation(LinearLayout.VERTICAL);
        filters.setPadding(dp(14), dp(14), dp(14), dp(14));
        filters.setBackground(round(0xFFFFFFFF, dp(18), 0xFFE2E8F0));
        root.addView(filters, new LinearLayout.LayoutParams(-1, -2));

        TextView filterTitle = new TextView(this);
        filterTitle.setText("Filtros del catálogo");
        filterTitle.setTextColor(NAVY);
        filterTitle.setTextSize(16);
        filterTitle.setTypeface(Typeface.DEFAULT_BOLD);
        filterTitle.setPadding(0, 0, 0, dp(8));
        filters.addView(filterTitle);

        categorySpinner = new Spinner(this);
        categorySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories));
        filters.addView(categorySpinner, new LinearLayout.LayoutParams(-1, dp(48)));

        typeSpinner = new Spinner(this);
        LinearLayout.LayoutParams typeLp = new LinearLayout.LayoutParams(-1, dp(48));
        typeLp.setMargins(0, dp(8), 0, 0);
        filters.addView(typeSpinner, typeLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setPadding(0, dp(10), 0, 0);
        grid = new GridLayout(this);
        grid.setColumnCount(2);
        grid.setPadding(0, dp(10), 0, 0);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { refreshTypesAndImages(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        typeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { showImages(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        refreshTypesAndImages();
        loadSavedDatabaseIfExists();
    }

    private void pickDatabaseFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, REQ_PICK_DB_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_DB_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;
            try {
                getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) { }
            loadDatabaseFile(uri);
        }
    }

    private void loadDatabaseFile(Uri dbUri) {
        try {
            File dbFile = savedDatabaseFile();
            try (InputStream in = getContentResolver().openInputStream(dbUri); FileOutputStream out = new FileOutputStream(dbFile)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            loadDatabaseFromFile(dbFile, true);
        } catch (Exception e) {
            showDatabaseError("No pude cargar el archivo SQLite: " + e.getMessage());
        }
    }

    private void loadSavedDatabaseIfExists() {
        File dbFile = savedDatabaseFile();
        if (dbFile.exists() && dbFile.length() > 0) {
            try {
                loadDatabaseFromFile(dbFile, false);
            } catch (Exception e) {
                showDatabaseError("No pude abrir la base guardada. Selecciona el archivo otra vez.");
            }
        }
    }

    private File savedDatabaseFile() {
        return new File(getFilesDir(), "catalogo_express.db");
    }

    private void loadDatabaseFromFile(File dbFile, boolean importedNow) throws Exception {
        records.clear();
        typesByCategory.clear();

        SQLiteDatabase db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
        try (Cursor c = db.rawQuery("SELECT categoria, tipo, archivo, imagen_blob FROM imagenes ORDER BY categoria, tipo, archivo", null)) {
            while (c.moveToNext()) {
                ImageRecord rec = new ImageRecord(c.getString(0), c.getString(1), c.getString(2), c.getBlob(3));
                records.add(rec);
                typesByCategory.computeIfAbsent(rec.category, k -> new LinkedHashSet<>()).add(rec.type);
            }
        } finally {
            db.close();
        }

        status.setText((importedNow ? "✅ Catálogo importado y guardado: " : "✅ Catálogo cargado automáticamente: ") + records.size() + " imágenes listas.");
        status.setTextColor(0xFF14532D);
        status.setBackground(round(0xFFECFDF5, dp(16), 0xFFBBF7D0));
        refreshTypesAndImages();
    }

    private void showDatabaseError(String message) {
        status.setText(message);
        status.setTextColor(0xFF7F1D1D);
        status.setBackground(round(0xFFFEF2F2, dp(16), 0xFFFECACA));
        toast("Error cargando imagenes_media.db");
    }

    private void refreshTypesAndImages() {
        String category = selected(categorySpinner);
        Set<String> types = typesByCategory.get(category);
        ArrayList<String> values = new ArrayList<>();
        values.add("Todos los tipos");
        if (types != null) values.addAll(types);
        typeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, values));
        showImages();
    }

    private void showImages() {
        if (grid == null) return;
        grid.removeAllViews();
        String category = selected(categorySpinner);
        String type = selected(typeSpinner);
        int shown = 0;
        for (ImageRecord rec : records) {
            if (!rec.category.equals(category)) continue;
            if (type != null && !type.equals("Todos los tipos") && !rec.type.equals(type)) continue;
            addImageCard(rec);
            shown++;
        }
        if (records.isEmpty()) addMessage("Carga primero el archivo imagenes_media.db.");
        else if (shown == 0) addMessage("No hay imágenes para esta selección.");
    }

    private void addImageCard(ImageRecord rec) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(8), dp(8), dp(8), dp(10));
        card.setBackground(round(0xFFFFFFFF, dp(18), 0xFFE2E8F0));
        if (android.os.Build.VERSION.SDK_INT >= 21) card.setElevation(dp(3));

        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = (getResources().getDisplayMetrics().widthPixels - dp(52)) / 2;
        lp.setMargins(dp(4), dp(4), dp(4), dp(12));
        card.setLayoutParams(lp);

        ImageView img = new ImageView(this);
        img.setBackground(round(0xFFE2E8F0, dp(14), 0x00000000));
        img.setScaleType(ImageView.ScaleType.CENTER_CROP);
        card.addView(img, new LinearLayout.LayoutParams(-1, dp(150)));
        if (rec.imageBytes != null && rec.imageBytes.length > 0) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(rec.imageBytes, 0, rec.imageBytes.length);
            img.setImageBitmap(bitmap);
        }

        TextView chip = new TextView(this);
        chip.setText(rec.type);
        chip.setTextSize(11);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextColor(0xFFFFFFFF);
        chip.setPadding(dp(8), dp(3), dp(8), dp(3));
        chip.setBackground(round(GREEN, dp(20), 0));
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(-2, -2);
        chipLp.setMargins(0, dp(8), 0, dp(4));
        card.addView(chip, chipLp);

        TextView label = new TextView(this);
        label.setText(rec.file);
        label.setTextSize(12);
        label.setTextColor(SLATE);
        label.setMaxLines(2);
        card.addView(label);
        grid.addView(card);
    }

    private void addMessage(String text) {
        TextView msg = new TextView(this);
        msg.setText("✨ " + text);
        msg.setTextSize(16);
        msg.setTextColor(0xFF475569);
        msg.setPadding(dp(16), dp(18), dp(16), dp(18));
        msg.setBackground(round(0xFFFFFFFF, dp(18), 0xFFE2E8F0));
        grid.addView(msg, new GridLayout.LayoutParams());
    }

    private GradientDrawable gradient(int start, int end, GradientDrawable.Orientation orientation, int radius) {
        GradientDrawable drawable = new GradientDrawable(orientation, new int[]{start, end});
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private GradientDrawable round(int color, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeColor != 0) drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private String selected(Spinner spinner) {
        return spinner == null || spinner.getSelectedItem() == null ? null : spinner.getSelectedItem().toString();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String text) { Toast.makeText(this, text, Toast.LENGTH_LONG).show(); }

    private static class ImageRecord {
        String category;
        String type;
        String file;
        byte[] imageBytes;
        ImageRecord(String category, String type, String file, byte[] imageBytes) {
            this.category = category;
            this.type = type;
            this.file = file;
            this.imageBytes = imageBytes;
        }
    }
}
