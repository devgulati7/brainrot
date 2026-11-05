package com.antibrainrot.app.domain.model

import java.util.regex.Pattern

enum class RuleType {
    ROUTE_PATTERN,
    DOM_SELECTOR,
    @Deprecated("Arbitrary JavaScript injection is disallowed for security")
    SCRIPT_SNIPPET
}

data class FilterRule(
    val ruleId: String,
    val platformId: PlatformId,
    val ruleType: RuleType,
    val ruleValue: String,
    val enabled: Boolean = true,
    val version: Int = 1,
    val description: String = ""
)

object FilterRuleValidator {

    private val DANGEROUS_DOM_TOKENS = listOf(
        "<script",
        "</script",
        "javascript:",
        "expression(",
        "onload=",
        "onerror=",
        "eval(",
        "document.cookie"
    )

    fun isValidRule(rule: FilterRule): Boolean {
        return validate(rule) is ValidationResult.Valid
    }

    sealed class ValidationResult {
        object Valid : ValidationResult()
        data class Invalid(val reason: String) : ValidationResult()
    }

    @Suppress("DEPRECATION")
    fun validate(rule: FilterRule): ValidationResult {
        if (rule.ruleId.isBlank()) {
            return ValidationResult.Invalid("Rule ID cannot be blank")
        }
        if (rule.ruleValue.isBlank()) {
            return ValidationResult.Invalid("Rule value cannot be blank")
        }

        when (rule.ruleType) {
            RuleType.ROUTE_PATTERN -> {
                try {
                    Pattern.compile(rule.ruleValue)
                } catch (e: Exception) {
                    return ValidationResult.Invalid("Invalid regular expression: ${e.message}")
                }
            }
            RuleType.DOM_SELECTOR -> {
                val lower = rule.ruleValue.lowercase()
                for (token in DANGEROUS_DOM_TOKENS) {
                    if (lower.contains(token)) {
                        return ValidationResult.Invalid("DOM selector contains disallowed token: $token")
                    }
                }
                // Check balanced brackets and quotes
                var openBrackets = 0
                var openParens = 0
                var singleQuote = false
                var doubleQuote = false

                for (char in rule.ruleValue) {
                    when (char) {
                        '[' -> if (!singleQuote && !doubleQuote) openBrackets++
                        ']' -> if (!singleQuote && !doubleQuote) openBrackets--
                        '(' -> if (!singleQuote && !doubleQuote) openParens++
                        ')' -> if (!singleQuote && !doubleQuote) openParens--
                        '\'' -> if (!doubleQuote) singleQuote = !singleQuote
                        '"' -> if (!singleQuote) doubleQuote = !doubleQuote
                    }
                    if (openBrackets < 0 || openParens < 0) {
                        return ValidationResult.Invalid("Unbalanced syntax in DOM selector: $char")
                    }
                }
                if (openBrackets != 0 || openParens != 0 || singleQuote || doubleQuote) {
                    return ValidationResult.Invalid("Unclosed brackets, parentheses, or quotes in DOM selector")
                }
            }
            RuleType.SCRIPT_SNIPPET -> {
                return ValidationResult.Invalid("Arbitrary script snippet execution is disallowed for security")
            }
        }

        return ValidationResult.Valid
    }
}
