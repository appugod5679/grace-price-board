package com.grace.manager

import android.content.res.Configuration
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.grace.manager.data.Item
import com.grace.manager.data.ItemStore
import com.grace.manager.ui.ItemAdapter
import com.grace.manager.ui.ItemDialog

class MainActivity : AppCompatActivity() {

    private lateinit var store: ItemStore
    private lateinit var adapter: ItemAdapter
    private val allItems = mutableListOf<Item>()
    private var query = ""

    private lateinit var btnTheme: ImageButton
    private lateinit var btnAdd: MaterialButton
    private lateinit var etSearch: EditText
    private lateinit var btnClearSearch: ImageButton
    private lateinit var recycler: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var tvEmptyTitle: TextView
    private lateinit var tvEmptyMessage: TextView
    private lateinit var btnEmptyAdd: MaterialButton
    private lateinit var tvCount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = ItemStore(this)
        setContentView(R.layout.activity_main)

        btnTheme = findViewById(R.id.btnTheme)
        btnAdd = findViewById(R.id.btnAdd)
        etSearch = findViewById(R.id.etSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        recycler = findViewById(R.id.recyclerItems)
        emptyState = findViewById(R.id.emptyState)
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle)
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage)
        btnEmptyAdd = findViewById(R.id.btnEmptyAdd)
        tvCount = findViewById(R.id.tvCount)

        allItems.addAll(store.loadItems())

        adapter = ItemAdapter(object : ItemAdapter.Callbacks {
            override fun onItemClick(item: Item) = openEditor(item)

            override fun onPriceChanged(item: Item) {
                store.saveItems(allItems)
            }

            override fun onUnitChanged(item: Item) {
                store.saveItems(allItems)
            }
        })
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        applyThemeIcon()
        setUpSearch()
        setUpActions()

        val restoredQuery = savedInstanceState?.getString(KEY_QUERY).orEmpty()
        if (restoredQuery.isNotEmpty()) {
            etSearch.setText(restoredQuery)
        } else {
            applyFilter()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_QUERY, etSearch.text?.toString().orEmpty())
        super.onSaveInstanceState(outState)
    }

    private fun setUpSearch() {
        etSearch.doAfterTextChanged { text ->
            query = text?.toString().orEmpty()
            btnClearSearch.isVisible = query.isNotEmpty()
            applyFilter()
        }
        btnClearSearch.setOnClickListener { etSearch.setText("") }
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                etSearch.clearFocus()
                hideKeyboard(etSearch)
                true
            } else {
                false
            }
        }
    }

    private fun setUpActions() {
        btnTheme.setOnClickListener {
            val nextMode = if (isNightMode()) {
                AppCompatDelegate.MODE_NIGHT_NO
            } else {
                AppCompatDelegate.MODE_NIGHT_YES
            }
            store.saveNightMode(nextMode)
            AppCompatDelegate.setDefaultNightMode(nextMode)
        }
        btnAdd.setOnClickListener { openNewItemDialog() }
        btnEmptyAdd.setOnClickListener { openNewItemDialog() }
    }

    private fun applyFilter() {
        val needle = query.trim()
        val filtered = if (needle.isEmpty()) {
            allItems.toList()
        } else {
            allItems.filter { item ->
                item.malayalamName.contains(needle, ignoreCase = true) ||
                    item.englishName.contains(needle, ignoreCase = true)
            }
        }

        adapter.submitItems(filtered)
        tvCount.text = if (needle.isEmpty()) {
            resources.getQuantityString(R.plurals.items_count, allItems.size, allItems.size)
        } else {
            getString(R.string.count_filtered, filtered.size, allItems.size)
        }

        val isEmpty = filtered.isEmpty()
        recycler.isVisible = !isEmpty
        emptyState.isVisible = isEmpty
        if (isEmpty) {
            btnEmptyAdd.isVisible = allItems.isEmpty()
            if (allItems.isEmpty()) {
                tvEmptyTitle.setText(R.string.empty_title)
                tvEmptyMessage.setText(R.string.empty_message)
            } else {
                tvEmptyTitle.setText(R.string.empty_search_title)
                tvEmptyMessage.text = getString(R.string.empty_search_message, needle)
            }
        }
    }

    private fun openNewItemDialog() {
        dismissKeyboard()
        ItemDialog.show(
            context = this,
            existing = null,
            onSave = { item ->
                allItems.add(item)
                store.saveItems(allItems)
                if (etSearch.text.isNullOrEmpty()) {
                    applyFilter()
                } else {
                    etSearch.setText("")
                }
                recycler.post {
                    if (adapter.itemCount > 0) {
                        recycler.scrollToPosition(adapter.itemCount - 1)
                    }
                }
            }
        )
    }

    private fun openEditor(item: Item) {
        dismissKeyboard()
        ItemDialog.show(
            context = this,
            existing = item,
            onSave = { updated ->
                val index = allItems.indexOfFirst { it.id == item.id }
                if (index >= 0) {
                    allItems[index] = updated
                } else {
                    allItems.add(updated)
                }
                store.saveItems(allItems)
                applyFilter()
            },
            onDelete = {
                allItems.removeAll { it.id == item.id }
                store.saveItems(allItems)
                applyFilter()
            }
        )
    }

    private fun applyThemeIcon() {
        val night = isNightMode()
        btnTheme.setImageResource(if (night) R.drawable.ic_sun else R.drawable.ic_moon)
        btnTheme.contentDescription = getString(
            if (night) R.string.cd_theme_light else R.string.cd_theme_dark
        )
    }

    private fun isNightMode(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private fun dismissKeyboard() {
        val focused = currentFocus
        focused?.clearFocus()
        hideKeyboard(focused ?: etSearch)
    }

    private fun hideKeyboard(view: android.view.View) {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private companion object {
        const val KEY_QUERY = "search_query"
    }
}
