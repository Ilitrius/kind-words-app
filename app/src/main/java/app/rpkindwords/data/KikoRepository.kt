package app.rpkindwords.data

import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Kiko lokal in Room; Berechnung nur über [KikoRules]. Kein Hintergrunddienst. */
class KikoRepository(
    private val dao: KikoDao,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = { ZoneId.systemDefault() },
) {
    private val mutex = Mutex()

    val state: Flow<KikoEntity> = dao.observe().map { it ?: KikoEntity() }

    private fun today(now: Long): Long = Instant.ofEpochMilli(now).atZone(zone()).toLocalDate().toEpochDay()

    private suspend fun update(transform: (KikoEntity, Long) -> KikoEntity) = mutex.withLock {
        val now = clock()
        val current = dao.get() ?: KikoEntity()
        val next = transform(current, now)
        if (next != current || dao.get() == null) dao.put(next)
    }

    /** Beim App-Start: Offline-Fortschritt aus der Zeitdifferenz. */
    suspend fun tick() = update { s, now -> KikoRules.tick(s, now) }

    suspend fun currentXp(): Int = (dao.get() ?: KikoEntity()).xp

    suspend fun restoreXp(xp: Int) = update { s, now -> KikoRules.restore(s, xp, now) }

    suspend fun record(event: KikoEvent) = update { s, now -> KikoRules.apply(s, event, today(now)) }
}
