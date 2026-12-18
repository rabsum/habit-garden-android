package com.example.domain

enum class PlantSpecies(
  val displayName: String,
  val subtitle: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val bloomHex: Long,
) {
  MONSTERA(
    displayName = "Monstera",
    subtitle = "Split-leaf tropical",
    primaryHex = 0xFF2D6A4F,
    secondaryHex = 0xFF52B788,
    bloomHex = 0xFF95D5B2,
  ),
  SUNFLOWER(
    displayName = "Sunflower",
    subtitle = "Radiant sun-seeker",
    primaryHex = 0xFF388E3C,
    secondaryHex = 0xFF66BB6A,
    bloomHex = 0xFFFBC02D,
  ),
  LAVENDER(
    displayName = "Lavender",
    subtitle = "Fragrant calm spikes",
    primaryHex = 0xFF4A7C59,
    secondaryHex = 0xFF74A57F,
    bloomHex = 0xFF8E7CC3,
  ),
  CACTUS(
    displayName = "Desert Cactus",
    subtitle = "Resilient ribbed succulent",
    primaryHex = 0xFF2E7D32,
    secondaryHex = 0xFF66BB6A,
    bloomHex = 0xFFE91E63,
  ),
  FERN(
    displayName = "Boston Fern",
    subtitle = "Arching feathery fronds",
    primaryHex = 0xFF1B5E20,
    secondaryHex = 0xFF4CAF50,
    bloomHex = 0xFFA5D6A7,
  ),
  BONSAI(
    displayName = "Pine Bonsai",
    subtitle = "Sculpted calm canopy",
    primaryHex = 0xFF2E5A44,
    secondaryHex = 0xFF558B6E,
    bloomHex = 0xFF81C784,
  ),
  CHERRY_BLOSSOM(
    displayName = "Sakura",
    subtitle = "Delicate spring petals",
    primaryHex = 0xFF3B6E4C,
    secondaryHex = 0xFF6BA37C,
    bloomHex = 0xFFF48FB1,
  );

  companion object {
    fun fromKey(key: String): PlantSpecies =
      entries.firstOrNull { it.name == key } ?: MONSTERA
  }
}

enum class PotStyle(
  val displayName: String,
  val bodyHex: Long,
  val rimHex: Long,
) {
  TERRACOTTA("Terracotta", 0xFFC86D51, 0xFFD98266),
  SAGE_GLAZE("Sage Glaze", 0xFF6B9080, 0xFF84A99A),
  CREAM_STONE("Cream Stone", 0xFFD9D0C1, 0xFFEAE2D6),
  CHARCOAL_SLATE("Slate", 0xFF4A5559, 0xFF616E73);

  companion object {
    fun fromKey(key: String): PotStyle =
      entries.firstOrNull { it.name == key } ?: TERRACOTTA
  }
}

enum class GrowthStage(
  val level: Int,
  val label: String,
  val minStreak: Int,
  val nextThreshold: Int?,
) {
  SEED(0, "Planted Seed", 0, 1),
  SPROUT(1, "Tiny Sprout", 1, 3),
  SAPLING(2, "Young Sapling", 3, 7),
  LEAFY(3, "Leafy Plant", 7, 14),
  BUDDING(4, "Budding Foliage", 14, 30),
  BLOOMING(5, "Full Bloom", 30, null);

  companion object {
    fun forStreak(streak: Int): GrowthStage =
      when {
        streak >= 30 -> BLOOMING
        streak >= 14 -> BUDDING
        streak >= 7 -> LEAFY
        streak >= 3 -> SAPLING
        streak >= 1 -> SPROUT
        else -> SEED
      }
  }
}

enum class PlantHealth {
  UNWATERED_SEED,
  THRIVING,
  THIRSTY,
  WILTED,
}

data class HabitStats(
  val currentStreak: Int,
  val bestStreak: Int,
  val totalCompletions: Int,
  val completedToday: Boolean,
  val growthStage: GrowthStage,
  val visualStage: GrowthStage,
  val health: PlantHealth,
  val missedDaysCount: Int,
  val lastCompletedEpochDay: Long?,
)

data class HabitItem(
  val id: Long,
  val name: String,
  val description: String,
  val species: PlantSpecies,
  val potStyle: PotStyle,
  val reminderEnabled: Boolean,
  val reminderHour: Int,
  val reminderMinute: Int,
  val createdEpochDay: Long,
  val completionDays: Set<Long>,
  val stats: HabitStats,
)
