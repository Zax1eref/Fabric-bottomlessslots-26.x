# Bottomless Slots

A Fabric mod for Minecraft 26.3. One slot holds up to 1,000,000,000 of an item.

- **What it is for:** everything that stacks, and also what the normal game keeps apart, such as potions, water buckets, milk, totems, ender pearls, beds, boats, minecarts, enchanted books and saddles. It works in the inventory, chests, barrels, hoppers, furnaces and every other slot.
- **What still does not stack:** tools, weapons and armor that wear down, because each of them has its own wear. Bundles and filled shulker boxes, because what you put into one of them would be in all of them. Books that can still be written in, because the text would be in all of them. Lava buckets, because a furnace throws the empty bucket on the ground while there is more lava in it, and no hopper gets it. Items of other mods that are allowed only once in a slot.
- **The number on the slot** is short, and the more there is, the smaller it gets: `1.2K`, `45M`, `1B`. Hold the mouse over the item to see the exact number.
- **On the ground**, items of one kind come together in one pile, and a broken chest drops each slot in one piece.
- **As before:** redstone comparators measure chests in the same way, trades cost at most 64, and an anvil takes one book. A grindstone wants enchanted books one by one. Shift-clicking a recipe crafts up to 1,000 times at once.

Why not more: the game counts with numbers up to 2,147,483,647. One billion is the greatest round number of which two full slots can still be added up. Above that, the game would add one item to a full slot, get a number below zero and delete everything in it.

**Before you remove the mod**, split up all stacks above 99. The normal game cannot read them and deletes them when the world loads.

The mod is needed on the server and on the clients.

`python tools/icon.py` draws the icon. `gradlew build` makes the jar in `build/libs` and plays through the tests in `src/gametest`.
