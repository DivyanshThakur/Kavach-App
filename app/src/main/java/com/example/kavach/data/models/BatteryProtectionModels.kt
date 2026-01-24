package com.example.kavach.data.models

enum class BatteryProtectionAction {
  NONE,
  NOTIFY,
  WARN,
  STRICT;

  fun getDisplayName(): String {
    return when (this) {
      NONE -> "Ignore"
      NOTIFY -> "Notify Only"
      WARN -> "Warning (15s)"
      STRICT -> "Strict Block"
    }
  }
}

data class BatteryProtectionRule(val level: Int, val action: BatteryProtectionAction)

object BatteryConfigParser {
  // Format: "20:WARN|15:WARN|10:NOTIFY|5:STRICT"
  private const val DELIMITER = "|"
  private const val PAIR_DELIMITER = ":"

  fun serialize(rules: List<BatteryProtectionRule>): String {
    return rules.joinToString(DELIMITER) { "${it.level}$PAIR_DELIMITER${it.action.name}" }
  }

  fun deserialize(config: String): List<BatteryProtectionRule> {
    if (config.isBlank()) return emptyList()

    return try {
      config.split(DELIMITER)
              .mapNotNull { ruleStr ->
                val parts = ruleStr.split(PAIR_DELIMITER)
                if (parts.size == 2) {
                  val level = parts[0].toIntOrNull()
                  val action =
                          try {
                            BatteryProtectionAction.valueOf(parts[1])
                          } catch (e: Exception) {
                            BatteryProtectionAction.NONE
                          }
                  if (level != null) BatteryProtectionRule(level, action) else null
                } else {
                  null
                }
              }
              .sortedByDescending { it.level }
    } catch (e: Exception) {
      emptyList()
    }
  }

  // Default is Gentle (most lenient)
  fun getDefaultConfig(): List<BatteryProtectionRule> = getGentleConfig()

  // Gentle: No force block, warn on low, notify on medium, ignore at 20%
  fun getGentleConfig(): List<BatteryProtectionRule> {
    return listOf(
            BatteryProtectionRule(20, BatteryProtectionAction.NONE),
            BatteryProtectionRule(15, BatteryProtectionAction.NOTIFY),
            BatteryProtectionRule(10, BatteryProtectionAction.WARN),
            BatteryProtectionRule(5, BatteryProtectionAction.WARN)
    )
  }

  // Balanced: Strict at 5%, notify at 10/15/20%
  fun getBalancedConfig(): List<BatteryProtectionRule> {
    return listOf(
            BatteryProtectionRule(20, BatteryProtectionAction.NOTIFY),
            BatteryProtectionRule(15, BatteryProtectionAction.NOTIFY),
            BatteryProtectionRule(10, BatteryProtectionAction.NOTIFY),
            BatteryProtectionRule(5, BatteryProtectionAction.STRICT)
    )
  }

  // Strict: Strict at 5/10%, warn at 15/20%
  fun getStrictConfig(): List<BatteryProtectionRule> {
    return listOf(
            BatteryProtectionRule(20, BatteryProtectionAction.WARN),
            BatteryProtectionRule(15, BatteryProtectionAction.WARN),
            BatteryProtectionRule(10, BatteryProtectionAction.STRICT),
            BatteryProtectionRule(5, BatteryProtectionAction.STRICT)
    )
  }
}
