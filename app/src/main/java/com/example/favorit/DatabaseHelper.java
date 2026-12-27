package com.example.favorit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * كلاس إدارة قاعدة البيانات المحلية (SQLite Database Helper)
 * يرث من Class SQLiteOpenHelper ويتولى عمليات إنشائها، تحديث هيكلها،
 * وإجراء عمليات CRUD (Insert, Read, Update, Delete) والفلترة والبحث.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // اسم قاعدة البيانات ورقم الإصدار
    private static final String DATABASE_NAME = "favorites.db";
    private static final int DATABASE_VERSION = 2;

    // اسم الجدول في قاعدة البيانات
    public static final String TABLE_FAVORITES = "favorites";

    // أسماء الأعمدة في الجدول
    public static final String COLUMN_ID = "id";                // الرقم التعريفي (Primary Key)
    public static final String COLUMN_TITLE = "title";          // العنوان
    public static final String COLUMN_DETAILS = "details";      // التفاصيل أو الرابط
    public static final String COLUMN_CATEGORY = "category";    // تصنيف العنصر
    public static final String COLUMN_TIMESTAMP = "timestamp";  // وقت الإضافة
    public static final String COLUMN_IS_FAVORITE = "is_favorite"; // حالة التفضيل (1 مفضل / 0 غير مفضل)
    public static final String COLUMN_IS_PINNED = "is_pinned";     // حالة التثبيت (1 مثبت / 0 غير مثبت)

    /**
     * المشيد (Constructor) لقاعدة البيانات
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * يتم استدعاؤها لمرة واحدة فقط عند إنشاء قاعدة البيانات لأول مرة على الجهاز
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // نص جملة SQL لإنشاء جدول المفضلات
        String CREATE_TABLE = "CREATE TABLE " + TABLE_FAVORITES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT NOT NULL, " +
                COLUMN_DETAILS + " TEXT, " +
                COLUMN_CATEGORY + " TEXT NOT NULL, " +
                COLUMN_TIMESTAMP + " INTEGER, " +
                COLUMN_IS_FAVORITE + " INTEGER DEFAULT 1, " +
                COLUMN_IS_PINNED + " INTEGER DEFAULT 0)";
        db.execSQL(CREATE_TABLE);
    }

    /**
     * يتم استدعاؤها عند تغيير رقم إصدار قاعدة البيانات (DATABASE_VERSION)
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_FAVORITES + " ADD COLUMN " + COLUMN_IS_PINNED + " INTEGER DEFAULT 0");
        } else {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
            onCreate(db);
        }
    }

    /**
     * إضافة عنصر مفضل جديد إلى قاعدة البيانات (Create Operation)
     * 
     * @param item كائن FavoriteItem يحتوي البيانات المراد إضافتها
     * @return رقم الـ ID للسطر المضاف
     */
    public long insertItem(FavoriteItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_DETAILS, item.getDetails());
        values.put(COLUMN_CATEGORY, item.getCategory());
        values.put(COLUMN_TIMESTAMP, item.getTimestamp());
        values.put(COLUMN_IS_FAVORITE, item.isFavorite() ? 1 : 0);
        values.put(COLUMN_IS_PINNED, item.isPinned() ? 1 : 0);

        long id = db.insert(TABLE_FAVORITES, null, values);
        db.close(); // إغلاق الاتصال بقاعدة البيانات لتوفير الموارد
        return id;
    }

    /**
     * تحديث بيانات عنصر موجود مسبقاً (Update Operation)
     * 
     * @param item العنصر بعد التعديل
     * @return عدد الأسطر التي تم تحديثها
     */
    public int updateItem(FavoriteItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_DETAILS, item.getDetails());
        values.put(COLUMN_CATEGORY, item.getCategory());
        values.put(COLUMN_IS_FAVORITE, item.isFavorite() ? 1 : 0);
        values.put(COLUMN_IS_PINNED, item.isPinned() ? 1 : 0);

        int rows = db.update(TABLE_FAVORITES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(item.getId())});
        db.close();
        return rows;
    }

    /**
     * تحديث حالة النجمة/التفضيل فقط بسرعة
     * 
     * @param id رقم العنصر
     * @param isFavorite حالة التفضيل الجديدة
     */
    public void updateFavoriteStatus(long id, boolean isFavorite) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_FAVORITE, isFavorite ? 1 : 0);
        db.update(TABLE_FAVORITES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * تحديث حالة التثبيت بسرعة
     * 
     * @param id رقم العنصر
     * @param isPinned حالة التثبيت الجديدة
     */
    public void updatePinnedStatus(long id, boolean isPinned) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_IS_PINNED, isPinned ? 1 : 0);
        db.update(TABLE_FAVORITES, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * حذف عنصر من قاعدة البيانات (Delete Operation)
     * 
     * @param id رقم العنصر المراد حذفه
     */
    public void deleteItem(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FAVORITES, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /**
     * جلب العناصر المفلترة والمبحوث عنها مع حماية الاستعلام (Read & Filter Operation)
     * 
     * @param categoryFilter التصنيف المحدد لفلترة العناصر (أو ALL/الكل)
     * @param searchQuery نص البحث الذي أدخله المستخدم
     * @return قائمة بعناصر المفضلات المطابقة للشرط
     */
    public List<FavoriteItem> getFilteredItems(String categoryFilter, String searchQuery) {
        List<FavoriteItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // بناء استعلام SQL ديناميكي بحسب خيارات الفلترة والبحث
        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_FAVORITES + " WHERE 1=1");
        List<String> argsList = new ArrayList<>();

        // شرط الفلترة حسب التصنيف
        if (
                categoryFilter != null
                && !categoryFilter.isEmpty()
                && !categoryFilter.equalsIgnoreCase("ALL")
                && !categoryFilter.equalsIgnoreCase("الكل")) {

            if (categoryFilter.equalsIgnoreCase("LINKS") || categoryFilter.equalsIgnoreCase("روابط")) {
                query.append(" AND (").append(COLUMN_CATEGORY).append(" = 'LINKS' OR ").append(COLUMN_CATEGORY).append(" = 'روابط')");
            } else if (categoryFilter.equalsIgnoreCase("PLACES") || categoryFilter.equalsIgnoreCase("أماكن")) {
                query.append(" AND (").append(COLUMN_CATEGORY).append(" = 'PLACES' OR ").append(COLUMN_CATEGORY).append(" = 'أماكن')");
            } else if (categoryFilter.equalsIgnoreCase("NOTES") || categoryFilter.equalsIgnoreCase("ملاحظات")) {
                query.append(" AND (").append(COLUMN_CATEGORY).append(" = 'NOTES' OR ").append(COLUMN_CATEGORY).append(" = 'ملاحظات')");
            } else if (categoryFilter.equalsIgnoreCase("OTHERS") || categoryFilter.equalsIgnoreCase("أخرى")) {
                query.append(" AND (").append(COLUMN_CATEGORY).append(" = 'OTHERS' OR ").append(COLUMN_CATEGORY).append(" = 'أخرى')");
            } else {
                query.append(" AND ").append(COLUMN_CATEGORY).append(" = ?");
                argsList.add(categoryFilter);
            }
        }

        // شرط البحث في العنوان والتفاصيل
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            query.append(" AND (").append(COLUMN_TITLE).append(" LIKE ? OR ")
                 .append(COLUMN_DETAILS).append(" LIKE ?)");
            String searchPattern = "%" + searchQuery.trim() + "%";
            argsList.add(searchPattern);
            argsList.add(searchPattern);
        }

        // ترتيب النتائج: المثبت أولاً، ثم حسب الأحدث إضافتاً
        query.append(" ORDER BY ").append(COLUMN_IS_PINNED).append(" DESC, ").append(COLUMN_TIMESTAMP).append(" DESC");

        String[] args = argsList.toArray(new String[0]);
        // تنفيذ الاستعلام وقراءة البيانات باستخدام Cursor
        Cursor cursor = db.rawQuery(query.toString(), args);

        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String details = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DETAILS));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP));
                boolean isFavorite = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_FAVORITE)) == 1;
                boolean isPinned = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_PINNED)) == 1;

                list.add(new FavoriteItem(id, title, details, category, timestamp, isFavorite, isPinned));
            } while (cursor.moveToNext());
        }
        cursor.close(); // إغلاق الـ Cursor
        db.close();     // إغلاق قاعدة البيانات

        return list;
    }
}
