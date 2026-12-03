package com.grace.manager.ui

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.grace.manager.R
import com.grace.manager.data.Item
import com.grace.manager.data.ItemStore
import com.grace.manager.data.formatPrice

/**
 * Table rows: item names (tap to edit), an inline price editor and a unit badge
 * that cycles kg -> g -> pc -> ltr -> ml.
 */
class ItemAdapter(private val callbacks: Callbacks) :
    RecyclerView.Adapter<ItemAdapter.ItemViewHolder>() {

    interface Callbacks {
        fun onItemClick(item: Item)
        fun onPriceChanged(item: Item)
        fun onUnitChanged(item: Item)
    }

    private val rows = mutableListOf<Item>()

    fun submitItems(items: List<Item>) {
        rows.clear()
        rows.addAll(items)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_row, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(rows[position])
    }

    override fun getItemCount(): Int = rows.size

    inner class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val itemInfo: LinearLayout = view.findViewById(R.id.itemInfo)
        private val malayalamName: TextView = view.findViewById(R.id.tvMalayalam)
        private val englishName: TextView = view.findViewById(R.id.tvEnglish)
        private val priceInput: EditText = view.findViewById(R.id.priceInput)
        private val unitBadge: TextView = view.findViewById(R.id.unitBadge)

        private var currentItem: Item? = null
        private var suppressTextEvents = false

        private val priceWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                if (suppressTextEvents) return
                val item = currentItem ?: return
                val raw = s?.toString()?.trim().orEmpty()
                if (raw.isEmpty() || raw == ".") return
                val value = raw.toDoubleOrNull() ?: return
                if (value != item.price) {
                    item.price = value
                    callbacks.onPriceChanged(item)
                }
            }
        }

        init {
            priceInput.addTextChangedListener(priceWatcher)
        }

        fun bind(item: Item) {
            if (currentItem !== item && priceInput.hasFocus()) {
                priceInput.clearFocus()
            }
            currentItem = item
            malayalamName.text = item.malayalamName
            englishName.text = item.englishName

            val formatted = item.priceText()
            if (priceInput.text.toString() != formatted) {
                setPriceText(formatted)
            }

            unitBadge.text = item.unit
            unitBadge.contentDescription = itemView.context.getString(
                R.string.cd_unit_badge, item.englishName, item.unit
            )
            priceInput.contentDescription = itemView.context.getString(
                R.string.cd_price_input, item.englishName
            )
            itemInfo.contentDescription = itemView.context.getString(
                R.string.cd_edit_item, item.englishName
            )

            itemInfo.setOnClickListener { callbacks.onItemClick(item) }
            unitBadge.setOnClickListener {
                val units = ItemStore.UNITS
                val index = units.indexOf(item.unit).coerceAtLeast(0)
                item.unit = units[(index + 1) % units.size]
                unitBadge.text = item.unit
                unitBadge.contentDescription = unitBadge.context.getString(
                    R.string.cd_unit_badge, item.englishName, item.unit
                )
                callbacks.onUnitChanged(item)
            }

            priceInput.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) normalizePrice()
            }
            priceInput.setOnEditorActionListener { _, actionId, event ->
                val done = actionId == EditorInfo.IME_ACTION_DONE ||
                    (event?.keyCode == KeyEvent.KEYCODE_ENTER &&
                        event.action == KeyEvent.ACTION_DOWN)
                if (done) {
                    normalizePrice()
                    priceInput.clearFocus()
                    hideKeyboard()
                    true
                } else {
                    false
                }
            }
        }

        private fun normalizePrice() {
            val item = currentItem ?: return
            val raw = priceInput.text.toString().trim()
            val value = raw.toDoubleOrNull()
            if (value == null) {
                setPriceText(item.priceText())
                return
            }
            if (value != item.price) {
                item.price = value
                callbacks.onPriceChanged(item)
            }
            setPriceText(formatPrice(item.price))
        }

        private fun setPriceText(text: String) {
            suppressTextEvents = true
            priceInput.setText(text)
            priceInput.setSelection(priceInput.text.length)
            suppressTextEvents = false
        }

        private fun hideKeyboard() {
            val imm = itemView.context
                .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(priceInput.windowToken, 0)
        }
    }
}
