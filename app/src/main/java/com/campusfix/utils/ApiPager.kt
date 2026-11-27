package com.campusfix.utils

import com.campusfix.R
import com.campusfix.databinding.ViewApiPagerBinding

fun ViewApiPagerBinding.update(page: Int, hasNext: Boolean, loading: Boolean) {
    pageNumber.text = root.context.getString(R.string.page_number, page)
    previousPage.isEnabled = !loading && page > 1
    nextPage.isEnabled = !loading && hasNext
    refreshPage.isEnabled = !loading
}
