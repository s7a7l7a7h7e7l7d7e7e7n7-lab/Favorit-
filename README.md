# 📱 تطبيق مفضلات (Favorit)

تطبيق أندرويد متكامل وأنيق لإدارة وحفظ المفضلات الشخصية (الروابط الشبكية، الأماكن، الملاحظات والأفكار، والعناصر الأخرى) مع دعم كامل للغة العربية والإنجليزية، الوضع الليلي، البحث اللحظي، وتثبيت الملاحظات المهمة في الأعلى.

---

## 🌟 الميزات الرئيسية (Key Features)

- 📌 **ميزة تثبيت الملاحظات والعناصر (Pinning Feature):**
  تثبيت العناصر والملاحظات الهامة في أعلى القائمة لضمان الوصول السريع إليها دائماً.

- ⭐ **إدارة المفضلات (Favorites Management):**
  إضافة، تعديل، حذف، وتمييز العناصر بنجمة المفضلة.

- 🏷️ **تصنيف تفاعلي (Interactive Categories):**
  تصنيف العناصر إلى:
  - 🔗 **روابط (Links)**
  - 📍 **أماكن (Places)**
  - 📝 **ملاحظات (Notes)**
  - 🔖 **أخرى (Others)**
  مع إمكانية الفلترة السريعة بحسب التصنيف عبر شريط الأزرار (ChipGroup).

- 🔍 **البحث اللحظي (Live Search):**
  البحث الفوري المباشر داخل عناوين وتفاصيل العناصر أثناء الكتابة مع زر مسح سريع.

- 🌐 **دعم كامل لـ التدويل وتغيير اللغة (Multi-language Support):**
  التبديل بين **اللغة العربية** و **اللغة الإنجليزية** بضغطة زر واحدة ودون الحاجة لإعادة تشغيل الجهاز (باستخدام `AppCompatDelegate.setApplicationLocales`).

- 🌙 **الوضع الليلي والنهاري (Dark & Light Mode):**
  دعم الوضع الداكن والتكيف التلقائي مع ألوان مريحة للعين في كلا الوضعين.

- 🔗 **الفتح الذكي للروابط (Smart URL Launcher):**
  التعرف التلقائي على الروابط في التفاصيل وإتاحة زر "فتح الرابط" للمعاينة في المتصفح الخارجي.

- 📤 **مشاركة المحتوى (Share Option):**
  مشاركة تفاصيل الملاحظة أو الرابط بسهولة مع التطبيقات الأخرى.

- 💾 **تخزين محلي آمن (Offline SQLite Storage):**
  جميع البيانات تُحفظ محلياً على الجهاز بدون الحاجة للاتصال بالإنترنت.

---

## 🏗️ هيكلية المشروع والتصميم (Architecture & Project Structure)

تم بناء التطبيق باستخدام لغة **Java** واتباع أفضل الممارسات في تطوير تطبيقات الأندرويد modern Android patterns.

```text
Favorit/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/favorit/
│   │   │   │   ├── MainActivity.java          # الشاشة الرئيسية والتحكم بالأحداث والنوافذ المنبثقة
│   │   │   │   ├── FavoritesAdapter.java      # محول القائمة (RecyclerView Adapter) مع ViewHolder
│   │   │   │   ├── DatabaseHelper.java        # إدارة قاعدة البيانات المحلية SQLite و CRUD
│   │   │   │   └── FavoriteItem.java          # نموذج البيانات (Data Model POJO)
│   │   │   └── res/
│   │   │       ├── layout/
│   │   │       │   ├── activity_main.xml            # الواجهة الرئيسية (Header, Search, Chips, RV, Empty State, FAB)
│   │   │       │   ├── item_favorite.xml            # تصميم بطاقة العنصر (CardView)
│   │   │       │   └── dialog_add_edit_favorite.xml # نافذة الحوار الفرعية للإضافة والتعديل
│   │   │       ├── drawable/                        # الأيقونات وأشكال الفيكتور (ic_pin, ic_star, ic_link...)
│   │   │       ├── values/                          # الألوان والنصوص الثابتة والثيمات (English)
│   │   │       ├── values-ar/                       # النصوص المترجمة باللغة العربية
│   │   │       └── values-night/                    # الألوان والثيم الخاص بالوضع الليلي
```

---

## 🗄️ هيكل قاعدة البيانات (Database Schema)

تستخدم قاعدة البيانات اسم `favorites.db` وإصدار `2` وجدول باسم `favorites`:

| اسم العمود (`Column`) | نوع البيانات (`Type`) | الوصف (`Description`) |
| :--- | :--- | :--- |
| `id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | المعرف الفريد للعنصر |
| `title` | `TEXT NOT NULL` | عنوان العنصر/الملاحظة |
| `details` | `TEXT` | التفاصيل أو الوصف أو الرابط |
| `category` | `TEXT NOT NULL` | التصنيف (`LINKS`, `PLACES`, `NOTES`, `OTHERS`) |
| `timestamp` | `INTEGER` | وقت الإضافة بوقت الميللي ثانية |
| `is_favorite` | `INTEGER DEFAULT 1` | حالة التفضيل (1 مفضل / 0 غير مفضل) |
| `is_pinned` | `INTEGER DEFAULT 0` | حالة التثبيت (1 مثبت في الأعلى / 0 عالي) |

---

## 🛠️ التقنيات والمكتبات المستخدمة (Tech Stack)

- **اللغة الأساسية:** Java
- **حد أدنى لإصدار الأندرويد (Min SDK):** Android 7.0 (API 24) / Target SDK 35
- **نظام بناء الواجهات:** ViewBinding
- **مكونات Material Design 3:**
  - `CoordinatorLayout`
  - `MaterialCardView`
  - `ExtendedFloatingActionButton`
  - `ChipGroup` & `Chip`
  - `MaterialButton`
  - `MaterialCheckBox`
- **قواعد البيانات:** SQLite OpenHelper
- **قائمة العرض:** RecyclerView + LinearLayoutManager

---

## 🚀 كيفية التشغيل (How to Run)

1. افك الضغط أو افتح المجلد في **Android Studio**.
2. انتظر حتى ينتهي بناء مشروع Gradle (Gradle Sync).
3. اختر محاكي أندرويد (Emulator) أو جهاز حقيقي مصل بالـ USB.
4. اضغط على زر **Run (Shift + F10)** لتشغيل التطبيق.

---

## 📄 الترخيص (License)

هذا المشروع متاح لأغراض التعلم والتطوير الشخصي.
