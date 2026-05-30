package app.lifelog.nikki.domain.model

object SyncStatus {
    const val LOCAL_ONLY: String = "local_only"
    const val PENDING: String = "pending"
    const val SYNCED: String = "synced"
    const val FAILED: String = "failed"
}
