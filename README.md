# Creeper Rearranged

A Minecraft mod that introduces camouflaged variants of creepers.

[中文说明](doc/i18n/README_zh_cn.md)

## New mobs

### Honeeper

A honey-themed creeper variant that wears a bee nest on its head.

**Spawning and creation**
- When a creeper spawns naturally inside a `12*8*12` block area around a bee nest, it spawns as a honeeper instead.
- A naturally spawned honeeper starts with a random honey level: 60% at 0, 25% at 1, 10% at 2, 5% at 3 (full of honey).
- Right-clicking a vanilla creeper while holding an empty bee nest (no bees stored in it) snaps the nest onto its head and converts it into a honeeper.
- Use `/summon creeper_rearranged:honeeper ~ ~ ~ {HoneyLevel:%d}` to summon a honeeper with certain(`%d=0/1/2/3`) honey level.

**Behavior**
- Behaves exactly like a vanilla creeper.
- Pollen-carrying bees are attracted to the nest on its head; when such a bee comes close it loses its pollen and the nest's honey level rises by 1. At honey level 3 the honeeper is full of honey.
- Full-honey explosion: blast damage is halved, hit creatures get Slowness, and every destroyed block has a 30% chance to be replaced with a honey block.

**Harvesting**
- Shears on a full-honey honeeper drop 3 honeycomb; a glass bottle is filled into a honey bottle. Either harvest empties the nest, so bees have to refill it.
- Harvesting does not anger bees.

**Drops**
- Always: an (empty) bee nest and 0-2 gunpowder.
- Full-honey state: 50% chance each for an extra honey block and an extra honeycomb.

**Compatibility**
- With Jade installed, looking at a honeeper shows its honey level (`Honey Level: x/3`, plus "full of honey" at max).

### Endper

An enderman-tainted creeper variant that carries a stolen ender pearl in its chest.

**Spawning**
- When a creeper is about to spawn naturally within 8 blocks of a living enderman, an endper spawns instead.
- In the End, 1/24 of natural enderman spawns are replaced by an endper.
- Spawn with `/summon creeper_rearranged:endper ~ ~ ~` (add `{EndperHasPearl:0b}` for endper with no pearl) or its spawn egg.

**Behavior**
- While calm it only wanders. It never hunts players on its own and never detonates on its own.
- Looking it in the eye provokes it exactly like an enderman: a carved pumpkin hides you; sneaking, invisibility and the amount of armour you wear shrink the provoking distance.
- Once provoked (stared at or hurt) it screams, opens its snarling mouth and sprints at its target, then detonates 0.5 seconds after closing in. Its blast deals 1.5x a vanilla creeper's damage.
- It does not teleport when attacked and takes no damage from water or rain, but it still tries to leave water and get out of the rain.
- Below 3 hearts (of 12) it has a 1/4 chance per setback to teleport away like an enderman and abandon its target - spending its pearl to do so. After that the pearl in its chest is gone and it no longer drops one.

**Drops**
- Always: 0-2 gunpowder.
- While still carrying its pearl: 1 ender pearl.

### Crimper

A creeper variant overgrown with the crimson forest's fungus.

**Spawning**
- Naturally spawns anywhere in the crimson forest.
- Spawn with `/summon creeper_rearranged:crimper ~ ~ ~` or its spawn egg.

**Behavior**
- Behaves exactly like a vanilla creeper.

**Drops**
- Always: 0-2 gunpowder.
- Additionally 0-3 crimson materials, each one picked at random: crimson stem, weeping vines, crimson roots, nether wart block, shroomlight, crimson fungus or crimson nylium.

### Warper

A creeper variant overgrown with the warped forest's fungus.

**Spawning**
- Naturally spawns anywhere in the warped forest.
- Spawn with `/summon creeper_rearranged:warper ~ ~ ~` or its spawn egg.

**Behavior**
- Behaves exactly like a vanilla creeper.
- Endermen are drawn to it: while a living warper is within 16 blocks, an enderman stops wandering randomly and walks to within 5 blocks of it. A warper whose fuse is already burning is ignored - the enderman neither approaches nor flees, it just goes back to wandering.

**Drops**
- Always: 0-2 gunpowder.
- Additionally 0-3 warped materials, each one picked at random: warped fungus, warped stem, warped wart block, warped roots, twisting vines, warped nylium or warped shroomlight.

### Creepop

A creeper variant that drifts through the ocean inside a bubble of TNT.

**Spawning**
- Naturally spawns under water in every ocean biome, with the same spawn rules as the drowned.
- It breathes under water and is not pushed around by currents.
- Spawn with `/summon creeper_rearranged:creepop ~ ~ ~` or its spawn egg.

**Behavior**
- Behaves like a vanilla creeper while it is in water: it hunts players, lights its fuse and detonates.
- Its blast ignores water exactly like the underwater TNT's does: under water it keeps its full radius
  and damage, and the water blocks themselves are never removed.

**Popping it open**
- A sword or a trident (the item tag `creeper_rearranged:creepop_poppers`, which a modpack can extend
  with other mods' items) pricks the bubble open, and so does any arrow or thrown trident: no damage,
  no blast, it simply drops the underwater TNT it was carrying.
- Every other melee attack cannot really hurt it and lights its real fuse instead: it swells for
  1.5 seconds with the white flash and then detonates.

**Out of water**
- Out of water it can prime neither its own fuse nor a target: it stops chasing and drifts through
  the air like a soap bubble in the wind - a 3D random drift with a lot of inertia that rarely
  moves up or down.
- After 15 seconds of that it bursts harmlessly - no blast, no damage, only the underwater TNT
  drop. The last 1.5 seconds it swells *without* the white flash as a warning, and Jade shows the
  seconds it has left.
- Touching water within those 15 seconds refills the timer on the spot, and back in the water it
  hunts like every other creeper variant.
- Rain or snow falling on it pops it at once - that is a harmless burst too.

**Drops**
- Popped open or burst out of water: 1 underwater TNT.
- Killed any other way - fire, lava, suffocation, a fall, the void, another mob, an explosion:
  0-2 gunpowder.

### Cherreeper

A docile cherry-blossom creeper variant that wears a wide pink hat.

**Spawning**
- Naturally spawns in the cherry grove biome, day or night.
- Spawn with `/summon creeper_rearranged:cherreeper ~ ~ ~` or its spawn egg.

**Behavior**
- It is neutral: it never hunts or detonates on its own. Attacking it makes it fight back, and it also turns hostile when you anger bees nearby.
- While calm a wild one randomly alternates between standing and sitting, each state lasting a few seconds; a tamed one keeps the pose its owner last commanded and never switches on its own.

**Taming**
- Right-click with a honey bottle to tame it.
- A tamed cherreeper never attacks the player, even if you hit it. (Don't hit it, you monster!)
- Feed a tamed cherreeper honey bottles to restore 6 HP.
- Right-click a tamed cherreeper to make it sit or stand. A cherreeper you forced to sit stays down and does not move, even when it is hurt.
- A standing tamed cherreeper follows its owner like a cat or dog: it walks back when the owner is more than 10 blocks away, and teleports if the gap grows past 12 blocks.

**Drops**
- Always: 0-2 gunpowder.
- Additionally 0-3 cherry materials, each one picked at random: cherry leaves, cherry log or pink petals.

**Cosmetics**
- Renaming a cherreeper to `color` (case-insensitive) swaps its texture to `cherreeper_color`.

### Phanper

A phantom that carries a block of TNT and turns its dive into a suicide bomb.

**Spawning**
- Each night there is a 1/13 chance that a phanper is summoned high above a random player, like the vanilla phantom spawner.
- Every naturally spawned phantom has a 1/3 chance to be replaced by a phanper.
- Spawn with `/summon creeper_rearranged:phanper ~ ~ ~` or its spawn egg.

**Behavior**
- Like phantoms it circles high in the sky, then dives at you. A dive commits to your position at the moment it starts and explodes whenever you are within 1 / 1.5 / 2 blocks of it during the dive on easy / normal / hard difficulty; only a dodge beyond that distance makes it miss (blast radius 3, respects the `mobGriefing` rule).
- Dodge the dive and the phanper cannot explode; it simply flies back into the sky and may try again.
- Unlike phantoms it never burns in daylight, and during the day it does not attack players unless you attack it first; at night it hunts like a phantom.
- Like phantoms it is scared of cats.

**Drops**
- Always: 0-2 gunpowder (more with Looting). It never drops phantom membrane.

### Creepaler

A pale creeper variant from the pale garden that freezes while it is being watched.

**Spawning**
- If a version has no pale garden, half of the naturally spawned creepers in the dark forest will be replaced by a creepaler instead.
- Spawn with `/summon creeper_rearranged:creepaler ~ ~ ~` or its spawn egg.

**Behavior**
- A creepaler sleeps by default, and only wakes when a player watches it from within 12 blocks.
- While a player's gaze is on it, it freezes completely: it cannot move, turn, melee attack, mount anything or be pushed, and it stops all animation. It never disappears in daylight like the creaking.
- Once nobody is watching it and it has no target, an active creepaler falls back asleep; otherwise it sprints at players at about 8 m/s and detonates like every other creeper variant.
- Like the creaking, a player counts as watching when they are in survival or adventure, are not on the creepaler's team, the line between them is free of solid blocks within 32 blocks (glass, stained glass, tinted glass, iron bars and powder snow do not block) and the angle between their gaze and that line is under 60 degrees. A carved pumpkin hides your gaze; a sleeping creepaler only wakes when you are within 12 blocks.

**Drops**
- Always: 0-2 gunpowder (more with Looting).
- Killed during the day (no thunderstorm): 1 gray dye; at night or during a thunderstorm: 1 orange dye.

### Creepot

A creeper variant that sleeps inside a terracotta pot. Dormant pots are buried in suspicious sand and suspicious gravel and can be dug out with archaeology.

**Spawning and creation**
- Brushing a suspicious sand or suspicious gravel block can dig out a sleeping creepot item; the chance matches the other rare archaeology loot.
- Using the sleeping creepot item on the ground places a sleeping creepot, still dormant.
- One in ten trial chamber decorated pots grows into a sleeping creepot instead.
- Spawn with `/summon creeper_rearranged:creepot ~ ~ ~` or its spawn egg.

**Behavior**
- A placed sleeping creepot stays dormant until a player wakes it: a right click wakes it neutral, an attack (left click) wakes it hostile on the spot.
- A neutral creepot never hunts players; hurting it turns it hostile, and once hostile it chases at half a vanilla creeper's walking speed.
- A hostile creepot whose target is farther than 16 blocks rolls after it instead of walking, sprinting at 2.25x a vanilla creeper's speed.
- Like a decorated pot, a creepot carries one storage slot: a right click puts the whole held stack in when there is room (don't put your weapon in!). The slot's contents drop when it is defeated, disappear when it explodes.
- Its blast is 0.75x a vanilla creeper's.

**Drops**
- Always: 0-2 gunpowder and 0-2 bricks (both more with Looting), plus 0-3 pottery sherds chosen from the plenty, heartbreak and burn sherds.
- A trial chamber creepot is born holding its pot's loot in its storage slot, and it drops along with the storage when defeated.
- Creepots that die to their own explosion drop nothing.

### Wiskelper

A nether-fortress creeper variant, carrying a soul corrupted TNT. It replaces 2% of the natural wither skeleton spawns in nether fortresses and plays like a vanilla creeper, except that its blast is only 0.8x as wide.

**Spawning and creation**
- 2% of the wither skeletons that naturally spawn in nether fortresses are wiskelpers instead.
- Spawn with `/summon creeper_rearranged:wiskelper ~ ~ ~` or its spawn egg.

**Behavior**
- Every 12-18 seconds it absorbs soul power for 3 seconds: while absorbing, every creature within 8 blocks - except wither skeletons, other wiskelpers, the wither and the withper boss - is struck by a 5-second wither effect.
- Its blast is 0.8x a vanilla creeper's.
- It counts as undead.

**Drops**
- Always: 0-2 gunpowder and 0-2 coal (both more with Looting), plus 1 soul corrupted TNT.

### Withper

A wither-like creeper and a boss mob.

**Spawning and creation**
- Place three wither skeleton skulls on a T of soul sand or soul soil whose centre block (directly under the middle skull) is a soul corrupted TNT; placing the last skull summons it.
- Spawn with `/summon creeper_rearranged:withper ~ ~ ~` or its spawn egg.

**Behavior**
- Like the wither, it wakes at a third of its health and heals back to full during its 4-second invulnerable wake-up.
- Once near its target it stops and charges for 15 seconds, then detonates: the blast is twice as powerful as a charged creeper's. While charging, an independent white notched bar appears beneath the boss's health bar.
- When the target flees beyond 6 blocks, hides behind a wall out of line of sight, or is lost entirely, the charge drains back down at the same speed it built up.
- When its health is dropped to 150 it changes phase: the current charge is interrupted, health locks at 150, it charges 1.5 seconds and detonates a charged-creeper-level blast; after the blast it unlocks its health, turns single-headed, summons three wiskelpers, and moves 1.5x as fast.
- If its own 15-second charge detonates before it is dropped to 150, it detonates the phase-one blast, then its health drops to 150, it turns single-headed and summons three wiskelpers.
- In phase two it charges 30 seconds, then detonates a blast three times as powerful as a charged creeper's - and that blast kills it.
- It is undead.

**Drops**
- Only when it is killed: always 2 nether stars and 16 gunpowder.

### Sculkper

A deep-dark creeper variant that grew out of sculk - a listener rather than a hunter.

**Spawning**
- Spawns naturally in the deep dark at a very low rate, at most one per spawn.
- If a sculk shrieker stands within 5 blocks horizontally (and no more than 1 block higher or lower) of where it spawns, one extra sculkper appears beside it.
- Spawn with `/summon creeper_rearranged:sculkper ~ ~ ~` or its spawn egg.

**Behavior**
- It has 50 HP (25 hearts) and otherwise behaves like a vanilla creeper - except that it never hunts players and never swells on its own; only being attacked makes it lock onto its attacker.
- No action of its own - walking, being hurt, priming its fuse, exploding - produces a vibration, and wardens never treat it as a target.
- Like a warden it listens for vibrations within 16 blocks. When the vibration came from a living creature it stares at that creature for 15 seconds.
- Every third vibration signal it shrieks for 5 seconds, then summons a warden within 24 blocks (two wardens with a 0.2% chance).
- When attacked it chases its attacker and, once within 3 blocks, charges for 5 seconds before detonating: power 4, like a block of TNT, but the blast never destroys blocks. If the target escapes beyond 7 blocks or out of sight, the chase fuse dies out again.
- Flint and steel or a fire charge can also prime it; an ignited fuse always burns to the end.
- Left alone for 5 minutes, it has a 55% chance to sit down and rest for 1 minute, gaining 15 seconds of Regeneration I; being hurt or shrieking ends the rest.

**Drops**
- Always: 0-3 gunpowder.
- 50% chance for one random sculk block: sculk, sculk vein, sculk catalyst, sculk sensor or sculk shrieker.
- 5% chance for a hushed bell.

### Lava Creeper

A basalt deltas creeper born of magma - it walks on lava like a strider and fights from a distance instead of sneaking up on you.

**Spawning**
- Spawns naturally in the basalt deltas regardless of light level, and periodically also spawns on lava.
- Spawn with `/summon creeper_rearranged:lava_creeper ~ ~ ~` or its spawn egg.

**Behavior**
- Like a strider, it walks on lava.
- Immune to fire and lava; snowballs, splash water bottles, rain and water cannot damage it either.
- While its health is at least 6, it fires one fireball at its target every 5 seconds. After every three fireballs, the next shot becomes a magma cube spit: a randomly-sized (1 to 3) magma cube spawns 3 blocks straight ahead.
- When the target is farther than 10 blocks, it sinks into the ground, teleports to a random spot within 5 blocks of the target and erupts back out. Each teleport needs a 15-second cooldown.
- Below 6 HP it stops digging and firing fireballs, and uses a normal self-destruct attack instead.

**Drops**
- Always: 0-1 magma cream and 1-3 gunpowder.
- 25% chance for 0-2 of one random basalt deltas block: basalt, blackstone or magma block.
- Killed by a player or a player-tamed wolf: 5 extra experience.

### Soul Valley Creeper

A creeper variant of the soul sand valley.

**Spawning**
- Spawns naturally in the soul sand valley regardless of light level.
- Spawn with `/summon creeper_rearranged:soul_valley_creeper ~ ~ ~` or its spawn egg.

**Behavior**
- It behaves like a vanilla creeper.
- Its blast cannot kill it - it just loses its soul. A soul-lost soul valley creeper can no longer be ignited, walks slower, and keeps at least 8 blocks away from anything hostile.
- Every 10 to 100 seconds it picks a random creature more than 6 blocks away - never another creeper - as its ram target, winds up for 2 seconds and dashes at it. On contact it deals 6 / 8 / 10 damage by difficulty.
- A rammed creature never turns hostile toward the soul valley creeper.

**Drops**
- Always: 0-3 gunpowder.
- 75% chance each for 0-1 soul sand, soul soil and bone block.
- Killed by a player or a player-tamed wolf: drops 3 experience.

## New items

### Hushed Bell

A small instrument that swallows vibration signals.

**How to get it**
- Wardens and sculkpers each have a 5% chance to drop one.
- Each chest of an ancient city - the standard chests and the ice-box variant - has a 0.78% chance to contain one.
- It has 256 points of durability, stacks to 1, and can be enchanted with Unbreaking, Mending and the Curse of Vanishing.

**Behavior**
- While held in either hand (main or off hand), every action of yours that would emit a vibration is silenced: neither wardens nor sculk sensors perceive it.
- Each absorbed vibration costs 1 durability; when the bell's durability runs out it breaks and disappears.

## New blocks

### Warped Shroomlight

A warped-forest twin of the shroomlight. It behaves exactly like the vanilla shroomlight - light level 15, hardness 1, mined fastest with a hoe and dropping itself - and only its texture differs.

**How to get it**
- The shroomlights carried by a huge warped fungus are warped shroomlights instead: both the fungi that generate naturally in the warped forest and the ones grown by using bone meal on a warped fungus.

### Underwater TNT

A TNT that keeps its full blast power under water; everything else is vanilla TNT. It has the same
instant breaking time, sound and 4 second fuse, it can be ignited by redstone, flint and steel, fire
charges, burning arrows, fire spreading onto it and dispensers, a blast that destroys it primes it
again with a shortened fuse, and it drops itself when mined.

**How to get it**
- There is no crafting recipe: it is creative-tab only (or `/setblock` / `/give`).

**Behavior**
- Its blast treats water as if it was air, so an explosion under water destroys blocks exactly like
  one in the air. The water blocks themselves are never removed, and a waterlogged block only resists
  with its own material instead of vanilla's extra 100 from the water.
- Like vanilla TNT it belongs to `minecraft:enderman_holdable`, so endermen pick it up.

### Soul Corrupted TNT

Soul theme TNT variant, driven away cats, piglins and piglin brutes.

**How to get it**
- Similar recipe as TNT, with sand or red sand replaced with soul sand, and the item at the center is soul torch.

**Behavior**
- Most of its behaviors are the same as TNT. 
- Drives cats, piglins and piglin brutes out of the aura.
- Every creature the blast damages is struck by 5 seconds of Wither.

## Client config

Client-side options are stored in `config/creeper_rearranged-client.toml` and can also be edited in game from the mod list's config button.

### Enable Slimmer Models

*Default: enabled.* When enabled, redundant model faces of some creeper variants are culled.
