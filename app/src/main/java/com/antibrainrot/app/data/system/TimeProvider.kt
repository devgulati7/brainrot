package com.antibrainrot.app.data.system

import java.util.Calendar

interface TimeProvider {
    fun currentTimeMillis(): Long
    fun getStartOfDayMillis(now: Long = currentTimeMillis()): Long
}

class SystemTimeProvider : TimeProvider {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()

    override fun getStartOfDayMillis(now: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
