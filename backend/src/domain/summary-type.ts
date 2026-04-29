export const SummaryType = {
  Daily: "daily",
  Weekly: "weekly",
  Monthly: "monthly"
} as const;

export type SummaryType = (typeof SummaryType)[keyof typeof SummaryType];
