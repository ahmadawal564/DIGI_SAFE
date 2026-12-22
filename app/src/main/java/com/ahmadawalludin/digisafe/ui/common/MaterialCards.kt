package com.ahmadawalludin.digisafe.ui.common

import android.content.res.ColorStateList
import androidx.core.content.ContextCompat
import com.ahmadawalludin.digisafe.R
import com.ahmadawalludin.digisafe.data.learning.LearningMaterial
import com.ahmadawalludin.digisafe.data.learning.LearningRepository
import com.ahmadawalludin.digisafe.databinding.ItemMaterialCardBinding

/**
 * ZIP 11: mengisi satu kartu materi (dipakai Belajar dan Beranda).
 * Data semuanya dari materi dan progres yang ada; tidak ada label tingkat kesulitan karena
 * materi memang belum punya data tersebut.
 */
fun ItemMaterialCardBinding.bindMaterial(material: LearningMaterial, completed: Boolean) {
    val context = root.context
    val category = LearningRepository.categoryById(material.categoryId)
    val accent = CategoryStyle.of(material.categoryId)

    imageIcon.setImageResource(category?.iconRes ?: R.drawable.ic_cat_account)
    imageIcon.applyAccent(accent)

    textTitle.text = material.title
    textMeta.text = context.getString(R.string.learn_card_meta, material.readMinutes, material.body.size)
    textCategory.text = category?.name.orEmpty()
    textCategory.applyBadge(accent)

    if (completed) {
        imageStatus.setImageResource(R.drawable.ic_status_done)
        imageStatus.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.ds_safe))
        imageStatus.contentDescription = context.getString(R.string.learn_status_done)
    } else {
        imageStatus.setImageResource(R.drawable.ic_status_todo)
        imageStatus.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.ds_outline))
        imageStatus.contentDescription = context.getString(R.string.learn_status_todo)
    }
}
