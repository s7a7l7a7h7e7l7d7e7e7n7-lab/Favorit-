package com.example.favorit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.favorit.databinding.ActivityMainBinding;
import com.example.favorit.databinding.DialogAddEditFavoriteBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.Locale;

/**
 * الشاشة الرئيسية للتطبيق (Main Activity)
 * تمثل واجهة المستخدم المركزية لعرض المفضلات، الفلترة حسب التصنيف، البحث اللحظي،
 * إضافة وتعديل وحذف العناصر، وتبديل لغة التطبيق بلمسة واحدة.
 */
public class MainActivity extends AppCompatActivity implements FavoritesAdapter.OnFavoriteActionListener {

    // كائن ViewBinding للشاشة الرئيسية
    private ActivityMainBinding binding;

    // كائن التعامل مع قاعدة البيانات
    private DatabaseHelper dbHelper;

    // محول قائمة المفضلات
    private FavoritesAdapter adapter;

    // متغيرات لحفظ حالة الفلترة المحددة والبحث الحالي
    private String selectedCategory = "ALL";
    private String searchQuery = "";

    /**
     * دالة بدء الدورة الحياتية للشاشة (Activity Lifecycle - onCreate)
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // تمكين تصميم الشاشة الكامل الممتد للحواف (Edge-to-Edge)
        EdgeToEdge.enable(this);

        // ربط واجهة المستخدم باستخدام ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // مراعاة الحواف وشريط النظام علوياً وسفلياً (Window Insets)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // تهيئة كائن قاعدة البيانات
        dbHelper = new DatabaseHelper(this);

        // تهيئة وإعداد مكونات واجهة المستخدم
        setupRecyclerView();
        setupSearch();
        setupCategoryFilters();
        setupLanguageToggle();
        setupThemeToggle();
        setupFab();

        // إدراج بيانات تجريبية لأول مرة إذا كانت قاعدة البيانات فارغة
        insertInitialSampleDataIfEmpty();

        // تحميل وعرض البيانات
        loadData();
    }

    /**
     * إعداد RecyclerView وتحديد LayoutManager والربط بالمحول (Adapter)
     */
    private void setupRecyclerView() {
        adapter = new FavoritesAdapter(this);
        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        binding.rvFavorites.setAdapter(adapter);
    }

    /**
     * إعداد حقل البحث وسماع التغييرات النصية لحظياً (Live Search)
     */
    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString() : "";
                // إظهار زر إزالة البحث عندما يكون هناك نص مدخل
                if (!searchQuery.isEmpty()) {
                    binding.btnClearSearch.setVisibility(View.VISIBLE);
                } else {
                    binding.btnClearSearch.setVisibility(View.GONE);
                }
                loadData(); // إعادة تحميل القائمة المفلترة فورياً
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // حدث الضغط على زر مسح البحث
        binding.btnClearSearch.setOnClickListener(v -> {
            binding.etSearch.setText("");
            searchQuery = "";
            binding.btnClearSearch.setVisibility(View.GONE);
            loadData();
        });
    }

    /**
     * إعداد زر تبديل اللغة الفوري داخل التطبيق (Language Switcher Button)
     * يستبدل اللغة الحالية (العربية <-> الإنجليزية) باستخدام API اللغات لـ AppCompatDelegate
     */
    private void setupLanguageToggle() {
        binding.btnLanguage.setOnClickListener(v -> {
            LocaleListCompat currentLocales = AppCompatDelegate.getApplicationLocales();
            String currentLang = (!currentLocales.isEmpty() && currentLocales.get(0) != null)
                    ? currentLocales.get(0).getLanguage()
                    : Locale.getDefault().getLanguage();

            if (currentLang.startsWith("ar")) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"));
            } else {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ar"));
            }
        });
    }

    /**
     * إعداد زر التبديل الفوري بين الوضع العادي والوضع الليلي (Theme Switcher Button)
     */
    private void setupThemeToggle() {
        binding.btnThemeToggle.setOnClickListener(v -> {
            int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
        });
    }

    /**
     * إعداد أزرار التصفية والفلترة (Category Filter Chips)
     */
    private void setupCategoryFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds == null || checkedIds.isEmpty()) {
                selectedCategory = "ALL";
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.filterLink) {
                    selectedCategory = "LINKS";
                } else if (id == R.id.filterPlace) {
                    selectedCategory = "PLACES";
                } else if (id == R.id.filterNote) {
                    selectedCategory = "NOTES";
                } else if (id == R.id.filterOther) {
                    selectedCategory = "OTHERS";
                } else {
                    selectedCategory = "ALL";
                }
            }
            loadData(); // إعادة تحميل القائمة بحسب التصنيف الجديد
        });
    }

    /**
     * إعداد الزر العائم لإضافة عنصر جديد (Floating Action Button - FAB)
     */
    private void setupFab() {
        binding.fabAdd.setOnClickListener(v -> showAddOrEditDialog(null));
    }

    /**
     * إضافة بيانات توضيحية أولية فقط عند تشغيل التطبيق لأول مرة وملاحظة فارغية القائمة
     */
    private void insertInitialSampleDataIfEmpty() {
        List<FavoriteItem> currentItems = dbHelper.getFilteredItems("ALL", "");
        if (currentItems.isEmpty()) {
            long now = System.currentTimeMillis();
            dbHelper.insertItem(new FavoriteItem("Google Search Engine", "https://www.google.com", "LINKS", now, true, false));
            dbHelper.insertItem(new FavoriteItem("Burj Khalifa - Dubai", "One of the most beautiful landmarks to visit", "PLACES", now - 3600000, true, false));
            dbHelper.insertItem(new FavoriteItem("Weekly Goals", "1. Finish app development\n2. Read a new book\n3. Exercise", "NOTES", now - 7200000, false, true));
        }
    }

    /**
     * دالة جلب البيانات من قاعدة البيانات وإعادة تحديث الواجهة والعداد وحالة الشاشة الفارغة
     */
    private void loadData() {
        List<FavoriteItem> list = dbHelper.getFilteredItems(selectedCategory, searchQuery);
        adapter.setItems(list);

        // تحديث نص عداد العناصر الإجمالي
        String countText = getString(R.string.total_items, list.size());
        binding.tvCount.setText(countText);

        // إظهار واجهة Empty State إذا لم توجد عناصر
        if (list.isEmpty()) {
            binding.layoutEmpty.setVisibility(View.VISIBLE);
            binding.rvFavorites.setVisibility(View.GONE);
        } else {
            binding.layoutEmpty.setVisibility(View.GONE);
            binding.rvFavorites.setVisibility(View.VISIBLE);
        }
    }

    /**
     * إظهار نافذة الحوار الفرعية (Custom Dialog) لإضافة عنصر جديد أو تعديل عنصر حالي
     * 
     * @param itemToEdit العنصر المراد تعديله، أو null في حال كانت العملية إضافة عنصر جديد
     */
    private void showAddOrEditDialog(FavoriteItem itemToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        DialogAddEditFavoriteBinding dialogBinding = DialogAddEditFavoriteBinding.inflate(LayoutInflater.from(this));
        builder.setView(dialogBinding.getRoot());

        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        boolean isEdit = (itemToEdit != null);
        if (isEdit) {
            // حالة التعديل
            dialogBinding.tvDialogTitle.setText(R.string.edit_favorite);
            dialogBinding.etTitle.setText(itemToEdit.getTitle());
            dialogBinding.etDetails.setText(itemToEdit.getDetails());
            dialogBinding.cbPin.setChecked(itemToEdit.isPinned());

            String category = itemToEdit.getCategory();
            if (category == null) category = "OTHERS";

            if (category.equalsIgnoreCase("روابط") || category.equalsIgnoreCase("LINKS") || category.equalsIgnoreCase("cat_link")) {
                dialogBinding.chipLink.setChecked(true);
            } else if (category.equalsIgnoreCase("أماكن") || category.equalsIgnoreCase("PLACES") || category.equalsIgnoreCase("cat_place")) {
                dialogBinding.chipPlace.setChecked(true);
            } else if (category.equalsIgnoreCase("ملاحظات") || category.equalsIgnoreCase("NOTES") || category.equalsIgnoreCase("cat_note")) {
                dialogBinding.chipNote.setChecked(true);
            } else {
                dialogBinding.chipOther.setChecked(true);
            }
        } else {
            // حالة الإضافة
            dialogBinding.tvDialogTitle.setText(R.string.add_favorite);
            dialogBinding.cbPin.setChecked(false);
        }

        // إلغاء النافذة
        dialogBinding.btnCancel.setOnClickListener(v -> dialog.dismiss());

        // حفظ البيانات
        dialogBinding.btnSave.setOnClickListener(v -> {
            String title = dialogBinding.etTitle.getText() != null ? dialogBinding.etTitle.getText().toString().trim() : "";
            String details = dialogBinding.etDetails.getText() != null ? dialogBinding.etDetails.getText().toString().trim() : "";

            // التحقق من الحقول المطلوبة
            if (title.isEmpty()) {
                dialogBinding.inputLayoutTitle.setError(getString(R.string.error_empty_title));
                return;
            } else {
                dialogBinding.inputLayoutTitle.setError(null);
            }

            // تحديد التصنيف المحدد من ChipGroup
            String category;
            int checkedChipId = dialogBinding.chipGroupCategory.getCheckedChipId();
            if (checkedChipId == R.id.chipPlace) {
                category = "PLACES";
            } else if (checkedChipId == R.id.chipNote) {
                category = "NOTES";
            } else if (checkedChipId == R.id.chipOther) {
                category = "OTHERS";
            } else {
                category = "LINKS";
            }

            boolean isPinned = dialogBinding.cbPin.isChecked();

            if (isEdit) {
                // تنفيذ التحديث في قاعدة البيانات
                itemToEdit.setTitle(title);
                itemToEdit.setDetails(details);
                itemToEdit.setCategory(category);
                itemToEdit.setPinned(isPinned);
                dbHelper.updateItem(itemToEdit);
                Snackbar.make(binding.getRoot(), R.string.item_updated, Snackbar.LENGTH_SHORT).show();
            } else {
                // تنفيذ الإضافة إلى قاعدة البيانات
                FavoriteItem newItem = new FavoriteItem(title, details, category, System.currentTimeMillis(), true, isPinned);
                dbHelper.insertItem(newItem);
                Snackbar.make(binding.getRoot(), R.string.item_added, Snackbar.LENGTH_SHORT).show();
            }

            dialog.dismiss();
            loadData(); // إعادة جلب البيانات لتحديث الواجهة
        });

        dialog.show();
    }

    // --- تنفيذ دال واجهة المستمع للأحداث (OnFavoriteActionListener Implementation) ---

    /**
     * حدث التبديل السريع للنجمة/المفضلة
     */
    @Override
    public void onStarToggle(FavoriteItem item, int position) {
        boolean newStatus = !item.isFavorite();
        item.setFavorite(newStatus);
        dbHelper.updateFavoriteStatus(item.getId(), newStatus);
        loadData();
    }

    /**
     * حدث التبديل السريع للتثبيت
     */
    @Override
    public void onPinToggle(FavoriteItem item, int position) {
        boolean newStatus = !item.isPinned();
        item.setPinned(newStatus);
        dbHelper.updatePinnedStatus(item.getId(), newStatus);
        loadData();
        int messageRes = newStatus ? R.string.item_pinned : R.string.item_unpinned;
        Snackbar.make(binding.getRoot(), messageRes, Snackbar.LENGTH_SHORT).show();
    }

    /**
     * حدث فتح الرابط باستخدام Implicit Intent لفتح المتصفح الخارجي
     */
    @Override
    public void onOpenLink(FavoriteItem item) {
        String url = item.getDetails() != null ? item.getDetails().trim() : "";
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.cant_open_link, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * حدث المشاركة باستخدام Implicit Intent لإرسال نص العنصر إلى التطبيقات الأخرى
     */
    @Override
    public void onShare(FavoriteItem item) {
        String shareText = item.getTitle() + "\n" + (item.getDetails() != null ? item.getDetails() : "");
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share)));
    }

    /**
     * حدث التعديل على العنصر
     */
    @Override
    public void onEdit(FavoriteItem item) {
        showAddOrEditDialog(item);
    }

    /**
     * حدث الحذف مع إظهار نافذة تأكيد قبل التنفيذ (Confirmation Dialog)
     */
    @Override
    public void onDelete(FavoriteItem item) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_msg)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    dbHelper.deleteItem(item.getId());
                    loadData();
                    Snackbar.make(binding.getRoot(), R.string.item_deleted, Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
