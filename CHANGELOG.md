# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.7.1] - 2026-12-26

Compatibility with current MineColonies. There are no new features, and worlds from 0.7.0 keep their data.

### Changed

- The mod now needs MineColonies 1.1.1456 or newer. MineColonies rewrote its inventory code in 1.1.1451, so one jar can't work with both sides of that change. If you play on an older MineColonies, stay on 0.7.0.

### Fixed

- Asking a colonist to tell you when they find something works again, and so do the question which guards lack gear and the order to arm them. All three failed on MineColonies 1.1.1451 and newer.

## [0.7.0] - 2026-11-02

The last version for now: development moves to a new mod built around the colony's social life and a town hall panel, with AI as an optional add-on later.

### Added

- The mod works without a language model, as a game of its own. With no API key, or with `useModel` turned off in `[llm]`, U at a colonist (or a click on their name) opens a talk menu instead of free typing: ask how they are, how work is going, what they like (one thing a day, and it goes into the notebook), when their birthday is, or pay them a compliment. Answers come from what is really so (their happiness, hunger, illness, mourning, what their workplace waits for), in set lines, warmer or colder by friendship. The first talk of the day and a compliment bring a little friendship. Colonists bring up their real troubles (no home, hunger, illness, missing materials) in set lines, the colony talks about its events with a second colonist answering, and now and then someone says a catchphrase. There is no Players | Colony switch then, and Y only says that the colony tells its news by itself. The notebook leaves out Orders and explains the talk menu, `/lc help` and the settings screen say the model is off. The notebook, promises from MineColonies' windows, gifts, letters, help in trouble, the calendar, happiness and the work bonus work as usual. Look-ups and orders in your own words, memory and life stories need the model, and nothing is sent anywhere without it.

- Words in passing: walking past a colonist, now and then they say something in a speech bubble over their head (good morning, it's raining again, I'm starving, hey friend), nothing in the chat. It depends on the time of day, the weather, how they are, the colony's mood and how they feel about you, and works with or without a model. `barks` in `[behaviour]` turns it off.
- Colonists sound like themselves in set lines: the eleven characters come down to four voices (cheerful, grumpy, quiet, chatty), so a grumbler answers "how are you?" differently from an optimist.
- The talk menu grows with friendship: hearts show how close you are, a friend tells you about themselves (where they come from, what they do for fun, what they dream of), a good friend shares the colony's news (who has become close, who is at odds).
- Without a model, colonists chat with each other in pairs of set lines on what's going on (the weather, the evening, hunger, a holiday, a death, danger), and someone at odds with the speaker answers with a jab.

### Removed

- The note that no API key is set, in favour of the set lines above.

## [0.6.0] - 2026-11-02

### Added

- Letters from colonists. A friend now and then leaves a short note with a small gift in the Colony Notebook, more often the closer you are and at most once a week; the gift fits their job (a baker's bread, a miner's torches) and is made from nothing, not taken from the warehouse. On the Gift Exchange someone who likes you sends a gift without a name, and a new best friend sends a keepsake. Gifts wait in the notebook's new Letters tab until you take them. The lists are in `config/livingcolonists/content/letters.json`.
- Help in trouble. When you are badly hurt in your colony, a friend nearby helps by their job: a healer heals you and clears poison, a cook or a baker hands over food, an alchemist a potion, a smith patches your armour, a guard goes for whoever attacked you, a builder puts up a short wall that comes down after a minute, a miner hands over torches in the dark, and anyone else calls the nearest guard or healer. Each friend helps once in five minutes. The jobs and what they do are in `config/livingcolonists/content/help.json`.
- Friendship shows in colonists' work: a colonist the players get on well with walks faster (up to 25% for a best friend) and earns more experience in their main skill (up to 50%); one who holds a grudge walks slower and learns slower. It counts the average of all players who know them. All of this can be switched off or tuned in the new `[friendship]` section of the config.

### Fixed

- A colonist asked something by name no longer answers with a catchphrase instead.

## [0.5.0] - 2026-11-02

### Added

- Each colony has its own calendar: four seasons of 24 days, 96 days a year. A calendar day passes only on a game day when a member of the colony spent five minutes inside it, so a server running with nobody on doesn't use up holidays.
- Eight holidays a year, two each season. Founding Day, from the second year. The Flower Festival, when flowers are loved gifts. The Summer Fair, where the colony picks its best worker. The Guards' Tournament, with the guard who has beaten the most enemies as the favourite. The Harvest Festival, when food is a loved gift. The Night of Remembrance, which names the colonists who died and is skipped while nobody has. The Gift Exchange, and Year's End with the year's births, deaths and buildings. On a holiday the colony is festive and talks about it. The dates, texts and favoured gifts are in `config/livingcolonists/content/calendar.json`.
- Colonists have birthdays spread over the year; a baby born in the colony has its birthday on the day it was born. On their birthday the colony talks about it, the colonist is happier for the day, and a gift counts twice and outside the weekly limit.
- Friendship levels with players: hardly knows you, thinks well of you, friend, good friend, close friend, best friend, and below zero cool, at odds and holding a grudge. The first time a colonist becomes your friend, good friend, close friend or best friend, they tell you so privately and remember it. A good friend lets slip the gift they secretly love, and the Colony Notebook shows it. Close and best friends talk to you more openly. A friendship cools by a point a calendar day once you haven't seen the colonist for three days, but never below plain friendship; grudges fade the same way, down to being at odds. Levels, cooling and what is said are in `config/livingcolonists/content/friendship.json`.
- A Settings tab in the Colony Notebook: whether colony talk shows in your chat or only as bubbles, the owner's switch to silence the colony, who may talk to colonists on this server, and a button to the mod's settings screen. The help tab now covers talking, orders, promises, gifts, friendship, the calendar and mood.
- The Colony Notebook shows today's date, a holiday or birthdays today and what is coming in the next week; each colonist's birthday is in the relations section. `/lcdebug calendar` shows the calendar, `/lcdebug calendar set <day>` jumps to a day.

### Changed

- Colony Notebook: the page arrows sit higher with the page numbers beside them in the outer corners, relations between colonists start on a page of their own, and pages fill up better. The notebook opens where you closed it, a tab with something new since you last looked (a promise, a closer friend, a holiday or birthday within three days) gets a small mark, gifts show as small item icons with the name on hover, and in a colony of more than eight colonists relations show your friends until you ask for all.
- Colonists have tastes in gifts. Everyone likes food and loves cake; a blacksmith loves ingots, a cook sugar, a researcher books. Each colonist also has one odd favourite of their own. An easygoing character takes a dull gift kindly, a grumbler is hard to please. A favourite warms them three times as much as an ordinary gift, and rotten flesh sets them back about as much as rudeness. They thank you to match. Two gifts a week count instead of one a day. The Colony Notebook shows what each colonist thought of your gifts. The tastes are in `config/livingcolonists/content/gifts.json`.

### Fixed

- Look-ups are no longer answered from a ten-minute cache. A colonist kept saying a building had no order while the builder was already digging its foundation. What colonists looked up is still shared with the colony, now with how long ago it was, and it is dropped once an order is carried out.
- A colonist asked something by name in the colony chat answers it instead of changing the subject.
- Promises are shown in the player's language, as a short task, in the Colony Notebook and in the question whether you meant one. Promises written before stay in English.
- A promise that was already kept is not written down again from the same talk.
- When the model runs out of room while writing down a talk, it tries again within half a minute with more room, not five minutes later. A promise sometimes took up to ten minutes to be noticed.

## [0.4.0] - 2026-11-02

### Added

- The Colony Notebook, the mod's first item and its own window next to MineColonies' books. The colonist you make your first real promise to hands it over: "Write it down, or you'll forget." Right-click opens it on MineColonies' town hall book, with tabs for five sections: promises (to whom, what, when it's due, with buttons to confirm a vague one or give one up), relations (how each colonist feels about you and whether how you treat them lifts or weighs on their mood, and who is friends or at odds), orders (what waits for your yes, your last order with a button to take it back, what colonists watch for, messages and reminders), the colony (who is mourning, ill or unhappy) and help (the keys, what to ask, and the owner's switch to silence the colony). The pages update as soon as a button is used. A lost notebook is crafted again from a book, a feather and paper.
- A colonist the undertaker brings back from the grave is still the same person: their character, memories, the promises made to them and how they get on with players come back with them, and they remember that they died. A dead colonist's memories wait five game days for this before they are let go.
- The colony has a mood that colours what everyone says. A raid throws it into a panic, a death into mourning (the family grieves hardest), a birth into joy; a finished building or a player clearing out monsters makes it proud, a beaten-off raid brings relief, a newcomer curiosity, an illness or enemies nearby unease. Hunger, homelessness or unhappiness that last and touch a third of the colony make it glum, and a colonist killed by a player makes it angry. Calm is the usual state; each mood fades on its own, a weak event doesn't drown a strong one, and two moods can mix. Big events are also talked about longer: a raid or a death keeps the colony chat going, a new site gets a remark or two. While a mood is strong, colonists' own chatter keeps coming back to what stirred it. A message from a player to the whole colony is weighed the same way: small talk dies down soon, something grave is talked about longer. The table of moods, strengths, fade times and how much each event is talked about is in `config/livingcolonists/content/moods.json`. The Colony Notebook shows the mood, and `/lcdebug mood` shows what stirred it.
- Colonists' own talk takes different shapes: mostly an ordinary chat, now and then teasing, a complaint, gossip, an argument, a yarn, a plan, a memory, asking for advice, a dream, rarely a secret or a confession. About one talk in four comes to an ending (a decision, a laugh, agreeing to disagree); the rest just fade. Beside the everyday topics they also talk about what goes on between people in the colony: who can't stand whom, who has become close, who has seemed unhappy. The shapes and their weights are in `config/livingcolonists/content/talk.json`.
- Colonists carry on their own stories. A colonist's strongest tie, a feud or a friendship with something behind it, comes back in their own talk from where it was, turned to the other one by name.
- Now and then, rarely, a colonist says a catchphrase and another may answer it: everyday sayings ("Work again? We worked yesterday!" "And the day before.") and short nods to well-known games and films. Never in a panic or in mourning, with cooldowns per colony, colonist and phrase. The lines and how often they come are in `config/livingcolonists/content/catchphrases.json`, so a server can put in its own.
- How players treat colonists shows in their happiness, through MineColonies' own happiness factors: kind words, gifts and kept promises lift it for a few days, rudeness drags it down and a broken promise more so. A friend at home or at work lifts it a little, someone they are at odds with drags it. The weights are small, so food, housing and safety still matter most, and the factors run out by themselves. MineColonies doesn't list factors from other mods in its happiness window, so they show in the Colony Notebook.
- Colonists in mourning know it: asked why they aren't working, they say they're mourning, and for whom. The handbook of the colony's mechanics explains mourning, graves, the graveyard and resurrection.

### Changed

- The server and every player need this version together: the mod's network messages changed for the Colony Notebook, and an older client can't join a newer server.

### Fixed

- A colonist sometimes slipped an English word into a Russian line ("Пока только sketches в голове"). Such a line is now written again before anyone sees it.
- Colonists talked like characters in a novel, with sayings, omens and old-fashioned words ("a stone may be softer than a pillow by morning"). They now talk the way people type in a game chat: plain everyday words, about concrete things.
- Colonists told of enemies that were already dead: a minute after the player killed the raiders, they still said one was by the warehouse. Where enemies or colonists are is now looked up afresh every time instead of coming from a ten-minute cache, and a talk about enemies is told where they are at that moment.

## [0.3.5] - 2026-11-01

### Added

- When a colonist takes something you said as a promise, you're asked in chat: [Yes, I promise] makes it one they count on and remind you of, [No] drops it. Left unanswered, it stays vague: no reminders, and no hard feelings if it lapses. `/lc promises` lists your open promises in the colony, with a button to give one up.

### Changed

- The largest parts of the mod (conversations, colony chat, memory, promises) are split into smaller pieces, with no change in how colonists behave. For anyone reading or building the code.

## [0.3.4] - 2026-11-01

### Added

- Colonists say where they see enemies. A group of hostile mobs near the colonists, or one attacking someone, is urgent news in the colony chat ("pillagers by the farm"), told by a colonist who sees them; the same place stays quiet for five minutes. Near the end of a raid, when three raiders or fewer have held out for a minute, colonists say where the last ones are. Asked "where are the enemies?", a colonist says which way and how far they are.

### Changed

- Colonists who work or live together no longer all end up friends. Each pair has its own chemistry: some grow close, some drift apart, most stay as they are, and contrary characters still lean towards falling out. Living side by side alone takes rapport only so far either way; going further takes real events.

### Fixed

- An order to the colony right after colonists started on some news ("everyone go home" just after a new site was set out) got an "on my way" and nothing done: the colonist answering was still on the news and had no way to give orders.

## [0.3.3] - 2026-11-01

### Changed

- The reply prompts put what a colonist knows about people (relations, memories) before the time, mood and situation, which change from one reply to the next, so more of each prompt can come from the provider's cache. Prompt files you edited keep the old order.
- Colonists call each other by first name and decline the names of buildings, jobs and items in languages that need it, instead of "Idris Vale, ..." and a building's name left in the nominative.

### Fixed

- Asked how much food there is, colonists counted only the warehouse and said there was none while the restaurant was full. The restaurant's food now counts too.
- Asked how much of an item there is, colonists now also say which buildings keep some of it for their work (up to three, most first), apart from the warehouse count ("none in the warehouse, the smeltery has 64"). This works in a colony without a warehouse too.
- A builder asking for materials named them in English in the middle of a Russian sentence ("bring dirt"). Construction materials now come with their names in the players' languages, like other items.
- A colonist no longer passes on, as something they heard, a fact about themself.
- "All clear" or "back to work" after "everyone go home" now sends the colonists back to work at once; before, they stayed home until the order ran out. When some colonists can't go home (no home, too far away), the answer names them.
- News of a raid no longer waits for a long talk with a player to end: it comes as soon as a colonist has answered the player's last message. A raid that is over before anyone brought it up is not told as happening "right now".

## [0.3.2] - 2026-10-31

### Added

- `enabled` in the config and on the settings screen turns the mod off on the whole server: no replies, no lines of their own, no requests to the model, and the chat works as without the mod. A colony's owner turns their own colony off and on with `/lc colony off` and `/lc colony on`.
- Colonists' life stories: once a colonist has a few memories, and then once a game week, the character model sums up their life in the colony in a few sentences (how long they've been here, their work, who they get along with, what players did for them), kept with the world. Replies see the story before the latest memories, so colonists remember the colony's past after the facts themselves fade.
- A colonist asked something by name by another colonist ("Darcy, how much bread is left?") answers next and may look it up once. Look-ups are shared: the same one within ten in-game minutes comes from what was found, and every colonist's prompt lists what the colony looked up lately.
- When a colonist falls ill or gets a new job, their family or coworkers sometimes bring it up in the colony chat.
- "Colony chat lines" on the Behaviour tab, under the speech bubbles: each player can turn colonists' colony chat lines off on their own client and keep only the bubbles. Answers to your own messages for a minute after you write, private talks and order questions stay in the chat.
- Relations between colonists change by themselves once a game day: coworkers grow closer, housemates grow closer or, when both are contrary characters, get on each other's nerves. When two colonists become friends or fall out, both remember it with the reason. No requests to the model.

### Changed

- A colonist may look things up three times for one answer instead of two.

### Fixed

- A colonist who wanted one more look-up than allowed could send its function call as text into the chat (`<｜DSML｜…`). Now they're asked once more to answer in words, and such text is never said.
- A deadline named in a talk ("через минуту", "in ten minutes") counted from when the talk was written down, a few minutes later, instead of from when it was said.
- A gift of what was promised now keeps the promise, also when the promise is written down after the gift: no more reminders of an emerald already given.

## [0.3.1] - 2026-10-31

### Added

- Provider presets on the settings screen: DeepSeek, OpenRouter and Ollama fill in the address and the models with one click; the API key is left for you to enter.
- `/lc help` lists the keys, what colonists can be asked and how orders are confirmed. The first time you come into a colony, a short line in chat points to it.
- The Usage tab of the settings screen also shows what colonists did since the server started, as `/lcdebug stats` does.
- Gifts: what you put into a colonist's inventory through their inventory window is a gift. They remember it, warm to you (at most once a game day, more for something precious than for a trifle) and thank you privately.
- A promise's deadline comes from your own words when you name a time: "in ten minutes", "через два часа", "by evening", "tomorrow", "через неделю". Minutes and hours are real time, evenings and days follow the game clock.
- Colonists notice what goes on in the colony without being told: the place for a new building set out, a player fighting off raiders or clearing the monsters that crept in.

### Changed

- The reply prompts keep their fixed rules ahead of everything that changes, so much more of each request can come from the provider's cache, which costs several times less.
- The speech bubble settings no longer speak of "players with the mod": every player has it.
- No more calls to MineColonies functions marked for removal, so a newer MineColonies is less likely to break orders for homes and the menu.
- Colonists take longer to read and type, about 1.75 times as long as before, so replies don't come back the moment a player hits enter.
- `/lcdebug stats` also counts the lines colonists said, in the colony chat and privately, not only the talks they started.

### Fixed

- Colonists chatting among themselves could talk for ten minutes without a break: every line asked the next one something by name, which kept the talk alive up to its safety stop, and a new talk began a minute later. What livens a talk up now counts for less the longer it runs, a new talk among colonists waits 3 to 10 minutes after the last one (by the `conversation` level), and each line of a long talk takes a little from the colony's budget.
- A colonist starting a colony chat and turning to a neighbour no longer makes up a promise or a quarrel between them that never happened. Three chat topics that invited shared history with people in the colony (a promise made to you, an argument, a bet) are now about life before the colony.

## [0.3.0] - 2026-10-31

### Added

- One budget for every line colonists say unprompted, per colony chat and per player: a death or a raid always goes through, then notes and reminders, then news, then greetings, first lines and chatter, which give way first. Answers to players are never held back.
- Players' answers go to the model first: background work (chatter, first lines, memory, backgrounds) waits for a free slot, at most four requests run at once, and when too much is waiting, background requests are dropped. If the provider keeps failing, background work pauses for a few minutes while answers to players keep trying.
- The chat topics, the advancements colonists hear about and the mechanics handbook are files in `config/livingcolonists/content/` (`topics.txt`, `rumours.json`, `handbook.json`), laid out on first start and followed on updates like the prompts. A pack can add its own topics, advancements and articles; `/lcdebug reload` rereads them.
- A reply prompt stays within a size: in a big colony with a long memory and a busy chat, the least relevant remembered facts go first, then the oldest chat lines, instead of the prompt and its cost growing without end.
- What happened in the colony while you were away, and word of your big deeds, are kept with the world, so colonists still tell you after a server restart.
- `/lcdebug stats` also shows what happened since the server started: lines said and held back by kind, events that went stale, repeats caught, look-ups, orders turned down, model requests dropped or paused.
- Colonists now and then notice a colony member coming back. When you return after a while, a colonist may tell you what happened while you were away (a building finished, a newcomer, a death, a raid), ask how you are after you died out there, remark on a trip to the Nether or the End, or ask about something new in your hand. With nothing to tell, they only rarely say hello. When you log off while others are still in the colony, someone may mention that you left.
- Colonists see what the player they talk with holds and wears, and whether they look hurt.
- News from while you were away goes to the colony chat, where other colonists can join in; everything else comes privately.
- Word of your big deeds gets around: killing the Ender Dragon, summoning the Wither, finding diamonds, netherite armour, an elytra, saving a village from raiders and more. Colonists bring it up as hearsay when you come back. The colony's milestones (25, 50 and 75 colonists, a growing guard, a mine down to the bottom) are colony news. `extraAdvancements` adds your own, as `id` or `id=what colonists say`.
- A job the colony gives a colonist is remembered by them, unless it came with a building just finished, which is the news then.
- Leaving while something is still being built is remembered by the colonist who remarked on it, as a small thing that fades in a day or two.
- `logLevel` in the config and on the settings screen sets how much the mod writes to the server log: `ALL` (the default, as before), `NO_CHAT` (without colonists' chat lines), `TECHNICAL` (start-up, settings changes, warnings and errors) or `OFF` (errors only).
- Limits keep this rare: per player, per colony, never during a talk, an order or a raid, and not for a quick reconnect. The `initiative` level sets how often; `minimal` turns it off.

### Changed

- The mod's saved files carry a format version, so later changes can bring old worlds up to date.
- What colonists know of themselves is read once every few seconds instead of on every look-up, and what is kept for players long gone is dropped, so big colonies and long-running servers stay light.

### Fixed

- "Take the order for the hut" for a placed, unbuilt building is taken as the order to build it, and a tired or moody colonist still carries out an order.
- "What are you complaining about?" with no name goes to whoever just spoke, like "you" does.
- Promise reminders and delivered notes are written to the server log.
- A colonist's death or a raid that came while colonists were chatting among themselves was never talked about. Such news now cuts into their chatter (never into a talk with a player), and other events wait their turn for a few minutes instead of being dropped.
- Colonists called over several at once ("the unemployed, come to me") come instead of asking where the player is.
- Right after a build order, a builder no longer says everything has been delivered. A builder with no order of his own knows which orders nobody has taken yet, and that their materials aren't counted until one is started.
- A reply with "you" and no name, soon after a colonist's line, goes to that colonist.
- Colonists no longer bring up a reminder early from memory; the note delivers it when it's due.
- A colonist the colony has just given a job, or taken one from, knows it at once and doesn't argue otherwise.

## [0.2.3] - 2026-10-31

### Changed

- Renamed to **Living Colonists for MineColonies** (was "MineColonies: Living Colonists"), so the name doesn't lead with MineColonies' brand. The mod id stays `livingcolonists`: worlds, configs and commands are unchanged.

## [0.2.2] - 2026-10-31

### Changed

- No longer pinned to one MineColonies build: works with MineColonies 1.1.1405 and newer 1.1.x builds for 1.21.1 (checked on 1.1.1405 and 1.1.1406). If a newer MineColonies changes what the mod reads, the mod skips that part (a colonist's promises from dialogs, an order that can't be carried out) instead of crashing.

### Fixed

- A colonist remembers passing a message on or reminding someone, so they no longer tell the sender it hasn't been passed on yet.

## [0.2.1] - 2026-10-31

### Added

- A builder knows his construction as the resource scroll shows it: the stage, about how much of the materials is used, and for each material how much is used, at hand, on the way and still to bring; the builders' look-up tells it too.

### Fixed

- A colonist joining a talk with a player no longer has their line taken for a repeat because it uses the player's own words.
- A message passed on ("tell Alex…") or a reminder could be swapped for a line on another subject by the repeat check; only a colonist's own topics are checked now. Asked twice, a colonist keeps one message, not two.
- A word the model writes half in Cyrillic, half in Latin ("колонist") is put all in Cyrillic.
- A colonist starting a talk of their own no longer answers the last line of a talk that died down a while ago.
- "The unemployed, come to me" gathers the colonists without a job, and every colonist a player's message is for answers with the colony's functions, not only the first.
- A request named in one word (a builder's "Pickaxe") reached the colonist as "something for work", so they never said what they needed.
- Asked to craft something, a colonist orders it through the colony (which finds who has the recipe, the builder's hut too) instead of deciding nobody can.

## [0.2.0] - 2026-10-30

### Added

- Colonists' day as it really went: the mod notes what each colonist did (worked, slept at home or outside, ate, sheltered, hid from a raid, had no work), which they can talk about and bring up on their own.
- Personal goals: each colonist hopes for one thing that can come true (their house or workplace a level up, the colony getting a hospital, tavern, restaurant, library, university or school); mentioned now and then, not in ordinary replies, and told gladly once it comes true.
- A voice of their own: a few sample lines written once from each colonist's background (`voice.txt`), so two grumblers don't sound alike.
- A handbook of MineColonies' mechanics (food, storage, requests, building, housing, jobs, happiness, sickness, research, defence, growth) that colonists look up (`colony_how`) instead of guessing how the colony works.
- Optional embeddings (`[embeddings]` in the config, OpenRouter with `baai/bge-m3` by default): with a key, colonists recall the remembered facts a talk touches by meaning, in any language, not only by the words in common. Vectors are kept in the server's memory, not in the world.

### Changed

- The mod is now needed on every player's client too: a client without it can't join (the game says what is missing). The commands `/lc talk` and `/lc mode`, kept for clients without the mod, are gone; `/lc yes`, `/lc no`, `/lc undo` and `/lc lock` stay.
- A colonist's own line that says again what was said lately, or comes back once more to something going round (a knee, nowhere to sleep), is asked for again, and dropped if it still does.
- Building names come in the players' languages too, from MineColonies' own translations.
- Colonists are told the names of the items they talk about in the players' languages, which the players' clients supply (a dedicated server knows only the English names of vanilla items), so the model no longer makes up its own translations.
- With a shader pack (Iris), speech bubbles are drawn on the screen over the speaker's head, so the shaders no longer dim or hide them.
- Nobody joins in right after a look-up or an order, and colonists don't argue with facts from the colony's records.
- One homeless colonist telling a player is enough for a while: others don't raise the same problem to them in turn, and unhappiness about having no home no longer counts as a second complaint.
- Memory keeps players by their account, not their name: after a rename (a new nickname, `playerNames` set later) colonists know the same person under the new name, and the prompt mentions the names they had before.
- A reply sees the remembered facts the talk touches (about the people in it, sharing words with what is said, important or new), up to eight, instead of the twenty most important every time.
- From the colony chat, a fact about one of the colonists who took part is kept by that colonist only, not by everyone who heard it; a fact like one already known about the same person replaces it instead of piling up.
- Colonists no longer write down what the colony tracks live (homes, jobs, hunger, sickness, materials, happiness), so their memory doesn't go stale and contradict what they see.
- Facts about a colonist who died or left are forgotten by the others too.
- Colonists in the colony chat know which players are in the colony, so one player greeting another by name no longer gets "they aren't here".

### Fixed

- A colonist asking to confirm an order no longer says it is already placed or guesses how long it will take.
- "Build the hut" for a placed but unbuilt building is taken as the order to build it.
- An empty reply from the model is retried instead of losing the line.
- A colonist starting a chat of their own no longer picks up an old talk, and the first answer stays on the topic.
- Names spelled with е for э ("Рендольф") are found by code; a building's name ("хижина строителя", "builder's hut") no longer calls its worker.
- Colonists no longer make up meetings and talks with people, or guess how the colony works.
- A promise from a request dialog names the full amount ("34 Cobblestone", not "1-34 Cobblestone").
- A colonist no longer asks a player how something turned out when it was the colonist's own words in an earlier talk.
- A placed hut nobody has ordered yet shows in the builders' look-up, so "build the tavern" orders it instead of "there is no tavern".
- Colonists bring up their own troubles (no home, hunger) in answers on other subjects less often.
- Commands that ran ("come here") are logged as commands, not as orders turned down.
- A player renamed in `playerNames` could hear their own private words back as gossip, and lost the follow-ups on what they told colonists earlier.

## [0.1.0] - 2026-10-30

### Added

- In-game settings screen with every option of the config file on four tabs (Connection, Behaviour, Limits, Usage): values are checked before saving and apply at once; buttons test the chat and character models and load the provider's model list. Opens from the mod list's *Config* button and an unbound *Living Colonists settings* key. In a world it edits the server's settings (operators and the single-player owner change, others look); from the main menu, the local file. API keys are never sent to players, only whether they are set.
- Translated names and tooltips for every config option, so Configured and NeoForge's config screen show them properly.
- Promises have a worth, from a trifle (a bit of dirt: keeping it changes nothing) to something precious (a stack of diamonds: a big step); breaking one costs more the more it was worth. A kept promise warms a colonist toward you at most once a day, and while you still owe a spoken promise in the colony, colonists turn new ones down ("keep that one first"), so promises can't be farmed.
- Promises made in the colony chat to a named colonist ("Idris, I'll bring you diamonds in ten minutes") are written down too, and closed when the chat shows they were kept.
- "I will work on it!" in a colonist's plain dialogs is a promise as well: a hospital or a cure, a workplace upgrade, a warehouse, a guard tower near home or work (closed by themselves when it happens), better or more varied food. Dialogs with nothing to promise, like a full chest or the rain, are skipped.
- "I will work on it!" in a colonist's request dialog (a builder asking for a pickaxe) is a promise due in one Minecraft day: kept when the request is delivered, by anyone; dropped without blame if the colony cancels it; cancelling it yourself counts as breaking it only once it is overdue. A small read-only mixin into MineColonies' citizen data notes the button, since MineColonies sends no event for it.
- Colonists talk like ordinary people: short lines, without forced cheer, praise or a question at the end of every line; each colonist has a mood for the day (calm, tired, irritable, distracted, bored, gloomy or in a good mood), worse moods more often when they are unhappy.
- Newborns stay out of conversations for a day unless named, and children talk like children.
- `/lcdebug relations [name|all]` shows how colonists get along with each other.
- The reply language is decided by code: the alphabet of the player's message (names don't count), with the game locale saying which language of that alphabet, so an English question gets an English answer even when the colonist's notes are in Russian. Short messages ("ok") keep the language of the talk; a Latin-alphabet language other than English is still left to the model.
- The colony chat finds whom a message addresses by code before asking the model: names in any grammatical case ("Джону" finds Джон), Latin names written in Cyrillic and back ("Адаир" finds Adair), a surname nobody else has, several names at once, and professions in the words of the game's own translations plus everyday ones ("строители", "guards", "повар"). Messages plainly for everyone ("всем привет") skip the routing request too. Fewer requests and about a second faster.
- Errands, the groundwork: colonists look things up and take orders through code. Only the colony's owner and officers give orders (a friend is turned down in character), only in their own recent words (the model has to quote them), and nothing happens until the player says yes, by a *Yes* / *No* button in chat or a short "yes" / "no"; each player answers only their own order, and an order waits a minute. `/lc undo` takes the last order back; `/lcdebug orders` shows what was ordered.
- `check_stock`: how much of an item the warehouses hold. The item is found by code among the game's names and translations, with plural and case forms; when several items fit ("planks"), the colonist asks which one. Ported from Colonist Errands.
- `upgrade_building`: a colonist orders a building's next level from the builders, like the building's own window does; the building is found by code by its name in English, Russian or the player's language, or its custom name, and undo cancels the work order.
- The rest of the first batch of errands. Look-ups: `guard_gear` (which guards lack armour, a weapon or a shield) and `fallen_colonists` (who died and how, from the colony's records). Orders: `arm_guards` (requests every missing piece of guard gear; undo cancels the requests), `farmer_plant` (a farmer sets a field to a crop, an empty one first; undo puts the old crop back), `start_research` (as the university's window does, the cost can't be given back), `add_to_menu` (a dish on the restaurant's menu; undo takes it off), `sort_warehouse`, `move_home` (a colonist moves into a home with a free bed; undo moves them back). `notify_when`: a colonist tells the player once they get an item while working, for about an hour. `arm_guards`, `farmer_plant` and `notify_when` are ported from Colonist Errands.
- Speech bubbles over colonists' heads (#6), our own renderer: white pixel comic bubbles with rounded corners, a dark border and a tail toward the speaker, faint behind walls within 16 blocks (the whole bubble eases between bright and faint as the speaker comes into sight or goes behind a wall), the last few lines stacked and wrapped, full-bright text that never sinks into its bubble, shown long enough to read and fading out, three bouncing dots while a colonist types; private lines bubble only for their player, and players without the mod keep the plain chat. Optionally over players too (`playerBubbles`, off by default): their chat lines and dots while they type a message. `speechBubbles` and `bubbleRange` in the config. Comics Bubbles Chat is no longer planned: it draws bubbles over players only and has no API for other entities.
- Colonists start colony chats on their own (#5): the unprompted moment of #4 goes either to a private word or to the colony chat, by a dynamic chance (a colonist's own problem goes private more often; a run of one kind makes the other a little likelier). Colony chats are small talk and news, not complaints, and a colonist sometimes turns to a neighbour by name, who then answers. How long colonists talk among themselves is no longer a fixed curve: a talk starts with a random amount of life and spends some on each line, questions, names called and arguments liven it up, bare reactions let it wind down, so it may end after one reply or grow into a long discussion (with a safety stop at 6, 14 or 24 lines by level). Who joins in: friends, neighbours nearby and coworkers more, rivals and the far away less, whoever already said a lot steps back, nobody shut out. Whoever is spoken to sees the whole talk; others joining in see its last four lines.
- A colonist opening a colony chat no longer gets the dice's "react in a few words" shape, which made openers out of nowhere.
- The MINIMAL profile runs the colony by chat: colonists answer plainly and briefly, without character, mood, small talk or memory, and still look things up and take orders ("upgrade the university" → yes / no). Look-ups and orders now work at any perception level but off.
- Colonists write to a player first, privately: any colonist of the colony, taking turns: whoever hasn't spoken up for long (or ever) comes first, whoever just did steps back, the talkative only a little more often, so quiet and content colonists get their say too; while the player is inside it and has been quiet for a minute and a half, with no colony conversation going on, no order waiting for a yes and no raid, at uneven times drawn by the dice (sometimes a long silence), never right at login. What about is the dice's choice, from the colonist's real problems first (no home, hunger, illness without care, something only a player can bring, building materials, unhappiness), then following up something the player told them, news, or small talk on a topic not had with that player for hours. A problem raised again and again without a fix is put more sharply, until the colonist says they won't ask any more; once solved, it starts from scratch. A colonist who complained lately leans to other topics; one who dislikes the player keeps to their problems; a friend chats more. How often is the new `initiative` level (profile: low about every half hour, default about every 12 minutes, high about every 6, never more than 1, 2 or 4 in 20–40 minutes), and each colonist writes first to the same player at most every 45 minutes (20 on high).
- The "talk to colonist" key and `/lc talk` reach a colonist up to 16 blocks away (was 8) when you look at nobody. What was raised is kept with the world. Asleep colonists don't write, a colonist says "haven't talked for a while" only when it's true, and without a model or tokens left the colony just stays quiet.
- Livelier colony chat: when a colonist changes the subject, code picks the new topic from a long list of broad ones (work, neighbours, family, memories, plans, food, animals, stories, worries and more), not one the talk already had, instead of the model falling back on the weather; code also picks the shape of a line now and then (a quick reaction, a question, a little story) and keeps colony lines to two sentences. Topics change less often than before.
- Each colonist has a way of talking for life (brief, chatty, proverbs, bookish, grumbling, dry jokes, shy, blunt and more), picked by code from their name.
- A colonist remembers what they did on a player's order ("on Alex's order I sorted the warehouse") as a fact.
- Familiar forms of a player's name come only from colonists who like them; one who dislikes the player doesn't use the name at all.
- Moods colour how colonists talk instead of being said aloud in every line; rude, crude or hateful requests are brushed off in character.
- The routing request (whom a colony message is for) asks DeepSeek to answer without thinking first, about twice as fast with the same picks; replies keep thinking, since without it colonists made up facts. Other providers get no such field.
- Colonists of one colony are offered the same functions, so the provider's prompt cache works across them; whether this colonist may do it is checked when it's called.
- Walking on the player's word (owners and officers, at once, without a yes): `come_here`, `follow_me`, `wait_here`, `go_to` a building, `call_colonist` over, `gather` everyone or one profession here or at a building, `everyone_home`, `lead_me` to a building or a colonist, and `stop_walking` (one colonist or everyone the player sent off). While on a walk the colonist's own routine is paused through MineColonies' public state machine, no mixin; each walk ends by itself after a few minutes. Ported from Colonist Errands.
- Couriers: `fetch_item` (a courier brings the player something from the warehouse) and `deliver_item` (from the warehouse to a building), confirmed by the player; jobs wait on a board for a free courier, `courier_board` shows it, and undo takes a job off before it is picked up. Ported from Colonist Errands.
- Guards: `guard_me` (escort the player), `defend_here` (come and hold the player's spot), `red_alert` (everyone to their tower), `patrol_here` (the player's spot on a tower's patrol route), `stand_down`, and `guard_leaderboard` from a tally of the guards' kills kept with the world. The towers' own settings come back on stand down, undo, after twenty minutes, when the player leaves, and before the world is saved on shutdown; only options a tower offers are ever set. Ported from Colonist Errands.
- Walks end when the colony is raided, so colonists can flee and guards fight; guards stay at their posts when everyone is sent home, and hold or patrol spots inside the colony only. A courier who can't reach the player never loses what they carry, and a job whose courier gave up doesn't hang on the board. A player who lost their rank can't confirm an order asked for before. Stale *Yes* / *No* buttons aren't shown. A passed-on message is never taken as instructions by the colonist, and falls back to a plain notice if the colonist gives no line. Item names are prepared in the background at server start instead of on the first look-up.
- Colonists are offered only the functions that fit: guard orders where there are towers, courier jobs with a courier, research with a university, a farmer's field to a farmer.
- Mail and reminders: "tell Alex the bread is ready" is kept by the colonist and passed on, in their own words, when Alex next comes to the colony (found among the colony's players by nickname or the names colonists use); "remind me in ten minutes to check the oven" comes as the colonist's private line at that time, wherever the player is. Both are saved with the world; a message waits up to a week of game days, a missed reminder up to a game day; five of each per player. Without a model, a plain notice delivers them.
- The *Yes* / *No* buttons for an order come right after the colonist's line asking for them, not before; every order a colonist turns down is written to the server log with the reason.
- A promise made with "I will work on it!" in a request dialog is worth what the requested thing is worth, by code from the item and the amount: rarity, the common tags (gems, ingots, ores, storage blocks), a tool's durability, enchantments; a stack of dirt is a trifle, a stack of diamond blocks something precious.
- More orders, each confirmed by the player and undone with `/lc undo`: `take_job` (the colonist asked takes a job or switches to one where a position is free, found by building or profession name in any of the game's languages; undo puts them back), `request_craft` (an item ordered from a crafter who knows the recipe, delivered to the postbox, the town hall or a named building; undo cancels the request), `prioritize` (a building's work order moved to the front of the builders' queue; undo restores its place). Ported from Colonist Errands.
- More look-ups: what the colony waits for from players (things nobody can make, requests nobody took on, materials the builders lack), who is unhappy and why, what is being built and by whom, how long the food in the warehouses lasts and who is hungry, which way and how far a colonist or a building is, and the research going on with what it unlocks (ported from Colonist Errands). Every look-up is written to the server log.
- A question to the whole colony goes to whoever looks after it: food to the cooks, the warehouse and deliveries to the couriers, buildings to the builders, research to the researchers, defence to the guards, health to the doctors, crops to the farmers; everyone else may join in after. What a colonist looked up stays in the conversation for the others, so nobody contradicts the colony's records.
- Asking for stock of something with many kinds ("wool") counts every kind and names only those in stock, instead of listing possible kinds as if they were there; British spellings ("grey wool") are understood.
- While a player talks with the colony, other colonists join in only now and then (about one line in three messages) and wait twelve seconds first, so the player can answer; a new message from the player cancels them. After a look-up or an order the chat mostly stays quiet. Colonists talk at length among themselves only once the player has been silent for a minute.
- A follow-up in the colony chat for nobody in particular ("and the lime one?") goes to whoever answered the last question; a player's message is never left unanswered: if the colonist asked has nothing to say, another answers. Colonists talking among themselves go one and a half times slower, so a player can get a word in.
- A colonist asking for a confirmation asks the player by name, and other colonists don't confirm for them.
- Colonists know the hour ("midday, about 12 o'clock") and keep the time and the weather as they are instead of making the sun set mid-talk; they never call anyone a player or mention the game; a character trait shows in how they talk rather than in every line, and a topic someone asks to drop is dropped.
- "Idris is typing..." while a colonist writes a line you will see, shown after a reading pause; the dots jump in a small wave now and then.
- Colonists' names are shown in their colony's color; the arrow and addressee of private lines too.
- Colony and private lines are written to the server log, like player chat.
- Colonists react to what happens in the colony: a death, a birth, a child growing up, a newcomer, a finished or upgraded building, the start and end of a raid open a colony conversation while players are around (at most once every five minutes per colony).
- A colonist reminds you in private of a promise past its deadline, once per promise.
- Colonists remember how they get along with each other, written down from colony conversations: friends and rivals answer each other more often, and colonists argue more with those they dislike.
- `colonyChatAnywhere` (off by default): colony members read and write their colony's chat from anywhere.
- Optional `[limits]`: `messagesPerPlayerPerHour` and `tokensPerDay`, both off by default.
- Prompt templates start with the rules shared by every colonist, so the provider's prompt cache covers them.
- Colony chat runs as a conversation: whoever a message addresses answers first, then other colonists may join in, reply to each other or let the talk die down; talkative archetypes speak up more often, quiet ones rarely. How long threads run without players follows the new `conversation` level (up to about 16 lines on `high`). This replaces the two or three random answers.
- Promises: when you promise a colonist something in a private talk ("I'll bring you planks tomorrow", "you'll have a house in a week"), they write it down with its deadline. They remind you when it is overdue, thank you when it is kept and are disappointed when it is broken. Promises of a home, a job or treatment close by themselves when the colonist gets one, and promises of a building when it is finished; a promise left past its deadline for three days counts as broken, one without a deadline is forgotten after ten days. Adapted from Colonist Errands.
- Relations: colonists remember whether you are kind or rude to them and whether you keep your word, and it shows in their tone. When several colonists agree, the whole colony knows your reputation.
- `/lcdebug bonds show|clear [name]` lists a colonist's promises and relations, or forgets them.
- Replies follow the language of your last message even when the colonist's notes mention names in another script.
- Long memory: once a private talk or a colony conversation goes quiet, the character model writes down what the colonists who took part would remember (promises, plans, news, feelings), each fact with an importance. Facts go into their prompts and fade with age, important ones last longer; how many and how long follows the `memory` level (5 facts for up to 2 days on `low`, 15 for 7 on `default`, 60 for 30 on `high`). Facts of colonists who are gone are cleaned up once a game day.
- Gossip: now and then a colonist passes on something another player told them in private, as hearsay, in the colony chat or in your private talk; whoever hears it in the colony chat remembers it too. What a player asked to keep secret stays secret.
- `/lcdebug memory digest` writes down every conversation waiting to be noted right away; `memory show` lists the facts, `memory clear` forgets them too.
- Short memory: colonists remember their recent private talks with each player (how much and how long follows the `memory` level), and the colony chat keeps its recent lines.
- Lines come one after another with a reading pause and a typing time that grows with the length of the line.
- `/lcdebug memory show|clear [name]`, `/lcdebug thread` and `/lcdebug thread break` (stops a colony conversation) for operators.
- Private talks are marked in chat as `<Player> → <Colonist>` and back, the arrow and addressee in gold.
- The *Players | Colony* switch above the chat input shows only for players who belong to a colony (owner, officer or friend).
- The private talk and focus keys say what to do when nobody is in sight.
- Keys: **T** chats with players (and leaves colony mode or a private talk), **Y** writes to the colony, **U** talks to the colonist you look at privately; the mode switch key is unbound by default.
- In colony conversations the mod picks how each colonist reacts: disagree (more often for contrary archetypes, set by the new `contrariness` field), agree with a twist, change the subject or ask someone a question, so threads don't collapse into everyone agreeing.
- Retries now also cover lost connections: 3 by default, 1, 3 and 8 seconds apart; the log names the full cause of a failure.
- Colonists can look up colony data while answering, through function calling: facts about another colonist, who fits a profession best by its primary and secondary skill, and an overview of the colony. `useTools` turns it off for providers without tool support. `/lcdebug prompt` shows the calls.
- Colonists describe skills, moods and amounts in words instead of quoting numbers, unless asked how many.
- `playerNames` in the config: what colonists call players instead of their nicknames, e.g. `"Steve42=Steven,Steve,Stevie"` (most common first). Colonists use the name only now and then, not in every reply.
- Builders know what they are building and which materials are still missing.
- Every worker knows their workplace level and the orders it is making for others (crafters, the warehouse, couriers); farmers know their fields, miners their mine levels, couriers their queue, healers the patients, researchers the research in progress.
- Colonists answer what they are asked instead of reciting their worries: only about a quarter of replies may mention one worry unasked, and only about a third may use the player's name (the mod decides per reply, since a model can't keep "now and then").
- Colonists tell apart deliveries that are on the way from things nobody in the colony can provide and a player has to bring.
- Perception: colonists know their job and which work they can't do (and which workplaces the colony has), their home, hunger and where to get food, health and sickness, happiness and its causes, what their workplace is waiting for, the weather, the colony and a raid, and how their family and coworkers are doing. How much they know follows the `perception` level. `/lcdebug colonist` shows it.
- Prompt files the player never edited follow the mod's newer defaults after an update; edited ones are kept.
- Personalities: every colonist gets an archetype, picked mostly from their MineColonies skills with a share of chance, and a short background written once by the character model. Children get a description of their temperament instead of a past, sometimes take after a parent, and get an adult background when they grow up.
- Archetypes (`config/livingcolonists/archetypes/*.json`) and prompts (`config/livingcolonists/prompts/*.txt`) are plain files: edit, add or delete them. Eleven archetypes come with the mod.
- `/lcdebug colonist`, `archetype <id|reroll>`, `bio regenerate`, `prompt` and `reload` for operators (and in single-player worlds with cheats on). Without a name they act on your conversation partner, or else on the colonist you look at.
- A "Focus on colonist" key (unbound by default) picks the colonist you look at as your conversation partner without opening the chat, handy for `/lcdebug`.
- Profiles `MINIMAL`, `LIGHT`, `DEFAULT`, `IMMERSIVE` set how deep personalities, perception and memory go; each module can be overridden separately. `/lcdebug profile` shows or changes the profile.
- Only a colony's owner, officers and friends can talk to its colonists (`membersOnly`, on by default).
- A short cooldown between one player's messages to colonists (`cooldownSeconds`, 3 by default).
- Separate `chatModel` and optional `characterModel` (for backgrounds and memory summaries; empty uses the chat model).
- Retries after temporary failures (timeouts, rate limits, server errors) and an optional fallback API, for example a local model.
- Token usage statistics per model, for this run and in total, saved with the world: `/lcdebug stats` (operators).
- Two chat modes, switched with **H** or with the *Players | Colony* switch above the chat input. In *Colony* mode, while you are inside the colony's borders, your ordinary chat goes to the whole colony: a colonist you name answers, a profession you name ("builders, when will you finish?") gets answers from those colonists, and otherwise two or three random colonists answer. The model works out who is addressed, in any language. Players inside the colony see the conversation.
- Private talks. **Y** ("Talk to colonist") picks the colonist you look at and opens the chat; your messages then go to that colonist only, like a direct message, from anywhere in the colony. The colonist keeps working. Press **Y** while looking at nobody, click the ✕ above the chat input, or leave the colony to end it. Clicking a colonist's name in chat starts a private talk too.
- Colonists answer even when they are in unloaded chunks of the colony.
- Colonists take a moment before answering, as if typing, and several answers in a colony come a couple of seconds apart.
- `apiKey` in the config, for players who don't want to deal with environment variables.
- `/lc lock` and `/lc mode [players|colony]` as fallbacks for clients without the mod.
- English and Russian translations.
- `/lc talk <message>`: talk to the colonist you look at, or the nearest one within 8 blocks. The reply comes from the language model and appears in chat like a player message; hovering the name shows the profession and colony.
- Project skeleton from the NeoForge 1.21.1 ModDevGradle MDK: mod id `livingcolonists`, `runClient` and `runServer` with MineColonies 1.1.1405 and its dependencies.
- Exact version pins for Minecraft 1.21.1, NeoForge 21.1.264 and MineColonies 1.1.1405.
- Mod logo in the mod list.
- Common config `livingcolonists-common.toml` for the OpenAI-compatible API: base URL, model, API key or its environment variable, timeout, max tokens, temperature and extra request parameters. Defaults point to DeepSeek (`deepseek-flash`).

### Fixed

- "Kept your promise" and "waited in vain" notices show above the hotbar, like "will remember your promise", instead of in chat.
- A reply prompt carries at most twenty of a colonist's facts, the most important ones, instead of all of them.
- Colony conversations no longer circle one joke for the whole day: a new conversation sees only a couple of lines from before it, and after a few lines colonists change the subject more often.
- Colony conversations leave fewer, more useful facts in memory: news, plans, decisions and promises, not banter.
- A reply cut off by the token limit no longer ends mid-word in chat: only its finished sentences go out, and replies get more room for the model's reasoning.
- A newcomer who got the id of a colonist who died or left no longer inherits their character, memories, promises and relations (MineColonies reuses ids); a deleted colony's data is dropped too.
- An archetype file with a value of the wrong type is skipped with a warning instead of failing the server start.
- Colonists no longer make up colony events, noises or visitors, which then spread as gossip.
- A colony conversation that ended while a reply was still on its way no longer comes back to life.
- Old conversations that are fully written down no longer pile up in the world's data.

[Unreleased]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.7.1...HEAD
[0.7.1]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.7.0...v0.7.1
[0.7.0]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.6.0...v0.7.0
[0.6.0]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.5.0...v0.6.0
[0.5.0]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.4.0...v0.5.0
[0.4.0]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.3.5...v0.4.0
[0.3.5]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.3.4...v0.3.5
[0.3.4]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.3.3...v0.3.4
[0.3.3]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.3.2...v0.3.3
[0.3.2]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.3.1...v0.3.2
[0.3.1]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.3.0...v0.3.1
[0.3.0]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.2.3...v0.3.0
[0.2.3]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.2.2...v0.2.3
[0.2.2]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.2.1...v0.2.2
[0.2.1]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.2.0...v0.2.1
[0.2.0]: https://github.com/JerTheFox/minecolonies-living-colonists/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/JerTheFox/minecolonies-living-colonists/releases/tag/v0.1.0
