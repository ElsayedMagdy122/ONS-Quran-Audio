package dev.sayed.uns.data.notification

expect class AlarmScheduler {
    fun schedule(id: Long, title: String, description: String, triggerAtMillis: Long, isDaily: Boolean = false)
    fun cancel(id: Long)
}
