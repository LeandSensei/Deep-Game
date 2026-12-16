package com.example.data

import java.util.UUID

data class ExtendedSeedPart(
    val decks: List<PartyPackDeckEntity>,
    val categories: List<PartyPackCategoryEntity>,
    val items: List<PartyPackItemEntity>
)

object StarterDecksExtended {
    fun createExtendedPacks(now: Long): ExtendedSeedPart {
        val decks = mutableListOf<PartyPackDeckEntity>()
        val categories = mutableListOf<PartyPackCategoryEntity>()
        val items = mutableListOf<PartyPackItemEntity>()

        fun addDeck(id: String, mode: PartyPackMode, name: String, emoji: String, offset: Long) {
            decks.add(PartyPackDeckEntity(id, mode, name, emoji, now + offset))
        }

        fun addCategory(id: String, deckId: String, name: String, offset: Long) {
            categories.add(PartyPackCategoryEntity(id, deckId, name, now + offset))
        }

        fun addItem(
            deckId: String,
            catId: String,
            primary: String,
            secondary: String = "",
            kind: String = "DEFAULT"
        ) {
            items.add(
                PartyPackItemEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    categoryId = catId,
                    itemKind = kind,
                    primaryText = primary,
                    secondaryText = secondary,
                    createdAt = now + items.size
                )
            )
        }

        // ---- MODE 5: TELESTRATIONS ----
        val telDeckId = "starter_pack_telestrations_1"
        val telCatDaily = "cat_tel_daily"
        val telCatWild = "cat_tel_wild"
        addDeck(telDeckId, PartyPackMode.TELESTRATIONS, "Doodle Chaos", "🎨", 10)
        addCategory(telCatDaily, telDeckId, "Everyday Moments", 11)
        addCategory(telCatWild, telDeckId, "Food & Animals", 12)

        listOf(
            "Catching a falling ice cream cone" to "",
            "Dancing in the rain with an umbrella" to "",
            "Forgetting your house keys outside" to "",
            "Sneezing while carrying groceries" to "",
            "Trying to fold a fitted bedsheet" to "",
            "Singing loudly in the shower" to "",
            "Chasing the bus in slippers" to "",
            "Taking a messy group selfie" to "",
            "Making pancakes that stick to the ceiling" to "",
            "Falling asleep on a train" to "",
            "Unwrapping a giant birthday present" to "",
            "Walking two dogs tangled in leashes" to ""
        ).forEach { (p, h) -> addItem(telDeckId, telCatDaily, p, h) }

        listOf(
            "A cat riding a skateboard" to "",
            "Penguin slipping on a banana peel" to "",
            "Octopus juggling pineapples" to "",
            "Giraffe wearing a tiny scarf" to "",
            "Astronaut eating floating spaghetti" to "",
            "Llama wearing sunglasses" to "",
            "Pizza slice surfing on a wave" to "",
            "Squirrel hoarding giant acorns" to "",
            "Koala hugging a giant coffee mug" to "",
            "Frog playing a tiny banjo" to "",
            "Hedgehog blowing up a balloon" to "",
            "Flamingo balancing on a unicycle" to ""
        ).forEach { (p, h) -> addItem(telDeckId, telCatWild, p, h) }

        // ---- MODE 6: DECRYPTO ----
        val decDeckId = "starter_pack_decrypto_1"
        val decCatObj = "cat_dec_objects"
        val decCatWorld = "cat_dec_world"
        addDeck(decDeckId, PartyPackMode.DECRYPTO, "Codebreakers", "🔐", 20)
        addCategory(decCatObj, decDeckId, "Objects", 21)
        addCategory(decCatWorld, decDeckId, "Places & Nature", 22)

        listOf(
            "Compass", "Backpack", "Telescope", "Keyboard", "Umbrella", "Lantern",
            "Espresso", "Passport", "Headphones", "Hourglass", "Magnet", "Guitar",
            "Envelope", "Calendar", "Suitcase", "Camera"
        ).forEach { addItem(decDeckId, decCatObj, it) }

        listOf(
            "Lighthouse", "Volcano", "Glacier", "Island", "Waterfall", "Canyon",
            "Harbor", "Meadow", "Subway", "Observatory", "Bridge", "Bakery",
            "Orchard", "Desert", "Horizon", "Library"
        ).forEach { addItem(decDeckId, decCatWorld, it) }

        // ---- MODE 7: SECRET COUNCIL (100% Clean Non-Violent Packs) ----
        val scDeck1Id = "starter_pack_council_1"
        val scCat1Roles = "cat_sc1_roles"
        val scCat1Pol = "cat_sc1_policies"
        addDeck(scDeck1Id, PartyPackMode.SECRET_COUNCIL, "Civic Council", "🏛️", 30)
        addCategory(scCat1Roles, scDeck1Id, "Role Labels", 31)
        addCategory(scCat1Pol, scDeck1Id, "Council Policies", 32)

        addItem(scDeck1Id, scCat1Roles, "Builders", kind = "BUILDER_LABEL")
        addItem(scDeck1Id, scCat1Roles, "Saboteurs", kind = "SABOTEUR_LABEL")
        addItem(scDeck1Id, scCat1Roles, "Mastermind", kind = "MASTERMIND_LABEL")
        addItem(scDeck1Id, scCat1Roles, "Chair", kind = "CHAIR_LABEL")
        addItem(scDeck1Id, scCat1Roles, "Co-Chair", kind = "CO_CHAIR_LABEL")

        listOf(
            "Free City Transit", "Solar Grid Grant", "Public Library Wing",
            "Clean Harbor Park", "Community Bakery", "Evening Streetlights"
        ).forEach { addItem(scDeck1Id, scCat1Pol, it, kind = "BUILDER_POLICY") }

        listOf(
            "Secret Toll Hike", "Hidden Fee Bylaw", "Closed-Door Vote",
            "Quiet Budget Cut", "Private Tower Deal", "Delayed Repair Order"
        ).forEach { addItem(scDeck1Id, scCat1Pol, it, kind = "SABOTEUR_POLICY") }

        val scDeck2Id = "starter_pack_council_2"
        val scCat2Roles = "cat_sc2_roles"
        val scCat2Pol = "cat_sc2_policies"
        addDeck(scDeck2Id, PartyPackMode.SECRET_COUNCIL, "Studio Board", "🎬", 35)
        addCategory(scCat2Roles, scDeck2Id, "Role Labels", 36)
        addCategory(scCat2Pol, scDeck2Id, "Studio Decisions", 37)

        addItem(scDeck2Id, scCat2Roles, "Creators", kind = "BUILDER_LABEL")
        addItem(scDeck2Id, scCat2Roles, "Critics", kind = "SABOTEUR_LABEL")
        addItem(scDeck2Id, scCat2Roles, "Executive", kind = "MASTERMIND_LABEL")
        addItem(scDeck2Id, scCat2Roles, "Director", kind = "CHAIR_LABEL")
        addItem(scDeck2Id, scCat2Roles, "Producer", kind = "CO_CHAIR_LABEL")

        listOf(
            "Original Script", "Live Orchestra", "Hand-Painted Sets",
            "Festival Premiere", "Open Auditions", "Fan Q&A Tour"
        ).forEach { addItem(scDeck2Id, scCat2Pol, it, kind = "BUILDER_POLICY") }

        listOf(
            "Rush Release", "Cut Final Scene", "Skip Rehearsal",
            "Hide Bloopers", "Budget Freeze", "Mystery Rewrite"
        ).forEach { addItem(scDeck2Id, scCat2Pol, it, kind = "SABOTEUR_POLICY") }

        // ---- MODE 8: MYSTERY HEIST (100% Clean Detective Heist Mystery) ----
        val mhDeckId = "starter_pack_heist_1"
        val mhCatClues = "cat_mh_clues"
        val mhCatMethods = "cat_mh_methods"
        val mhCatTiles = "cat_mh_tiles"
        addDeck(mhDeckId, PartyPackMode.MYSTERY_HEIST, "Museum Vault", "🔍", 40)
        addCategory(mhCatClues, mhDeckId, "Clue Cards", 41)
        addCategory(mhCatMethods, mhDeckId, "Method / Tool Cards", 42)
        addCategory(mhCatTiles, mhDeckId, "Condition Tiles", 43)

        listOf(
            "Velvet Glove", "Golden Keycard", "Espresso Cup", "Blue Scarf",
            "Museum Map", "Pocket Watch", "Paint Brush", "Yellow Umbrella",
            "Library Stamp", "Silver Coin", "Red Ticket", "Headphones",
            "Sketchbook", "Green Apple", "Compass", "Wool Hat",
            "Postcard", "Brass Whistle", "Chess Pawn", "Keychain"
        ).forEach { addItem(mhDeckId, mhCatClues, it, kind = "CLUE") }

        listOf(
            "Grappling Rope", "Suction Cup", "Master Key", "Smoke Capsule",
            "Vent Crawl", "Decoy Alarm", "Disguise Kit", "Magnet Trick",
            "Secret Passage", "Ladder Swap", "Camera Loop", "Laser Mirror",
            "Night Vision", "Lockpick Set", "Laundry Cart", "Rooftop Zip"
        ).forEach { addItem(mhDeckId, mhCatMethods, it, kind = "METHOD") }

        listOf(
            "Location" to "Main Gallery|Roof Skylight|Basement Vault|Gift Shop|Sculpture Hall|Ticket Booth",
            "Motive" to "Fame|Collectible|Curiosity|Challenge|Rivalry|Cover-Up",
            "Time of Heist" to "Dawn|Morning Tour|Noon Rush|Afternoon|Closing Hour|Midnight",
            "Evidence Material" to "Paper|Fabric|Metal|Ceramic|Wood|Glass",
            "Escape Route" to "Elevator|Stairwell|Delivery Dock|Skylight|Service Vent|Garden Gate",
            "Color Noticed" to "Red|Blue|Gold|Green|Black|White",
            "Sound Heard" to "Footsteps|Click|Hum|Rustle|Silence|Beep",
            "Weather Outside" to "Clear Sky|Light Rain|Foggy|Windy|Storm|Humid",
            "Trace Left" to "Dusty Print|Smudge|Thread|Scratch|Wrapper|Drip",
            "Security State" to "Unplugged|Looped Feed|Dim Lights|Propped Door|Switched Tag|Unlocked"
        ).forEach { (title, opts) ->
            addItem(mhDeckId, mhCatTiles, title, opts, kind = "TILE")
        }

        // ---- MODE 9: SO CLOVER! ----
        val scvDeckId = "starter_pack_clover_1"
        val scvCatCore = "cat_clover_core"
        val scvCatPop = "cat_clover_pop"
        addDeck(scvDeckId, PartyPackMode.SO_CLOVER, "Clover Fields", "🍀", 50)
        addCategory(scvCatCore, scvDeckId, "Classic Words", 51)
        addCategory(scvCatPop, scvDeckId, "Everyday Vibes", 52)

        listOf(
            "Ocean", "Crown", "Spark", "Apple", "Shadow", "Bridge", "Rocket", "Honey",
            "Clock", "Tiger", "Snow", "Mirror", "Island", "Music", "Silver", "Forest",
            "Camera", "Flame", "Paper", "Anchor", "Cloud", "Diamond", "Garden", "Storm"
        ).forEach { addItem(scvDeckId, scvCatCore, it) }

        listOf(
            "Coffee", "Midnight", "Party", "Beach", "Sunset", "Comedy", "Guitar", "Velvet",
            "Ticket", "Dragon", "Butter", "Festival", "Breeze", "Neon", "Puzzle", "Treasure",
            "Balloon", "Bicycle", "Candle", "Rainbow", "Summer", "Compass", "Starlight", "Carousel"
        ).forEach { addItem(scvDeckId, scvCatPop, it) }

        // ---- MODE 10: DEEP TALKS (Wholesome Conversation, Comfort & Connection) ----
        val dtDeck1Id = "starter_pack_deep_talks_1"
        val dt1CatL1 = "cat_dt1_warmup"
        val dt1CatL2 = "cat_dt1_realtalk"
        val dt1CatL3 = "cat_dt1_comfort"
        val dt1CatWild = "cat_dt1_wildcards"
        addDeck(dtDeck1Id, PartyPackMode.DEEP_TALKS, "Heart & Hearth", "🏮", 60)
        addCategory(dt1CatL1, dtDeck1Id, "Warm Up", 61)
        addCategory(dt1CatL2, dtDeck1Id, "Real Talk", 62)
        addCategory(dt1CatL3, dtDeck1Id, "Comfort & Gratitude", 63)
        addCategory(dt1CatWild, dtDeck1Id, "Wildcards", 64)

        listOf(
            "What small everyday detail instantly puts you in a better mood?" to "Follow-up: When did you last notice it?",
            "If you could share a cozy meal with anyone here tomorrow, what would you cook?" to "Bonus: Who gets dessert duty?",
            "What hobby or skill did you enjoy as a kid that you still smile about?" to "",
            "What song or melody always makes a road trip feel unforgettable?" to "",
            "What was your first impression of the person sitting to your left?" to "Keep it kind and funny!",
            "Which season of the year feels most like your personality, and why?" to "",
            "What simple kindness from a stranger has stuck in your memory?" to "",
            "If our group had a weekend cabin with no Wi-Fi, what would we do first?" to "",
            "What comfort food feels like a warm hug after a long week?" to "",
            "What is one tiny habit that quietly makes your mornings smoother?" to ""
        ).forEach { (p, s) -> addItem(dtDeck1Id, dt1CatL1, p, s, kind = "LEVEL_1") }

        listOf(
            "What season of life taught you the most about patience?" to "Share only as much as feels comfortable.",
            "Who in your life models genuine kindness without even realizing it?" to "What specific thing do they do?",
            "What goal are you quietly working toward right now that excites you?" to "",
            "When you feel overwhelmed, what grounded reminder brings you back to peace?" to "",
            "What is a lesson you used to resist that you are now grateful you learned?" to "",
            "What makes a friendship feel safe, honest, and effortless to you?" to "",
            "Which quality do you admire most in the people you choose to stay close to?" to "",
            "What memory from the past year still makes you feel proud of how you handled it?" to "",
            "If you could encourage your younger self from five years ago, what would you say?" to "",
            "What kind of home atmosphere do you hope to build wherever you live?" to ""
        ).forEach { (p, s) -> addItem(dtDeck1Id, dt1CatL2, p, s, kind = "LEVEL_2") }

        listOf(
            "Tell the person to your right one specific quality you deeply appreciate about them." to "Look them in the eye and mean it!",
            "What is something someone did for you during a hard week that you will never forget?" to "",
            "When have you felt truly understood and comforted by a friend?" to "",
            "What is one blessing in your life today that you once hoped and waited for?" to "",
            "How can the people at this table best support and encourage you this month?" to "",
            "Share a moment when someone's gentle words lifted a heavy weight off your shoulders." to "",
            "What gives you steady hope even when plans change unexpectedly?" to "",
            "Who is someone you want to thank more often, and what would you tell them?" to "",
            "What quiet strength do you see in our group right now?" to "",
            "What makes you feel most refreshed after a draining day?" to ""
        ).forEach { (p, s) -> addItem(dtDeck1Id, dt1CatL3, p, s, kind = "LEVEL_3") }

        listOf(
            "APPRECIATION CIRCLE: Everyone points at the same time on 3 to the best listener at the table — then share why!" to "Wildcard • Group Round",
            "TWO-WORD CHECK-IN: Everyone shares just two words describing how their heart feels tonight." to "Wildcard • Everyone Answers",
            "GRATITUDE SNAPSHOT: Everyone names one good thing from this week in 10 seconds or less." to "Wildcard • Quick Round",
            "ENCOURAGEMENT BOOST: Pick one person in the room and give them a genuine compliment they didn't expect." to "Wildcard • Uplift",
            "MEMORY SWAP: Ask the person across from you about their favorite family or friend tradition." to "Wildcard • Partner Prompt",
            "QUIET HERO: Name someone who works hard behind the scenes and deserves extra appreciation." to "Wildcard • Group Round",
            "HOPE FOR TOMORROW: Everyone finishes the sentence: 'Next month, I'm looking forward to...'" to "Wildcard • Everyone Answers",
            "WARM TOAST: Raise your cup or hand and share one hope you wish for everyone here." to "Wildcard • Group Moment"
        ).forEach { (p, s) -> addItem(dtDeck1Id, dt1CatWild, p, s, kind = "WILDCARD") }

        val dtDeck2Id = "starter_pack_deep_talks_2"
        val dt2CatL1 = "cat_dt2_warmup"
        val dt2CatL2 = "cat_dt2_realtalk"
        val dt2CatL3 = "cat_dt2_comfort"
        val dt2CatWild = "cat_dt2_wildcards"
        addDeck(dtDeck2Id, PartyPackMode.DEEP_TALKS, "Evening Porch", "☕", 65)
        addCategory(dt2CatL1, dtDeck2Id, "Warm Up", 66)
        addCategory(dt2CatL2, dtDeck2Id, "Real Talk", 67)
        addCategory(dt2CatL3, dtDeck2Id, "Comfort & Gratitude", 68)
        addCategory(dt2CatWild, dtDeck2Id, "Wildcards", 69)

        listOf(
            "What outdoor place always makes you breathe easier the moment you arrive?" to "",
            "Which homemade snack or drink brings back your favorite childhood memories?" to "",
            "What funny misunderstanding turned into a story your friends still quote?" to "",
            "If you could learn any instrument or craft in one afternoon, what would you pick?" to "",
            "What small act of hospitality always makes you feel right at home?" to ""
        ).forEach { (p, s) -> addItem(dtDeck2Id, dt2CatL1, p, s, kind = "LEVEL_1") }

        listOf(
            "What keeps you grounded when life gets noisy and busy?" to "",
            "What value or principle do you refuse to compromise on, even when it is inconvenient?" to "",
            "Tell us about a time stepping outside your comfort zone led to a real friendship." to "",
            "What does a truly peaceful weekend look like from morning to night?" to "",
            "What kind of legacy of kindness do you want to leave in your community?" to ""
        ).forEach { (p, s) -> addItem(dtDeck2Id, dt2CatL2, p, s, kind = "LEVEL_2") }

        listOf(
            "What honest encouragement would help someone going through a quiet struggle right now?" to "",
            "Share a moment you felt genuinely cared for without having to ask." to "",
            "What are three simple gifts in your daily routine that you never want to take for granted?" to "",
            "Who has been a steady anchor for you during seasons of change?" to "",
            "Tell the person to your left one reason they make any gathering brighter." to ""
        ).forEach { (p, s) -> addItem(dtDeck2Id, dt2CatL3, p, s, kind = "LEVEL_3") }

        listOf(
            "SILVER LINING: Everyone shares one unexpected blessing that came out of a tough change." to "Wildcard • Group Round",
            "LISTEN FIRST: Let the quietest person at the table pick who answers the next question!" to "Wildcard • Table Choice",
            "SHARED SMILE: Everyone shares the funniest wholesome thing they saw this week." to "Wildcard • Everyone Answers"
        ).forEach { (p, s) -> addItem(dtDeck2Id, dt2CatWild, p, s, kind = "WILDCARD") }

        val dtDeck3Id = "starter_pack_deep_talks_3"
        val dt3CatL1 = "cat_dt3_warmup"
        val dt3CatL2 = "cat_dt3_realtalk"
        val dt3CatL3 = "cat_dt3_comfort"
        val dt3CatWild = "cat_dt3_wildcards"
        addDeck(dtDeck3Id, PartyPackMode.DEEP_TALKS, "Usapang Puso", "☕", 67)
        addCategory(dt3CatL1, dtDeck3Id, "Kape Warm Up", 68)
        addCategory(dt3CatL2, dtDeck3Id, "Taglish Real Talk", 69)
        addCategory(dt3CatL3, dtDeck3Id, "Salamat & Lambing", 70)
        addCategory(dt3CatWild, dtDeck3Id, "Barkada Wildcards", 71)

        listOf(
            "Anong maliit na bagay ang instant good mood booster mo kahit pagod ka na?" to "Follow-up: Kelan mo huling na-experience 'to?",
            "Kung magluluto ka ng comfort food para sa buong barkada bukas, ano ihahain mo?" to "",
            "Anong paborito mong childhood laro o merienda na hanggang ngayon hinahanap-hanap mo?" to "",
            "Sino sa circle na 'to ang unang akala mo tahimik lang pero sobrang kalog pala?" to "",
            "Anong OPM song ang automatic road trip anthem ng buhay mo?" to ""
        ).forEach { (p, s) -> addItem(dtDeck3Id, dt3CatL1, p, s, kind = "LEVEL_1") }

        listOf(
            "Anong lesson sa buhay ang pinakamahirap tanggapin noon pero ipinagpapasalamat mo ngayon?" to "",
            "Paano mo masasabi na safe space at totoo ang isang pagkakaibigan?" to "",
            "Kapag sobrang ingay at gulo ng paligid, saan o kanino ka kumukuha ng payapa?" to "",
            "Anong quiet dream ang pinagtatrabahuhan mo ngayon na gusto mong i-celebrate namin?" to "",
            "Kung may isang honest advice ka para sa sarili mo five years ago, ano sasabihin mo?" to ""
        ).forEach { (p, s) -> addItem(dtDeck3Id, dt3CatL2, p, s, kind = "LEVEL_2") }

        listOf(
            "Sabihan ang katabi mo sa kanan ng isang specific na bagay na sobrang na-aappreciate mo sa kanya." to "",
            "Kailan mo huling naramdaman na may totoong nakikinig at umiintindi sa'yo?" to "",
            "Anong sakripisyo o tulong ng kaibigan o pamilya ang hindi mo makakalimutan?" to "",
            "Paano ka namin masusuportahan o mapapagaan ang loob ngayong buwan?" to "",
            "Ano ang tatlong simpleng biyaya ngayong linggo na ayaw mong palampasin pasalamatan?" to ""
        ).forEach { (p, s) -> addItem(dtDeck3Id, dt3CatL3, p, s, kind = "LEVEL_3") }

        listOf(
            "GROUP HUG CHECK-IN: Lahat magbigay ng dalawang salita kung kamusta ang puso niyo ngayon." to "Wildcard • Everyone Answers",
            "SANA ALL BLESSING: Mag-share ng isang magandang nangyari sa ibang tao na sobrang ikinatuwa mo." to "Wildcard • Uplift",
            "BARKADA TOAST: Itaas ang baso o kamay at magbigay ng isang hiling para sa lahat sa lamesa." to "Wildcard • Group Moment"
        ).forEach { (p, s) -> addItem(dtDeck3Id, dt3CatWild, p, s, kind = "WILDCARD") }

        // ---- MODE 11: HUGOT (Taglish + English, Wholesome Everyday Comedy) ----
        val hgDeck1Id = "starter_pack_hugot_1"
        val hg1CatPrompts = "cat_hg1_prompts"
        val hg1CatWords = "cat_hg1_words"
        addDeck(hgDeck1Id, PartyPackMode.HUGOT, "Kape & Hugot", "☕", 70)
        addCategory(hg1CatPrompts, hgDeck1Id, "Prompts", 71)
        addCategory(hg1CatWords, hgDeck1Id, "Word Cards", 72)

        listOf(
            "Kapag Monday morning traffic sa EDSA at na-miss mo yung jeep...",
            "Pagkatapos ng mahabang meeting na pwedeng i-chat na lang...",
            "Habang naghihintay ng delivery na 'malapit na po'..." ,
            "Tuwing payday pero pagtingin mo sa wallet, bills agad...",
            "Kapag nakita mong ubos na ang last slice ng cake sa ref...",
            "Pag nag-plan kayo ng lakad tapos biglang umulan...",
            "Habang pinipilit mong ngumiti kahit antok na antok ka na...",
            "Kapag binuksan mo yung lata ng cookies pero sinulid ang laman...",
            "Tuwing may nagtatanong ng 'Kamusta?' at di mo alam saan magsisimula...",
            "Pag nag-order ka ng iced coffee para lang magising sa katotohanan..."
        ).forEach { addItem(hgDeck1Id, hg1CatPrompts, it, kind = "PROMPT") }

        listOf(
            "Kape", "Traffic", "Wi-Fi", "Payong", "Resibo", "Alon", "Bituin", "Jeepney",
            "Pandesal", "Alarm", "Pila", "Sapatos", "Selpon", "Tsinelas", "Unan",
            "Sabaw", "Barya", "Salamin", "Merienda", "Susi", "Kanta", "Litrato",
            "Payday", "Electric Fan", "Lumpia"
        ).forEach { addItem(hgDeck1Id, hg1CatWords, it, kind = "WORD") }

        val hgDeck2Id = "starter_pack_hugot_2"
        val hg2CatPrompts = "cat_hg2_prompts"
        val hg2CatWords = "cat_hg2_words"
        addDeck(hgDeck2Id, PartyPackMode.HUGOT, "Everyday Feels", "🎤", 75)
        addCategory(hg2CatPrompts, hgDeck2Id, "Prompts", 76)
        addCategory(hg2CatWords, hgDeck2Id, "Word Cards", 77)

        listOf(
            "When you rehearse a joke in your head and nobody hears it...",
            "Staring at the fridge at midnight hoping new snacks appeared...",
            "Trying to look super calm while carrying six grocery bags...",
            "When someone replies 'K' after you typed a whole paragraph...",
            "Checking the weather app only after getting soaked...",
            "Folding laundry that has been sitting on the chair all week...",
            "Pretending you totally remember someone's name at a gathering...",
            "Watching everyone laugh at a group photo where you blinked..."
        ).forEach { addItem(hgDeck2Id, hg2CatPrompts, it, kind = "PROMPT") }

        listOf(
            "Receipt", "Umbrella", "Battery", "Backpack", "Spoiler", "Pancake",
            "Calendar", "Headphones", "Traffic", "Bookmark", "Espresso", "Compass",
            "Suitcase", "Popcorn", "Sticker", "Pillow", "Shortcut", "Sunrise",
            "Keychain", "Echo"
        ).forEach { addItem(hgDeck2Id, hg2CatWords, it, kind = "WORD") }

        // ---- MODE 12: PARANOIA (Clean Wholesome Whisper Circle) ----
        val paDeck1Id = "starter_pack_paranoia_1"
        val pa1Cat = "cat_pa1_circle"
        addDeck(paDeck1Id, PartyPackMode.PARANOIA, "Circle Secrets", "🪙", 80)
        addCategory(pa1Cat, paDeck1Id, "Circle Questions", 81)

        listOf(
            "Who in this circle would survive longest on a desert island with only a spoon?",
            "Who here secretly practices their acceptance speech in the bathroom mirror?",
            "Who in this room is most likely to wave back at someone waving behind them?",
            "Who here would accidentally adopt three stray puppies on a quick errand?",
            "Who in this circle makes the best comfort food when friends visit?",
            "Who here is most likely to forget why they walked into a room?",
            "Who in this room would be the calmest tour guide if the group got lost?",
            "Who here spends twenty minutes picking one movie and falls asleep in ten?",
            "Who in this circle gives the most thoughtful birthday gifts?",
            "Who here would win a baking competition using only pantry leftovers?",
            "Who in this room keeps the funniest camera roll screenshots?",
            "Who here would cheerfully volunteer to organize everyone else's closet?"
        ).forEach { addItem(paDeck1Id, pa1Cat, it) }

        val paDeck2Id = "starter_pack_paranoia_2"
        val pa2Cat = "cat_pa2_taglish"
        addDeck(paDeck2Id, PartyPackMode.PARANOIA, "Barkada Bulong", "🤫", 85)
        addCategory(pa2Cat, paDeck2Id, "Taglish Circle", 86)

        listOf(
            "Sino dito ang laging nagsasabi ng 'On the way na!' kahit naliligo pa lang?",
            "Sino sa circle na 'to ang unang mauubusan ng boses sa karaoke night?",
            "Sino dito ang pinakamabilis ma-budol ng free shipping at flash sale?",
            "Sino sa grupo ang pinaka-reliable pag kailangan ng sound advice?",
            "Sino dito ang laging taga-kuha ng candid photos ng lahat?",
            "Sino sa circle ang kayang ubusin ang isang bilao ng lumpia mag-isa?",
            "Sino dito ang pinakamadaling patawanin kahit corny yung joke?",
            "Sino sa grupo ang laging may dalang emergency snacks at wet wipes?",
            "Sino dito ang pinaka-competitive kahit sa simpleng board game?",
            "Sino sa circle ang laging unang nakakatulog pag road trip?"
        ).forEach { addItem(paDeck2Id, pa2Cat, it) }

        // ---- MODE 13: CHARADES (5 Requested Categories) ----
        val chDeckId = "starter_pack_charades_1"
        val chCatAnimals = "cat_ch_animals"
        val chCatMovies = "cat_ch_movies"
        val chCatActions = "cat_ch_actions"
        val chCatPinoy = "cat_ch_pinoy"
        val chCatTrivia = "cat_ch_trivia"
        addDeck(chDeckId, PartyPackMode.CHARADES, "Charades All-Stars", "🎬", 90)
        addCategory(chCatAnimals, chDeckId, "Animals", 91)
        addCategory(chCatMovies, chDeckId, "Movies & Shows", 92)
        addCategory(chCatActions, chDeckId, "Everyday Actions", 93)
        addCategory(chCatPinoy, chDeckId, "Pinoy Classics", 94)
        addCategory(chCatTrivia, chDeckId, "Wholesome Trivia", 95)

        listOf(
            "Penguin", "Kangaroo", "Flamingo", "Octopus", "Chameleon",
            "Elephant", "Peacock", "Sloth", "Hedgehog", "Frog"
        ).forEach { addItem(chDeckId, chCatAnimals, it) }

        listOf(
            "Finding Nemo", "Toy Story", "The Lion King", "Frozen", "Ratatouille",
            "Spider-Man", "Jurassic Park", "Paddington", "Encanto", "Up"
        ).forEach { addItem(chDeckId, chCatMovies, it) }

        listOf(
            "Brushing your teeth", "Folding a bedsheet", "Thread a needle", "Juggling oranges",
            "Opening a tight jar", "Walking a playful puppy", "Frying an egg",
            "Parallel parking", "Blowing up a balloon", "Catching a butterfly"
        ).forEach { addItem(chDeckId, chCatActions, it) }

        listOf(
            "Patintero", "Luksong Tinik", "Taho Vendor", "Jeepney Conductor",
            "Sipa", "Halo-Halo Mixing", "Mano Po", "Sungka",
            "Tumbang Preso", "Bayanihan House Move"
        ).forEach { addItem(chDeckId, chCatPinoy, it) }

        listOf(
            "Eiffel Tower", "Solar Eclipse", "Great Wall", "Compass",
            "Lighthouse", "Mount Everest", "Submarine", "Hot Air Balloon",
            "Printing Press", "Honeycomb"
        ).forEach { addItem(chDeckId, chCatTrivia, it) }

        // ---- MODE 14: COMEDY GOD (Starter Inspire-Me Prompts) ----
        val cgDeckId = "starter_pack_comedy_god_1"
        val cgCatEn = "cat_cg_en"
        val cgCatTag = "cat_cg_taglish"
        addDeck(cgDeckId, PartyPackMode.COMEDY_GOD, "Comedy Gold Prompts", "👑", 100)
        addCategory(cgCatEn, cgDeckId, "English Prompts", 101)
        addCategory(cgCatTag, cgDeckId, "Taglish Kalokohan", 102)

        listOf(
            "The worst thing to hear right after stepping into an elevator is...",
            "What your fridge whispers to you at 2:00 AM:",
            "A terrible slogan for a brand-new neighborhood bakery:",
            "The real reason our group always shows up 30 minutes late:",
            "If pets could leave honest 1-star reviews about their owners:",
            "What you accidentally say out loud when your mic isn't muted:",
            "An overly dramatic title for an autobiography about doing laundry:",
            "The weirdest rule inside an HOA neighborhood handbook:"
        ).forEach { addItem(cgDeckId, cgCatEn, it) }

        listOf(
            "Pinaka-malupit na palusot kapag late ka na naman sa meetup:",
            "Unang sinasabi ng electric fan tuwing summer heatwave:",
            "Bagong flavor ng milk tea na walang bibili:",
            "Real talk ng Tita mo pagkatapos mong mag-mano:",
            "Best caption sa group pic na lahat kayo nakapikit:",
            "Plot twist ng group outing na puro 'drawing' lang dati:"
        ).forEach { addItem(cgDeckId, cgCatTag, it) }

        // ---- MODE 15: MOST LIKELY TO (Clean Prompts + Clean Consequence Mini-Dares) ----
        val mlDeck1Id = "starter_pack_most_likely_1"
        val ml1CatQ = "cat_ml1_q"
        val ml1CatC = "cat_ml1_c"
        addDeck(mlDeck1Id, PartyPackMode.MOST_LIKELY_TO, "Spotlight Picks", "🌟", 110)
        addCategory(ml1CatQ, mlDeck1Id, "Questions", 111)
        addCategory(ml1CatC, mlDeck1Id, "Mini-Dares", 112)

        listOf(
            "Most likely to pack three extra outfits for a two-day trip",
            "Most likely to cry happy tears at a puppy video",
            "Most likely to make friends with everyone in line at a coffee shop",
            "Most likely to accidentally reply 'You too!' when a waiter says enjoy your meal",
            "Most likely to start singing loudly the moment a road trip begins",
            "Most likely to build an entire spreadsheet before a casual picnic",
            "Most likely to leave 47 browser tabs open for three months",
            "Most likely to become a local food-blog celebrity",
            "Most likely to remember every lyric from a 2008 cartoon theme",
            "Most likely to bake cookies just because it rained outside"
        ).forEach { addItem(mlDeck1Id, ml1CatQ, it, kind = "QUESTION") }

        listOf(
            "Do a joyful 5-second weather-anchor forecast for tomorrow!",
            "Give the table an enthusiastic 1-sentence movie trailer voiceover.",
            "Share your proudest tiny win from this week with dramatic applause.",
            "Hum a mystery tune for 5 seconds — first friend to name it gets a high-five!",
            "Strike a cheerful game-show host pose while announcing the next round."
        ).forEach { addItem(mlDeck1Id, ml1CatC, it, kind = "CONSEQUENCE") }

        val mlDeck2Id = "starter_pack_most_likely_2"
        val ml2CatQ = "cat_ml2_q"
        val ml2CatC = "cat_ml2_c"
        addDeck(mlDeck2Id, PartyPackMode.MOST_LIKELY_TO, "Barkada Spotlight", "🔦", 115)
        addCategory(ml2CatQ, mlDeck2Id, "Taglish Questions", 116)
        addCategory(ml2CatC, mlDeck2Id, "Mini-Dares", 117)

        listOf(
            "Most likely to order 'kahit ano' pero may secret top 3 choices pala",
            "Most likely to save a plastic labo or ice cream tub for Tupperware reuse",
            "Most likely to finish a 200-episode series in one rainy weekend",
            "Most likely to greet every cat and dog on the sidewalk",
            "Most likely to arrive super early at the airport just in case",
            "Most likely to carry extra ballpen, tissue, and candies sa bag",
            "Most likely to take 40 photos just to pick the very first shot",
            "Most likely to say 'diet starts Monday' every single week"
        ).forEach { addItem(mlDeck2Id, ml2CatQ, it, kind = "QUESTION") }

        listOf(
            "Deliver a 5-second dramatic teleserye thank-you speech to the group!",
            "Give a snappy radio DJ shoutout to the person on your left."
        ).forEach { addItem(mlDeck2Id, ml2CatC, it, kind = "CONSEQUENCE") }

        // ---- MODE 16: CODENAMES (30+ Wholesome Single Words per Pack) ----
        val cnDeck1Id = "starter_pack_codenames_1"
        val cn1Cat = "cat_cn1_words"
        addDeck(cnDeck1Id, PartyPackMode.CODENAMES, "Classic Agents", "🕶️", 120)
        addCategory(cn1Cat, cnDeck1Id, "Standard Grid Words", 121)

        listOf(
            "Anchor", "Apple", "Astronaut", "Bakery", "Balloon", "Bridge", "Button",
            "Camera", "Canyon", "Castle", "Cedar", "Clock", "Cloud", "Compass",
            "Coral", "Crown", "Diamond", "Dolphin", "Dragon", "Echo", "Engine",
            "Feather", "Festival", "Forest", "Garden", "Glacier", "Guitar", "Harbor",
            "Honey", "Island", "Jacket", "Key", "Kite", "Lantern", "Lemon",
            "Library", "Lighthouse", "Magnet", "Meadow", "Mirror", "Mountain", "Orbit",
            "Paddle", "Paper", "Penguin", "Piano", "Pocket", "Puzzle", "Rainbow",
            "River", "Rocket", "Saddle", "Silver", "Snowman", "Spark", "Subway",
            "Suitcase", "Sunrise", "Telescope", "Ticket", "Tiger", "Treasure", "Umbrella",
            "Volcano", "Whistle"
        ).forEach { addItem(cnDeck1Id, cn1Cat, it) }

        val cnDeck2Id = "starter_pack_codenames_2"
        val cn2Cat = "cat_cn2_pinoy"
        addDeck(cnDeck2Id, PartyPackMode.CODENAMES, "Pinoy Spy Pack", "🌴", 125)
        addCategory(cn2Cat, cnDeck2Id, "Pinoy & Travel Words", 126)

        listOf(
            "Adobo", "Alon", "Bahaghari", "Balikbayan", "Banana", "Bangka", "Barong",
            "Bayan", "Bayani", "Buko", "Bus", "Calamansi", "Jeepney", "Kalesa",
            "Kamote", "Kape", "Lumpia", "Mango", "Mayon", "Merienda", "Nipa",
            "Palengke", "Pandesal", "Parol", "Patintero", "Payong", "Puto", "Saging",
            "Sampaguita", "Sandok", "Sari-Sari", "Sinigang", "Sipa", "Sorbetes", "Sundalo",
            "Taho", "Tambay", "Tsinelas", "Ube", "Vinta", "Harana", "Tarsier",
            "Banaue", "Palawan", "Boracay"
        ).forEach { addItem(cnDeck2Id, cn2Cat, it) }

        // ---- MODE 17: INSIDER (Classic + Insider Black + Off-Limits Rule Bans) ----
        val inDeck1Id = "starter_pack_insider_1"
        val in1CatClassic = "cat_in1_classic"
        val in1CatBlack = "cat_in1_black"
        val in1CatRules = "cat_in1_rules"
        addDeck(inDeck1Id, PartyPackMode.INSIDER, "Mystery Circle", "🎭", 130)
        addCategory(in1CatClassic, inDeck1Id, "Classic Words", 131)
        addCategory(in1CatBlack, inDeck1Id, "Insider Black Themes", 132)
        addCategory(in1CatRules, inDeck1Id, "Off-Limits Question Rules", 133)

        listOf(
            "Bicycle", "Strawberry", "Backpack", "Microwave", "Toothbrush",
            "Umbrella", "Pillow", "Guitar", "Sunglasses", "Pancake",
            "Telescope", "Keyboard", "Basketball", "Ice Cream", "Suitcase",
            "Flashlight", "Refrigerator", "Postcard", "Compass", "Watermelon",
            "Headphones", "Alarm Clock"
        ).forEach { addItem(inDeck1Id, in1CatClassic, it, kind = "WORD") }

        listOf(
            "Deja Vu", "Traffic Jam", "Nostalgia", "Wi-Fi Signal", "Gravity",
            "Midnight Snack", "Aurora Borealis", "Brainstorm", "First Impression", "Echo",
            "Time Zone", "Parallel Parking", "Daydream", "Comfort Zone", "Teamwork",
            "Golden Hour"
        ).forEach { addItem(inDeck1Id, in1CatBlack, it, kind = "BLACK_WORD") }

        listOf(
            "No asking about colors!",
            "No asking about size, weight, or dimensions!",
            "No asking 'Is it alive?' or 'Is it an animal/plant?'",
            "No asking what room or place it belongs in!",
            "No asking 'Can you eat it?' or 'Can you hold it?'",
            "No asking what material it is made of!"
        ).forEach { addItem(inDeck1Id, in1CatRules, it, kind = "OFF_LIMITS") }

        val inDeck2Id = "starter_pack_insider_2"
        val in2CatClassic = "cat_in2_classic"
        val in2CatBlack = "cat_in2_black"
        val in2CatRules = "cat_in2_rules"
        addDeck(inDeck2Id, PartyPackMode.INSIDER, "Taglish Misteryo", "🕵️", 135)
        addCategory(in2CatClassic, inDeck2Id, "Taglish Everyday", 136)
        addCategory(in2CatBlack, inDeck2Id, "Black Themes", 137)
        addCategory(in2CatRules, inDeck2Id, "Off-Limits Rules", 138)

        listOf(
            "Electric Fan", "Tsinelas", "Pandesal", "Balikbayan Box", "Tabo",
            "Tricycle", "Halo-Halo", "Mosquito Net", "Kalan", "Rice Cooker",
            "Jeepney", "Payong", "Karaoke Mic", "Sari-Sari Store"
        ).forEach { addItem(inDeck2Id, in2CatClassic, it, kind = "WORD") }

        listOf(
            "Petsa de Peligro", "Brownout", "LSS (Last Song Syndrome)", "Simoy ng Pasko",
            "Sunday Nap", "Bayanihan", "Window Seat", "Videoke Night"
        ).forEach { addItem(inDeck2Id, in2CatBlack, it, kind = "BLACK_WORD") }

        listOf(
            "Bawal magtanong kung nakakain ito!",
            "Bawal magtanong kung saan ito nabibili!",
            "Bawal magtanong kung gumagamit ito ng kuryente!"
        ).forEach { addItem(inDeck2Id, in2CatRules, it, kind = "OFF_LIMITS") }

        return ExtendedSeedPart(decks, categories, items)
    }
}
