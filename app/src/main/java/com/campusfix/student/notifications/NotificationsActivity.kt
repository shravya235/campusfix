package com.campusfix.student.notifications

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.campusfix.R
import com.campusfix.admin.tracking.TrackComplaintActivity
import com.campusfix.databinding.ActivityNotificationsBinding
import com.campusfix.databinding.ItemNotificationBinding
import com.campusfix.models.NotificationItem
import com.campusfix.repositories.NotificationRepository
import com.campusfix.utils.Constants
import com.campusfix.utils.apiRequest
import com.campusfix.utils.applyScreenInsets
import com.campusfix.utils.requireSession
import com.campusfix.utils.update
import kotlinx.coroutines.launch
import java.util.Date

class NotificationsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotificationsBinding
    private val adapter = NotificationAdapter(::openComplaint)
    private val repository = NotificationRepository()
    private var page = 1
    private var hasNext = false
    private var busy = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireSession(Constants.ROLE_STUDENT)) return
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applyScreenInsets()
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.items.layoutManager = LinearLayoutManager(this)
        binding.items.adapter = adapter
        binding.pager.apply {
            previousPage.setOnClickListener { loadPage(page - 1) }
            nextPage.setOnClickListener { loadPage(page + 1) }
            refreshPage.setOnClickListener { loadPage(1) }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::binding.isInitialized) loadPage(page)
    }

    private fun setBusy(value: Boolean) {
        busy = value
        binding.progress.isVisible = value
        binding.pager.update(page, hasNext, loading = value)
    }

    private fun showMessage(message: String) {
        binding.message.text = message
        binding.message.isVisible = true
    }

    private fun loadPage(requestedPage: Int) {
        if (busy) return
        binding.message.isVisible = false
        setBusy(true)
        lifecycleScope.launch {
            val result = apiRequest(onError = ::showMessage) { repository.list(requestedPage) }
            if (result != null) {
                page = result.page
                hasNext = result.hasNext
                adapter.replace(result.items)
                binding.items.scrollToPosition(0)
                binding.toolbar.subtitle = resources.getQuantityString(
                    R.plurals.unread_notifications, result.unreadCount, result.unreadCount
                )
                if (result.items.isEmpty()) showMessage(getString(R.string.no_notifications))
            }
            setBusy(false)
        }
    }

    private fun openComplaint(item: NotificationItem) {
        if (busy) return
        val id = item.complaintId ?: return
        binding.message.isVisible = false
        setBusy(true)
        lifecycleScope.launch {
            val marked = item.isRead || apiRequest(onError = ::showMessage) {
                repository.markRead(item.id)
            } != null
            setBusy(false)
            if (marked) startActivity(TrackComplaintActivity.createIntent(this@NotificationsActivity, id))
        }
    }
}

private class NotificationAdapter(
    private val open: (NotificationItem) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.Holder>() {
    private var items: List<NotificationItem> = emptyList()

    fun replace(items: List<NotificationItem>) {
        this.items = items
        notifyDataSetChanged()
    }

    class Holder(val binding: ItemNotificationBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) = with(holder.binding) {
        val item = items[position]
        val context = root.context
        val date = Date(item.timestamp)
        tvNotifTitle.setText(if (item.isRead) R.string.status_update else R.string.unread_status_update)
        tvNotifMessage.text = item.message
        tvNotifTime.text = context.getString(
            R.string.notification_timestamp,
            DateFormat.getMediumDateFormat(context).format(date),
            DateFormat.getTimeFormat(context).format(date)
        )
        viewUnreadDot.isVisible = !item.isRead
        root.setOnClickListener { open(item) }
    }
}
