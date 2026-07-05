package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.LxcDomain
import com.example.data.model.LxcPortForward
import com.example.data.model.TicketReply
import com.example.data.model.User
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class TypeConverters {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    @TypeConverter
    fun fromPortForwardList(value: List<LxcPortForward>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, LxcPortForward::class.java)
        val adapter = moshi.adapter<List<LxcPortForward>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toPortForwardList(value: String?): List<LxcPortForward>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, LxcPortForward::class.java)
        val adapter = moshi.adapter<List<LxcPortForward>>(type)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromDomainList(value: List<LxcDomain>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, LxcDomain::class.java)
        val adapter = moshi.adapter<List<LxcDomain>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toDomainList(value: String?): List<LxcDomain>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, LxcDomain::class.java)
        val adapter = moshi.adapter<List<LxcDomain>>(type)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromTicketReplyList(value: List<TicketReply>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, TicketReply::class.java)
        val adapter = moshi.adapter<List<TicketReply>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toTicketReplyList(value: String?): List<TicketReply>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, TicketReply::class.java)
        val adapter = moshi.adapter<List<TicketReply>>(type)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromUser(value: User?): String? {
        if (value == null) return null
        val adapter = moshi.adapter(User::class.java)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toUser(value: String?): User? {
        if (value == null) return null
        val adapter = moshi.adapter(User::class.java)
        return adapter.fromJson(value)
    }

    @TypeConverter
    fun fromIntList(value: List<Int>?): String? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, java.lang.Integer::class.java)
        val adapter = moshi.adapter<List<Int>>(type)
        return adapter.toJson(value)
    }

    @TypeConverter
    fun toIntList(value: String?): List<Int>? {
        if (value == null) return null
        val type = Types.newParameterizedType(List::class.java, java.lang.Integer::class.java)
        val adapter = moshi.adapter<List<Int>>(type)
        return adapter.fromJson(value)
    }
}
