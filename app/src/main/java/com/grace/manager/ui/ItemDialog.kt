package com.grace.manager.ui

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.grace.manager.R
import com.grace.manager.data.Item
import com.grace.manager.data.formatPrice
import java.util.UUID

/**
 * Compact add/edit sheet. Names stay bilingual; unit selection uses chips.
 */
object ItemDialog {

    fun show(
        context: Context,
        existing: Item?,
        onSave: (Item) -> Unit,
        onDelete: (() -> Unit)? = null
    ) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val content = LayoutInflater.from(context)
            .inflate(R.layout.dialog_item, null, false)
        dialog.setContentView(content)
        dialog.setCanceledOnTouchOutside(true)

        val title = content.findViewById<TextView>(R.id.tvDialogTitle)
        val subtitle = content.findViewById<TextView>(R.id.tvDialogSubtitle)
        val tilMalayalam = content.findViewById<TextInputLayout>(R.id.tilMalayalam)
        val tilEnglish = content.findViewById<TextInputLayout>(R.id.tilEnglish)
        val tilPrice = content.findViewById<TextInputLayout>(R.id.tilPrice)
        val etMalayalam = content.findViewById<TextInputEditText>(R.id.etMalayalam)
        val etEnglish = content.findViewById<TextInputEditText>(R.id.etEnglish)
        val etPrice = content.findViewById<TextInputEditText>(R.id.etPrice)
        val btnDelete = content.findViewById<MaterialButton>(R.id.btnDelete)
        val btnCancel = content.findViewById<MaterialButton>(R.id.btnCancel)
        val btnSave = content.findViewById<MaterialButton>(R.id.btnSave)

        val isEdit = existing != null
        if (isEdit) {
            title.setText(R.string.dialog_edit_title)
            subtitle.setText(R.string.dialog_edit_subtitle)
            etMalayalam.setText(existing.malayalamName)
            etEnglish.setText(existing.englishName)
            etPrice.setText(formatPrice(existing.price))
            checkUnit(content, existing.unit)
            btnDelete.isVisible = onDelete != null
        } else {
            title.setText(R.string.dialog_add_title)
            subtitle.setText(R.string.dialog_add_subtitle)
            checkUnit(content, DEFAULT_UNIT)
        }

        tilMalayalam.setError(null)
        tilEnglish.setError(null)
        tilPrice.setError(null)
        etMalayalam.doAfterTextChanged {
            if (!it.isNullOrBlank()) tilMalayalam.error = null
        }
        etEnglish.doAfterTextChanged {
            if (!it.isNullOrBlank()) tilEnglish.error = null
        }
        etPrice.doAfterTextChanged { tilPrice.error = null }
        etPrice.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                btnSave.performClick()
                true
            } else {
                false
            }
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnDelete.setOnClickListener {
            val item = existing ?: return@setOnClickListener
            confirmDelete(context, dialog, item, onDelete)
        }
        btnSave.setOnClickListener {
            val malayalam = etMalayalam.text?.toString()?.trim().orEmpty()
            val english = etEnglish.text?.toString()?.trim().orEmpty()
            val price = etPrice.text?.toString()?.trim()?.toDoubleOrNull()

            var firstInvalid: View? = null
            if (malayalam.isEmpty()) {
                tilMalayalam.error = context.getString(R.string.error_malayalam)
                firstInvalid = etMalayalam
            }
            if (english.isEmpty()) {
                tilEnglish.error = context.getString(R.string.error_english)
                if (firstInvalid == null) firstInvalid = etEnglish
            }
            if (price == null || price < 0.0) {
                tilPrice.error = context.getString(R.string.error_price)
                if (firstInvalid == null) firstInvalid = etPrice
            }
            if (firstInvalid != null) {
                firstInvalid.requestFocus()
                return@setOnClickListener
            }

            val updated = Item(
                id = existing?.id ?: UUID.randomUUID().toString(),
                malayalamName = malayalam,
                englishName = english,
                price = price ?: 0.0,
                unit = selectedUnit(content, existing?.unit ?: DEFAULT_UNIT)
            )
            dialog.dismiss()
            onSave(updated)
        }

        configureWindow(dialog, context)
        dialog.show()
        applyDialogWidth(dialog, context)
    }

    private fun confirmDelete(
        context: Context,
        editDialog: Dialog,
        item: Item,
        onDelete: (() -> Unit)?
    ) {
        if (onDelete == null) return
        val confirm = Dialog(context)
        confirm.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val content = LayoutInflater.from(context)
            .inflate(R.layout.dialog_confirm, null, false)
        content.findViewById<TextView>(R.id.tvConfirmMessage).text = context.getString(
            R.string.delete_message,
            "${item.malayalamName} · ${item.englishName}"
        )
        content.findViewById<MaterialButton>(R.id.btnConfirmCancel)
            .setOnClickListener { confirm.dismiss() }
        content.findViewById<MaterialButton>(R.id.btnConfirmDelete)
            .setOnClickListener {
                confirm.dismiss()
                editDialog.dismiss()
                onDelete.invoke()
            }
        confirm.setContentView(content)
        confirm.setCanceledOnTouchOutside(true)
        configureWindow(confirm, context)
        confirm.show()
        applyDialogWidth(confirm, context)
    }

    private fun configureWindow(dialog: Dialog, context: Context) {
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.55f)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }

    private fun applyDialogWidth(dialog: Dialog, context: Context) {
        val metrics = context.resources.displayMetrics
        val screenMargin = (32 * metrics.density).toInt()
        val maxWidth = (460 * metrics.density).toInt()
        val width = minOf(metrics.widthPixels - screenMargin, maxWidth)
            .coerceAtLeast((260 * metrics.density).toInt())
        dialog.window?.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT)
    }

    private fun checkUnit(root: View, unit: String) {
        val ids = mapOf(
            "kg" to R.id.chipKg,
            "g" to R.id.chipG,
            "pc" to R.id.chipPc,
            "ltr" to R.id.chipLtr,
            "ml" to R.id.chipMl
        )
        val id = ids[unit] ?: R.id.chipKg
        root.findViewById<ChipGroup>(R.id.chipGroupUnit).check(id)
    }

    private fun selectedUnit(root: View, fallback: String): String {
        val group = root.findViewById<ChipGroup>(R.id.chipGroupUnit)
        val checkedId = group.checkedChipId
        if (checkedId == View.NO_ID) return fallback
        return root.findViewById<Chip>(checkedId)?.text?.toString() ?: fallback
    }

    private const val DEFAULT_UNIT = "kg"
}
