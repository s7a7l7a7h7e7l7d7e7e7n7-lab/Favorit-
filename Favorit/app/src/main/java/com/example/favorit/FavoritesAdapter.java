package com.example.favorit;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.favorit.databinding.ItemFavoriteBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * المحول (Adapter Class) لعرض قائمة المفضلات داخل RecyclerView
 * يربط بيانات القائمة (List<FavoriteItem>) بالتصميم الخاص بـ (item_favorite.xml)
 * مع تطبيق نمط ViewHolder لرفع كفاءة وسرعة التمرير والتنقل.
 */
public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder> {

    /**
     * واجهة المستمع للأحداث (Interface for Event Callbacks)
     * تسمح بطلب الإجراءات (تغيير التفضيل، فتح الرابط، المشاركة، التعديل، الحذف)
     * وتمريرها إلى Activity للتعامل معها بشكل منفصل ونظيف (Decoupling).
     */
    public interface OnFavoriteActionListener {
        void onStarToggle(FavoriteItem item, int position);
        void onPinToggle(FavoriteItem item, int position);
        void onOpenLink(FavoriteItem item);
        void onShare(FavoriteItem item);
        void onEdit(FavoriteItem item);
        void onDelete(FavoriteItem item);
    }

    private List<FavoriteItem> items = new ArrayList<>();
    private final OnFavoriteActionListener listener;

    /**
     * مشيد المحول (Adapter Constructor)
     * 
     * @param listener كائن مستمع للأحداث
     */
    public FavoritesAdapter(OnFavoriteActionListener listener) {
        this.listener = listener;
    }

    /**
     * تحديث قائمة البيانات المعروضة في المحول وإعادة رسم العناصر
     * 
     * @param newItems القائمة الجديدة من العناصر
     */
    public void setItems(List<FavoriteItem> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged(); // إعلام الـ Adapter بتغير البيانات ليقوم بإعادة الرسم
    }

    /**
     * إنشاء واجهة عنصر جديد (ViewHolder) عند الحاجة
     */
    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // نفخ التصميم item_favorite.xml باستخدام ViewBinding
        ItemFavoriteBinding binding = ItemFavoriteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new FavoriteViewHolder(binding);
    }

    /**
     * ربط البيانات بعنصر واجهة معين بحسب الموضع (Position)
     */
    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    /**
     * إرجاع إجمالي عدد العناصر في القائمة
     */
    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * كلاس ViewHolder الاحتفاظ بمرجع عناصر الواجهة لكل سطر لتحسين الأداء
     */
    public static class FavoriteViewHolder extends RecyclerView.ViewHolder {
        private final ItemFavoriteBinding binding;

        public FavoriteViewHolder(@NonNull ItemFavoriteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        /**
         * دالة ربط بيانات العنصر بواجهة المستخدم وتعيين الأحداث
         * 
         * @param item العنصر المراد عرض بياناته
         * @param listener مستمع الأحداث
         */
        public void bind(FavoriteItem item, OnFavoriteActionListener listener) {
            Context context = itemView.getContext();

            // تعيين العنوان
            binding.tvTitle.setText(item.getTitle());

            // تعيين التفاصيل إذا كانت موجودة وإخفائها إذا كانت فارغة
            if (item.getDetails() != null && !item.getDetails().trim().isEmpty()) {
                binding.tvDetails.setText(item.getDetails().trim());
                binding.tvDetails.setVisibility(View.VISIBLE);
            } else {
                binding.tvDetails.setVisibility(View.GONE);
            }

            // تنسيق التاريخ والوقت محلياً
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.getDefault());
            String dateFormatted = dateFormat.format(new Date(item.getTimestamp()));
            binding.tvDate.setText(context.getString(R.string.added_date_prefix, dateFormatted));

            // تعيين شكل نجمة التفضيل (ممتلئة أو مفرغة)
            if (item.isFavorite()) {
                binding.btnStar.setImageResource(R.drawable.ic_star_filled);
            } else {
                binding.btnStar.setImageResource(R.drawable.ic_star_border);
            }

            // تعيين شكل وأيقونة التثبيت وشارة التثبيت
            if (item.isPinned()) {
                binding.btnPin.setImageResource(R.drawable.ic_pin_filled);
                binding.layoutPinnedBadge.setVisibility(View.VISIBLE);
            } else {
                binding.btnPin.setImageResource(R.drawable.ic_pin_outline);
                binding.layoutPinnedBadge.setVisibility(View.GONE);
            }

            // تحديد ألوان وأيقونات ونص التصنيف مع دعم متعدد اللغات
            String category = item.getCategory() != null ? item.getCategory() : "";

            int bgRes;
            int textRes;
            int iconRes;
            int categoryNameRes;

            if (category.equalsIgnoreCase("روابط") || category.equalsIgnoreCase("Links") || category.equalsIgnoreCase("cat_link")) {
                bgRes = R.color.cat_link_bg;
                textRes = R.color.cat_link_text;
                iconRes = R.drawable.ic_link;
                categoryNameRes = R.string.cat_link;
            } else if (category.equalsIgnoreCase("أماكن") || category.equalsIgnoreCase("Places") || category.equalsIgnoreCase("cat_place")) {
                bgRes = R.color.cat_place_bg;
                textRes = R.color.cat_place_text;
                iconRes = R.drawable.ic_place;
                categoryNameRes = R.string.cat_place;
            } else if (category.equalsIgnoreCase("ملاحظات") || category.equalsIgnoreCase("Notes") || category.equalsIgnoreCase("cat_note")) {
                bgRes = R.color.cat_note_bg;
                textRes = R.color.cat_note_text;
                iconRes = R.drawable.ic_note;
                categoryNameRes = R.string.cat_note;
            } else {
                bgRes = R.color.cat_other_bg;
                textRes = R.color.cat_other_text;
                iconRes = R.drawable.ic_bookmark;
                categoryNameRes = R.string.cat_other;
            }

            // تطبيق ألوان التصنيف والنص المترجم ديناميكياً
            int colorBg = ContextCompat.getColor(context, bgRes);
            int colorText = ContextCompat.getColor(context, textRes);

            binding.layoutCategoryTag.setBackgroundTintList(ColorStateList.valueOf(colorBg));
            binding.tvCategoryName.setText(categoryNameRes);
            binding.tvCategoryName.setTextColor(colorText);
            binding.ivCategoryIcon.setImageResource(iconRes);
            binding.ivCategoryIcon.setImageTintList(ColorStateList.valueOf(colorText));

            // التحقق مما إذا كان النص يحتوي رابط شبكي لإظهار زر "فتح الرابط"
            String detailsText = item.getDetails() != null ? item.getDetails().trim().toLowerCase(Locale.ROOT) : "";
            boolean isUrl = detailsText.startsWith("http://") || detailsText.startsWith("https://") || detailsText.startsWith("www.");
            binding.btnOpenLink.setVisibility(isUrl ? View.VISIBLE : View.GONE);

            // --- تعيين المستمعين للضغط على أزرار التحكم (Event Listeners) ---

            binding.btnPin.setOnClickListener(v -> {
                if (listener != null) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onPinToggle(item, pos);
                    }
                }
            });

            binding.btnStar.setOnClickListener(v -> {
                if (listener != null) {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onStarToggle(item, pos);
                    }
                }
            });

            binding.btnOpenLink.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOpenLink(item);
                }
            });

            binding.btnShare.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onShare(item);
                }
            });

            binding.btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEdit(item);
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(item);
                }
            });
        }
    }
}
