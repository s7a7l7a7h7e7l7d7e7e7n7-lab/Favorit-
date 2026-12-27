package com.example.favorit;

/**
 * كلاس نموذج البيانات (Data Model Class - POJO)
 * يمثل هذا الكلاس تمثيلاً لبيانات العنصر المفضل الواحد داخل التطبيق وفي قاعدة البيانات.
 * يحتوي على جميع الحقول الخصائص والدوال المتعلقة بالوصول والتعديل (Getters & Setters).
 */
public class FavoriteItem {

    // المعرف الفريد للعنصر في قاعدة البيانات (Primary Key)
    private long id;

    // عنوان العنصر المفضل (مثل: اسم الموقع، المكان، أو عنوان الملاحظة)
    private String title;

    // التفاصيل أو الرابط (مثل: URL أو وصف المكان أو نص الملاحظة)
    private String details;

    // تصنيف العنصر (روابط LINKS / أماكن PLACES / ملاحظات NOTES / أخرى OTHERS)
    private String category;

    // الطابع الزمني بوقت الإضافة بالميللي ثانية (Timestamp)
    private long timestamp;

    // حالة المفضلة (مفضل true / غير مفضل false)
    private boolean isFavorite;

    // حالة التثبيت (مثبت true / غير مثبت false)
    private boolean isPinned;

    /**
     * المشيد الكامل (Constructor) - يستخدم عند قراءة البيانات الموجودة مسبقاً من قاعدة البيانات
     * 
     * @param id المعرف الفريد
     * @param title العنوان
     * @param details التفاصيل أو الرابط
     * @param category التصنيف
     * @param timestamp وقت الإضافة
     * @param isFavorite حالة التفضيل
     * @param isPinned حالة التثبيت
     */
    public FavoriteItem(long id, String title, String details, String category, long timestamp, boolean isFavorite, boolean isPinned) {
        this.id = id;
        this.title = title;
        this.details = details;
        this.category = category;
        this.timestamp = timestamp;
        this.isFavorite = isFavorite;
        this.isPinned = isPinned;
    }

    public FavoriteItem(long id, String title, String details, String category, long timestamp, boolean isFavorite) {
        this(id, title, details, category, timestamp, isFavorite, false);
    }

    /**
     * مشيد ثانوي (Overloaded Constructor) - يستخدم عند إضافة عنصر جديد قبل حفظه في قاعدة البيانات (بدون ID)
     * 
     * @param title العنوان
     * @param details التفاصيل
     * @param category التصنيف
     * @param timestamp وقت الإضافة
     * @param isFavorite حالة التفضيل
     * @param isPinned حالة التثبيت
     */
    public FavoriteItem(String title, String details, String category, long timestamp, boolean isFavorite, boolean isPinned) {
        this(-1, title, details, category, timestamp, isFavorite, isPinned);
    }

    public FavoriteItem(String title, String details, String category, long timestamp, boolean isFavorite) {
        this(-1, title, details, category, timestamp, isFavorite, false);
    }

    // --- دال القراءة والتعديل (Getters and Setters) ---

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public boolean isPinned() {
        return isPinned;
    }

    public void setPinned(boolean pinned) {
        isPinned = pinned;
    }
}
