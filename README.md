# Waifing Attributes

Forge 1.20.1 (47.4.28, Java 17). By Dankest0. Neutral, event-driven mod: it only adds **50 independent attributes**, each capped at the value where it stops making sense (see the table). No per-tick logic. Another mod (a skill tree) or `/attribute` grants them. With a value of 0 the feature is off and vanilla behaviour is untouched.

## How to use
Pick an item with the cursor and **right-click** another item in your inventory. Left click does nothing special. Not available in creative inventory.

## Attribute kinds
* **SWITCH**: any value > 0 turns it on; the attribute is capped at 1.0.
* **AMOUNT**: the value is a quantity (extra rolls, extra levels, hits). 1.0 = +1, 2.0 = +2.
* **PERCENT**: 0.01–1.0 = 1%–100% chance; the attribute is capped at 1.0.
* **TIER CHANCE**: per step, steps below `ceil(a)` = 100%, step `ceil(a)` = fractional part, then ×0.5 per step (attribute 1.0 → 100/50/25%).

## Attributes (50)
| Id | Kind | Effect |
|---|---|---|
| `hunter_loot_amount` | AMOUNT | Extra loot rolls of a mob (max 2.0 = x3) |
| `hunter_loot_quality` | AMOUNT | +N quality levels on dropped food (Quality Food) |
| `hunter_ambush` | AMOUNT | Surprise hit: extra damage on the first hit to a mob that has not noticed anyone (4.0 = +400%). One hit per encounter; adds up with backstab |
| `fisherman_catch_amount` | AMOUNT | Extra copies of each fish (max 2.0 = x3). Fish mobs killed by hand use the best of the Hunter and Fisherman attributes |
| `fisherman_catch_quality` | AMOUNT | +N levels above the quality the catch already has (with or without Stardew Fishing) |
| `farmer_harvest_amount` | AMOUNT | Extra crops when harvesting (max 2.0 = x3) |
| `farmer_bonemeal_keep` | PERCENT | Chance of NOT spending bone meal |
| `farmer_breed_twins` | PERCENT | Chance of a second baby when breeding animals |
| `farmer_feed_keep` | PERCENT | Chance of NOT spending the food when breeding animals |
| `chef_cooking_quality` | SWITCH | The dish always gets the quality of its best ingredient (crafting grids and Kaleidoscope Cookery pot/stockpot). Plain ingredients give a plain dish |
| `chef_food_amount` | AMOUNT | Extra servings of cooked food (max 2.0 = x3): furnaces, smokers and Kaleidoscope Cookery dishes |
| `chef_kitchen_helper` | PERCENT | Aura: other players near the chef cook with that fraction of the chef's quality and food amount (best chef wins, no stacking) |
| `chef_imbue_food` | PERCENT | Imbue one food: the eater gets that fraction of the original duration (0.01 = 1% ... 1.0 = 100%) |
| `alchemist_brewing` | SWITCH | Brew potions by clicking an ingredient on a potion |
| `alchemist_potion_upgrade` | TIER CHANCE | Upgrade potions with a catalyst (attribute capped at 10.0; 10 levels, or 1 without duration) |
| `alchemist_potion_rebirth` | PERCENT | Rebirth of a maxed potion |
| `alchemist_keep_catalyst` | PERCENT | Chance of NOT spending the catalyst (upgrade and Rebirth) |
| `blacksmith_upgrade` | TIER CHANCE | Upgrade equipment with catalysts (attribute capped at 10.0; levels 1-10). Also repairs with REPAIR catalysts (config, none by default): same chance as the item's upgrade level, failing only spends the catalyst |
| `blacksmith_rebirth` | PERCENT | Rebirth of fully upgraded equipment |
| `blacksmith_keep_catalyst` | PERCENT | Chance of NOT spending the catalyst (upgrade and Rebirth) |
| `blacksmith_imbue_weapon_duration` | PERCENT | Imbue a weapon: each hit applies that fraction of the original duration (0.01 = 1% ... 1.0 = 100%) |
| `blacksmith_imbue_weapon_hits` | PERCENT | Imbue a weapon: hits it keeps (0.01 = 1 hit ... 1.0 = 100 hits). Any melee weapon (attack damage) can be imbued; a potion on a stack of arrows turns the whole stack into arrows with its effects |
| `enchanter_book_rebirth` | PERCENT | Raise a book enchantment above its natural max |
| `enchanter_apply_book` | SWITCH | Apply a book to equipment by click |
| `enchanter_merge_books` | SWITCH | Merge book + book |
| `enchanter_split_books` | SWITCH | Split a multi-enchantment book |
| `enchanter_extract_book` | SWITCH | Normal book on an enchanted item: extracts one enchantment (not curses) into an enchanted book. Also copies books: a blank Book and Quill on a Written Book or a Book and Quill with text becomes a copy |
| `enchanter_keep_book` | PERCENT | Chance of NOT spending the book (apply and merge) |
| `enchanter_table_xp` | PERCENT | XP discount in the enchanting table |
| `enchanter_table_lapis` | PERCENT | Lapis refund in the enchanting table |
| `mage_scroll_merge` | SWITCH | Merge Iron's Spellbooks scrolls |
| `mage_keep_scroll` | PERCENT | Chance of NOT spending the scroll (merge and Arcane Anvil) |
| `mage_scroll_split` | SWITCH | Split a scroll with paper |
| `mage_arcane_anvil` | SWITCH | Scroll on an item adds its spell |
| `rogue_backstab` | AMOUNT | Extra damage when hitting from behind: melee, projectiles and spells (1.0 = +100%) |
| `rogue_stealth` | PERCENT | Mobs notice you from a shorter distance (0.5 = half the distance) |
| `rogue_pickpocket` | PERCENT | Chance of getting back what you paid when trading with a villager |
| `miner_ore_amount` | AMOUNT | Extra rolls of ore drops (max 2.0 = x3, not with Silk Touch) |
| `lumberjack_log_amount` | AMOUNT | Extra rolls of log drops (max 2.0 = x3) |
| `lumberjack_sapling` | PERCENT | Chance of one extra sapling when breaking leaves |
| `tamer_pet_damage` | AMOUNT | Extra damage of your pets (1.0 = +100%). Not Iron's summons (use irons_spellbooks:summon_damage) |
| `tamer_pet_health` | PERCENT | Extra max health of your pets (1.0 = double). Not Iron's summons |
| `merchant_haggle` | PERCENT | Villager discount (1.0 = the biggest vanilla reputation discount) |
| `merchant_xp` | PERCENT | Extra experience for you on trades (1.0 = +100%) |
| `merchant_restock` | PERCENT | Chance that a trade does not spend a use of the offer |
| `merchant_villager_xp` | PERCENT | The villager gains extra trading experience (1.0 = +100%) |
| `explorer_fall` | PERCENT | Less fall damage (1.0 = none) |
| `explorer_forage_quality` | AMOUNT | Seeds from grass and ferns you break always have this quality (1 iron, 2 gold, 3 diamond; Quality Food), even with natural harvest quality disabled |
| `blacksmith_gem_socket` | AMOUNT | Socket an Apotheosis gem into equipment even without sockets (up to N sockets, max 5.0). Only the Blacksmith sees the extra empty sockets (drawn by Apotheosis); one becomes real when a gem is socketed with right click |
| `blacksmith_gem_quality` | PERCENT | Gems you socket give their attribute bonuses ×(1 + value), up to +100%. Stored per gem on the item; enchantment/potion/durability bonuses are not scaled |

Custom recipes, copper repair and the JEI plugin were removed: recipes are handled by the skill tree.

## Config
* **SERVER** `serverconfig/waifingattributes-server.toml` (per world, synced to clients). Copy to `defaultconfigs/` for new worlds.
* **CLIENT** `config/waifingattributes-client.toml`: upgrade tooltips and catalyst hints.
* The old COMMON file is no longer used.

## Optional integrations
Tinkers' Construct, Apotheosis, Kaleidoscope Cookery, Quality Food, Iron's Spellbooks, Stardew Fishing, Obscure Tooltips (labels, and frames by upgrade level under `assets/waifingattributes/tooltips`: copper 1-3, iron 4-6, gold 7-9, diamond 10, netherite with Rebirth; priority 15-16, so a rarity pack at 20 such as the Apotheosis one wins). None is required to build or run.

## License
Copyright (C) 2026 Dankest0. Licensed under the GNU GPL v3 or later. See LICENSE.
