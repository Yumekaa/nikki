export const SyncStatus = {
  LocalOnly: "local_only",
  Pending: "pending",
  Synced: "synced",
  Failed: "failed"
} as const;

export type SyncStatus = (typeof SyncStatus)[keyof typeof SyncStatus];
