package com.antibrainrot.app.filtering.scripts

import com.antibrainrot.app.domain.model.FilterRule
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.RuleType

object DefaultRules {
    fun createInitialRules(): List<FilterRule> {
        val rules = mutableListOf<FilterRule>()

        // YouTube Rules
        rules.add(
            FilterRule(
                ruleId = "yt_route_shorts",
                platformId = PlatformId.YOUTUBE,
                ruleType = RuleType.ROUTE_PATTERN,
                ruleValue = "^https?://(m\\.|www\\.)?youtube\\.com/shorts(/.*)?$",
                description = "Blocks direct navigation to YouTube Shorts feeds and player URLs"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "yt_dom_bottom_tab",
                platformId = PlatformId.YOUTUBE,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "ytm-pivot-bar-item-renderer[aria-label*='Shorts' i], ytm-pivot-bar-renderer > :nth-child(2), ytm-pivot-bar-item-renderer[tab-identifier*='shorts' i], .pivot-shorts, div.pivot-shorts, a[href*='/shorts'], a[href^='/shorts'], ytd-guide-entry-renderer a[title='Shorts'], ytd-mini-guide-entry-renderer[aria-label='Shorts']",
                description = "Completely removes Shorts tab from navigation bar"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "yt_dom_shelves",
                platformId = PlatformId.YOUTUBE,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "ytm-reel-shelf-renderer, ytd-reel-shelf-renderer, ytd-rich-shelf-renderer[is-shorts], ytm-shorts-lockup-view-model, ytm-item-section-renderer[section-identifier='shorts'], [section-identifier*='shorts' i], [aria-label*='Shorts' i], [aria-label*='shorts' i]",
                description = "Completely removes Shorts shelves, carousels and lockup cards"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "yt_dom_chips",
                platformId = PlatformId.YOUTUBE,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "yt-chip-cloud-chip-renderer yt-formatted-string[title='Shorts'], yt-chip-cloud-chip-renderer[chip-style*='shorts' i]",
                description = "Hides Shorts category filter chip"
            )
        )

        // Instagram Rules
        rules.add(
            FilterRule(
                ruleId = "ig_route_reels",
                platformId = PlatformId.INSTAGRAM,
                ruleType = RuleType.ROUTE_PATTERN,
                ruleValue = "^https?://(www\\.)?instagram\\.com/(reels|reel)(/.*)?$",
                description = "Blocks direct navigation to Instagram Reels feed"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "ig_dom_reels_tab",
                platformId = PlatformId.INSTAGRAM,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "a[href*='/reels/'], a[href*='/reel/'], a[href^='/reels/'], svg[aria-label*='Reels' i], svg[aria-label*='reels' i]",
                description = "Hides Reels navigation icon and links"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "ig_dom_feed_cards",
                platformId = PlatformId.INSTAGRAM,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "div[data-page-type='reels'], div[data-page-type='reel'], a[href*='/reels/'], a[href*='/reel/']",
                description = "Hides Reels cards in search explore and feed"
            )
        )

        // Facebook Rules
        rules.add(
            FilterRule(
                ruleId = "fb_route_reels",
                platformId = PlatformId.FACEBOOK,
                ruleType = RuleType.ROUTE_PATTERN,
                ruleValue = "^https?://(m\\.|www\\.)?facebook\\.com/(reel|reels|watch/.*reel.*)(/.*)?$",
                description = "Blocks direct navigation to Facebook Reels"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "fb_dom_reels_tray",
                platformId = PlatformId.FACEBOOK,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "a[href*='/reel/'], a[href*='/reels/'], a[href*='facebook.com/reel'], div[data-pagelet*='Reels' i], div[data-pagelet*='reels' i], div[aria-label*='Reels' i], div[aria-label*='reels' i], div[role='tab'][aria-label*='Reel' i], div[role='tab'][aria-label*='reel' i], div[data-sigil*='reels' i], [data-testid*='reels' i]",
                description = "Hides Facebook Reels feed tray and entry cards"
            )
        )

        // Snapchat Rules
        rules.add(
            FilterRule(
                ruleId = "sc_route_spotlight",
                platformId = PlatformId.SNAPCHAT,
                ruleType = RuleType.ROUTE_PATTERN,
                ruleValue = "^https?://(web\\.|www\\.)?snapchat\\.com/spotlight(/.*)?$",
                description = "Blocks direct navigation to Snapchat Spotlight"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "sc_dom_spotlight",
                platformId = PlatformId.SNAPCHAT,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "a[href*='/spotlight'], a[href^='/spotlight'], a[href*='snapchat.com/spotlight'], div[aria-label*='Spotlight' i], div[aria-label*='spotlight' i], [data-testid*='spotlight' i], button[aria-label*='Spotlight' i]",
                description = "Hides Spotlight icon and entry links on Snapchat Web"
            )
        )

        // TikTok Rules
        rules.add(
            FilterRule(
                ruleId = "tt_route_foryou",
                platformId = PlatformId.TIKTOK,
                ruleType = RuleType.ROUTE_PATTERN,
                ruleValue = "^https?://(www\\.|m\\.)?tiktok\\.com/(foryou|following|live|explore)(/.*)?$",
                description = "Blocks direct navigation to TikTok FYP and algorithmic feeds"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "tt_dom_foryou_tab",
                platformId = PlatformId.TIKTOK,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "[data-e2e='nav-foryou'], [data-e2e='nav-following'], [data-e2e='nav-live'], [data-e2e='nav-explore'], a[href*='/foryou'], a[href*='/live'], a[href*='/explore']",
                description = "Hides FYP and Explore navigation items"
            )
        )
        rules.add(
            FilterRule(
                ruleId = "tt_dom_feed",
                platformId = PlatformId.TIKTOK,
                ruleType = RuleType.DOM_SELECTOR,
                ruleValue = "[data-e2e='feed-container'], [data-e2e='recommend-list-item-container'], div[class*='DivVideoFeedTab']",
                description = "Hides algorithmic video feed containers"
            )
        )

        return rules
    }
}
