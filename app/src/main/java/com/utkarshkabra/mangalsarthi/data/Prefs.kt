package com.utkarshkabra.mangalsarthi.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Profile(
    val name: String = "",
    val phone: String = "",
    val lang: String = "hi",
    val onboarded: Boolean = false,
    /** Organisers and collaborators can choose to get reminders for every duty, not just their own. */
    val remindAll: Boolean = true,
    /** Move reminders that would ring between 11 PM and 5 AM to 9 PM the evening before. */
    val quietNight: Boolean = true,
    /** Colour skin of the app: "kum" (कुमकुम, default), "genda" or "mor". */
    val skin: String = "kum",
)

object Prefs {
    private lateinit var sp: SharedPreferences
    private val _profile = MutableStateFlow(Profile())
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    fun init(context: Context) {
        sp = context.applicationContext.getSharedPreferences("profile", Context.MODE_PRIVATE)
        _profile.value = Profile(
            name = sp.getString("name", "") ?: "",
            phone = sp.getString("phone", "") ?: "",
            lang = sp.getString("lang", "hi") ?: "hi",
            onboarded = sp.getBoolean("onboarded", false),
            remindAll = sp.getBoolean("remindAll", true),
            quietNight = sp.getBoolean("quietNight", true),
            skin = sp.getString("skin", "kum") ?: "kum",
        )
    }

    fun save(p: Profile) {
        sp.edit()
            .putString("name", p.name)
            .putString("phone", p.phone)
            .putString("lang", p.lang)
            .putBoolean("onboarded", p.onboarded)
            .putBoolean("remindAll", p.remindAll)
            .putBoolean("quietNight", p.quietNight)
            .putString("skin", p.skin)
            .apply()
        _profile.value = p
    }

    var scheduledCodes: Set<String>
        get() = sp.getStringSet("scheduled", emptySet()) ?: emptySet()
        set(v) { sp.edit().putStringSet("scheduled", v).apply() }

    var setupGuideSeen: Boolean
        get() = sp.getBoolean("setupGuideSeen", false)
        set(v) { sp.edit().putBoolean("setupGuideSeen", v).apply() }

    /**
     * Samagri ticked by a karyakarta on their own phone. They cannot change the shared plan,
     * so their ticks stay here; organisers' ticks go into the plan and reach everyone.
     */
    fun ticks(dutyId: String): Set<String> = sp.getStringSet("tick_$dutyId", emptySet())?.toSet() ?: emptySet()

    fun setTicks(dutyId: String, items: Set<String>) {
        sp.edit().putStringSet("tick_$dutyId", items).apply()
    }

    /** Occasions whose English-only names have been written in Hindi once. */
    var hindiNamesDone: Set<String>
        get() = sp.getStringSet("hindiNamesDone", emptySet())?.toSet() ?: emptySet()
        set(v) { sp.edit().putStringSet("hindiNamesDone", v).apply() }

    /** Occasions whose Hindi-only names have been given an English name once. */
    var englishNamesDone: Set<String>
        get() = sp.getStringSet("englishNamesDone", emptySet())?.toSet() ?: emptySet()
        set(v) { sp.edit().putStringSet("englishNamesDone", v).apply() }

    /** Live occasions this phone follows: their keys and role (see [Live]). Stays on this phone. */
    var liveJson: String
        get() = sp.getString("live", "{}") ?: "{}"
        set(v) { sp.edit().putString("live", v).apply() }

    /** For the background check: when the plan on the server had last changed when this phone fetched it. */
    fun liveSyncedAt(occId: String): Long = sp.getLong("liveSynced_$occId", 0L)
    fun setLiveSyncedAt(occId: String, at: Long) { sp.edit().putLong("liveSynced_$occId", at).apply() }

    /** For the background check: when this phone last fetched every item of the plan. */
    fun liveFullAt(occId: String): Long = sp.getLong("liveFull_$occId", 0L)
    fun setLiveFullAt(occId: String, at: Long) { sp.edit().putLong("liveFull_$occId", at).apply() }

    /** When you last tapped "देख लिया" (seen) for an aayojan's changes. */
    fun seenAt(occId: String): Long = sp.getLong("seen_$occId", 0L)

    fun setSeenAt(occId: String, at: Long) {
        sp.edit().putLong("seen_$occId", at).apply()
    }

    /** Your last status for one of your duties ("हो गया"...), with when you set it. */
    fun dutyState(dutyId: String): Pair<String, Long>? {
        val s = sp.getString("state_$dutyId", null) ?: return null
        return s to sp.getLong("stateAt_$dutyId", 0L)
    }

    fun setDutyState(dutyId: String, state: String, at: Long) {
        sp.edit().putString("state_$dutyId", state).putLong("stateAt_$dutyId", at).apply()
    }

    /** Duties whose reminders you chose to make ring like an alarm on this phone. */
    var loudDuties: Set<String>
        get() = sp.getStringSet("loudDuties", emptySet())?.toSet() ?: emptySet()
        set(v) { sp.edit().putStringSet("loudDuties", v).apply() }

    var lastUpdateCheck: Long
        get() = sp.getLong("lastUpdateCheck", 0L)
        set(v) { sp.edit().putLong("lastUpdateCheck", v).apply() }
}
