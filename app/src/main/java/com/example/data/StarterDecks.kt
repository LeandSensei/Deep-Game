package com.example.data

import java.util.UUID

data class SeedBundle(
    val groups: List<PlayerGroupEntity>,
    val players: List<PlayerEntity>,
    val decks: List<DeckEntity>,
    val categories: List<CategoryEntity>,
    val cards: List<CardEntity>,
    val spectrumPairs: List<SpectrumPairEntity>,
    val justOneDecks: List<JustOneDeckEntity> = emptyList(),
    val justOneCards: List<JustOneCardEntity> = emptyList(),
    val monikersDecks: List<MonikersDeckEntity> = emptyList(),
    val monikersCategories: List<MonikersCategoryEntity> = emptyList(),
    val monikersCards: List<MonikersCardEntity> = emptyList(),
    val partyPackDecks: List<PartyPackDeckEntity> = emptyList(),
    val partyPackCategories: List<PartyPackCategoryEntity> = emptyList(),
    val partyPackItems: List<PartyPackItemEntity> = emptyList()
)

object StarterDecks {

    fun createSeedBundle(): SeedBundle {
        val now = System.currentTimeMillis()

        // 1. Starter Player Group ("Barkada")
        val barkadaGroupId = "starter_group_barkada"
        val groups = listOf(
            PlayerGroupEntity(id = barkadaGroupId, name = "Barkada", createdAt = now)
        )
        val players = listOf("Alex", "Bea", "Carlo", "Dana").mapIndexed { idx, name ->
            PlayerEntity(
                id = UUID.randomUUID().toString(),
                groupId = barkadaGroupId,
                name = name,
                photoDataUrl = "",
                createdAt = now + idx
            )
        }

        // 2. Starter Truth or Dare Decks with Sub-Categories ("Funny", "Kilig", "Love", etc.)
        val deckBarkadaId = "starter_deck_barkada"
        val deckFamilyId = "starter_deck_family"

        val catFunnyId = "cat_barkada_funny"
        val catKiligId = "cat_barkada_kilig"
        val catLoveId = "cat_barkada_love"
        val catSillyId = "cat_family_silly"
        val catStoryId = "cat_family_story"

        val decks = listOf(
            DeckEntity(id = deckBarkadaId, name = "Barkada Party", emoji = "🎉", createdAt = now),
            DeckEntity(id = deckFamilyId, name = "Family & Kids", emoji = "🏠", createdAt = now + 100)
        )

        val categories = listOf(
            CategoryEntity(id = catFunnyId, deckId = deckBarkadaId, name = "Funny", createdAt = now + 1),
            CategoryEntity(id = catKiligId, deckId = deckBarkadaId, name = "Kilig", createdAt = now + 2),
            CategoryEntity(id = catLoveId, deckId = deckBarkadaId, name = "Love", createdAt = now + 3),
            CategoryEntity(id = catSillyId, deckId = deckFamilyId, name = "Silly", createdAt = now + 4),
            CategoryEntity(id = catStoryId, deckId = deckFamilyId, name = "Storytime", createdAt = now + 5)
        )

        var ts = now + 10
        fun t(deckId: String, catId: String, text: String, followUp: String = "") =
            CardEntity(UUID.randomUUID().toString(), deckId, catId, CardType.TRUTH, text, followUp, false, ts++)

        fun d(deckId: String, catId: String, text: String, followUp: String = "") =
            CardEntity(UUID.randomUUID().toString(), deckId, catId, CardType.DARE, text, followUp, false, ts++)

        val cards = listOf(
            // Funny
            t(deckBarkadaId, catFunnyId, "Sino sa table na 'to ang pinaka-laging late?", "Anong pinaka-funny niyang excuse?"),
            t(deckBarkadaId, catFunnyId, "Ano ang pinaka-weird food combo na gusto mo talaga?", "Kainin mo ba 'yun right now?"),
            t(deckBarkadaId, catFunnyId, "Anong pinaka-nakakahiyang autocorrect fail mo?", "Kanino mo nasend?"),
            t(deckBarkadaId, catFunnyId, "Sino dito ang unang tatawagan mo pag na-lockout ka sa bahay?", "Bakit siya at hindi ang katabi mo?"),
            t(deckBarkadaId, catFunnyId, "Anong last na binili mo online—worth it ba or budol?", "Magkano yun?"),
            d(deckBarkadaId, catFunnyId, "Mag-pose like a supermodel for 5 seconds while everyone claps!", "Gawin ulit in slow-motion!"),
            d(deckBarkadaId, catFunnyId, "Magsalita gamit ang conyo Taglish accent hanggang next turn mo.", "Sabihin: 'OMG literally shookt!'"),
            d(deckBarkadaId, catFunnyId, "Mag-acceptance speech na parang Best Actor—thank everyone here!", "Mag-fake cry for 3 seconds!"),
            d(deckBarkadaId, catFunnyId, "Gumawa ng 10-second TV commercial para sa random object sa table.", "Lagyan ng catchy jingle!"),
            d(deckBarkadaId, catFunnyId, "Basahin ang huling non-private message mo na parang news anchor.", "Start with 'Breaking News!'"),

            // Kilig
            t(deckBarkadaId, catKiligId, "Sino sa room ang pinaka-mabilis kiligin?", "Drop one clue kung bakit!"),
            t(deckBarkadaId, catKiligId, "Ano ang pinaka-mababaw na dahilan kung bakit ka kinilig?", "Naka-move on ka na ba?"),
            t(deckBarkadaId, catKiligId, "Anong song ang instant crush playlist mo?", "Kumanta ng 1 line right now!"),
            t(deckBarkadaId, catKiligId, "First impression mo sa crush mo dati vs. reality?", "Nagbago ba or lumala?"),
            d(deckBarkadaId, catKiligId, "I-hype ang katabi mo na parang romantic movie trailer voice.", "Bigyan siya ng dramatic title!"),
            d(deckBarkadaId, catKiligId, "Mag-finger heart at wink sa taong nasa tapat mo.", "Hold the smile for 5 seconds!"),
            d(deckBarkadaId, catKiligId, "Sabihin ang isang cheesy pick-up line with 100% serious face.", "No laughing!"),
            d(deckBarkadaId, catKiligId, "I-describe ang dream date mo in 3 dramatic words.", "Sino sa barkada magaling mag-set up?"),

            // Love
            t(deckBarkadaId, catLoveId, "Ano ang pinaka-non-negotiable green flag mo sa isang tao?", "Bakit importante yun sayo?"),
            t(deckBarkadaId, catLoveId, "Ano ang top love language mo—words, time, or acts of service?", "Paano mo pinapakita yun?"),
            t(deckBarkadaId, catLoveId, "Texting all day or quality hangout once a week?", "Sino dito yung dry texter?"),
            t(deckBarkadaId, catLoveId, "Pinaka-memorable compliment na natanggap mo ever?", "Sinong nagbigay?"),
            d(deckBarkadaId, catLoveId, "Bigyan ang katabi mo ng 3 genuine compliments right now.", "High-five after!"),
            d(deckBarkadaId, catLoveId, "Gumawa ng 2-line rhyme poem about someone at this table.", "Read it with hand gestures!"),
            d(deckBarkadaId, catLoveId, "I-rate ang sarili mong cooking skills 1–10 at ipagtanggol bakit!", "What is your signature dish?"),

            // Family & Kids - Silly
            t(deckFamilyId, catSillyId, "If you could turn into any animal for one day, which one?", "What's the first thing you'd do?"),
            t(deckFamilyId, catSillyId, "What superpower would make school or work way easier?", "What would your hero name be?"),
            t(deckFamilyId, catSillyId, "What food could you eat every single day for a week?", "Sweet or savory?"),
            d(deckFamilyId, catSillyId, "Act out your favorite animal without making a single sound!", "10 seconds—let everyone guess!"),
            d(deckFamilyId, catSillyId, "Do your best robot voice until your next turn!", "Add robot arm moves!"),
            d(deckFamilyId, catSillyId, "Balance on one foot while singing Happy Birthday fast!", "No wobbling!"),

            // Family & Kids - Storytime
            t(deckFamilyId, catStoryId, "What is the funniest thing that happened to you this month?", "Who else was there?"),
            t(deckFamilyId, catStoryId, "If our family won a free vacation tomorrow, where should we go?", "Who packs the most bags?"),
            d(deckFamilyId, catStoryId, "Do a superhero landing pose and hold it for 5 seconds!", "Add dramatic sound effects!"),
            d(deckFamilyId, catStoryId, "Give everyone at the table a cheerful high-five in 5 seconds!", "Go go go!")
        )

        // 3. Wavelength Starter Spectrum Pairs (28 pairs)
        val spectrumPairs = listOf(
            "Red Flag" to "Green Flag",
            "Kuripot" to "Galante",
            "Cold" to "Hot",
            "Overrated" to "Underrated",
            "Pang-morning" to "Pang-madaling araw",
            "Corny" to "Nakakakilig",
            "Pang-petsa de peligro" to "Pang-sweldo day",
            "Lowkey" to "Extra",
            "Tahimik" to "Maingay",
            "Easy" to "Impossible",
            "Seryoso" to "Kalog",
            "Pang-tita" to "Pang-Gen Z",
            "Dry texter" to "Essay texter",
            "Introvert energy" to "Bida-bida energy",
            "Healthy" to "Guilty pleasure",
            "Boring" to "Chaotic",
            "Old school" to "Futuristic",
            "Safe" to "Delikado",
            "Sweet" to "Maalat",
            "Tipid" to "Pang-mayaman",
            "Fake" to "100% Totoo",
            "Nakakaantok" to "Nakakagising",
            "Pang-bahay" to "Pang-OOTD",
            "Slow" to "Lightning fast",
            "Cute" to "Nakakatakot",
            "Hot take" to "Everyone agrees",
            "Pang-solo" to "Pang-barkada",
            "Softie" to "Matapang"
        ).mapIndexed { index, (left, right) ->
            SpectrumPairEntity(
                id = UUID.randomUUID().toString(),
                leftExtreme = left,
                rightExtreme = right,
                isFavorite = index < 4,
                isSelected = true,
                createdAt = now + index
            )
        }

        // 4. Just One Starter 5-Word Decks
        val joClassicId = "starter_jo_classic"
        val joBarkadaId = "starter_jo_barkada"
        val justOneDecks = listOf(
            JustOneDeckEntity(id = joClassicId, name = "Classic Mix", emoji = "💡", createdAt = now),
            JustOneDeckEntity(id = joBarkadaId, name = "Barkada Picks", emoji = "✨", createdAt = now + 100)
        )

        var joTs = now + 500
        fun jo(deckId: String, w1: String, w2: String, w3: String, w4: String, w5: String) =
            JustOneCardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                word1 = w1,
                word2 = w2,
                word3 = w3,
                word4 = w4,
                word5 = w5,
                isFavorite = false,
                createdAt = joTs++
            )

        val justOneCards = listOf(
            // Classic Mix (14 5-word cards)
            jo(joClassicId, "Pizza", "Lighthouse", "Penguin", "Rainbow", "Guitar"),
            jo(joClassicId, "Volcano", "Passport", "Sushi", "Detective", "Trampoline"),
            jo(joClassicId, "Astronaut", "Cactus", "Popcorn", "Compass", "Dolphin"),
            jo(joClassicId, "Telescope", "Pancake", "Vampire", "Submarine", "Hammock"),
            jo(joClassicId, "Safari", "Balloon", "Keyboard", "Glacier", "Trophy"),
            jo(joClassicId, "Pyramid", "Donut", "Wizard", "Bicycle", "Thunder"),
            jo(joClassicId, "Fireworks", "Avocado", "Castle", "Robot", "Backpack"),
            jo(joClassicId, "Mermaid", "Camera", "Igloo", "Lemonade", "Dragon"),
            jo(joClassicId, "Carnival", "Tornado", "Espresso", "Umbrella", "Treasure"),
            jo(joClassicId, "Flamingo", "Diamond", "Microphone", "Canoe", "Meteor"),
            jo(joClassicId, "Pineapple", "Ninja", "Clockwork", "Jellyfish", "Campfire"),
            jo(joClassicId, "Sunflower", "Helicopter", "Puzzle", "Snowman", "Violin"),
            jo(joClassicId, "Kangaroo", "Espresso", "Spaceship", "Bonsai", "Rollercoaster"),
            jo(joClassicId, "Parachute", "Waffle", "Skeleton", "Waterfall", "Origami"),

            // Barkada Picks (12 5-word cards)
            jo(joBarkadaId, "Jeepney", "Halo-Halo", "Karaoke", "Boracay", "Kwek-Kwek"),
            jo(joBarkadaId, "Lumpia", "Mayon", "Taho", "Adobo", "Palawan"),
            jo(joBarkadaId, "Sari-Sari", "Tricycle", "Mangga", "Sinigang", "Siargao"),
            jo(joBarkadaId, "Balikbayan", "Sisig", "Vigan", "Bibingka", "Baguio"),
            jo(joBarkadaId, "Ube", "Tsinelas", "Lechon", "Chocolate Hills", "Buko"),
            jo(joBarkadaId, "Puto", "Kalesa", "Milk Tea", "Samgyup", "Tagaytay"),
            jo(joBarkadaId, "Sweldo", "Traffic", "Coffee", "Ghosting", "Weekend"),
            jo(joBarkadaId, "Selfie", "Concert", "Staycation", "Midnight Snack", "Roadtrip"),
            jo(joBarkadaId, "Karaoke", "Group Chat", "Binge Watch", "Check-Out", "Budol"),
            jo(joBarkadaId, "Sunset", "Boardgame", "Roofdeck", "Arcade", "Playlist"),
            jo(joBarkadaId, "Ice Cream", "Noodles", "Cinema", "Photo Booth", "Sleepover"),
            jo(joBarkadaId, "Festival", "Breeze", "Bonfire", "Sparkler", "Souvenir")
        )

        // 5. Monikers Starter Decks, Categories & Cards (34 cards for 20–30 card curation)
        val monPartyDeckId = "starter_monikers_party"
        val monFoodDeckId = "starter_monikers_food"

        val monCatPopId = "mon_cat_pop"
        val monCatBarkadaId = "mon_cat_barkada"
        val monCatChaosId = "mon_cat_chaos"
        val monCatFoodId = "mon_cat_food"
        val monCatVibesId = "mon_cat_vibes"

        val monikersDecks = listOf(
            MonikersDeckEntity(id = monPartyDeckId, name = "Party Legends", emoji = "🎭", createdAt = now),
            MonikersDeckEntity(id = monFoodDeckId, name = "Food & Chaos", emoji = "🍕", createdAt = now + 100)
        )

        val monikersCategories = listOf(
            MonikersCategoryEntity(id = monCatPopId, deckId = monPartyDeckId, name = "Pop Culture", createdAt = now + 1),
            MonikersCategoryEntity(id = monCatBarkadaId, deckId = monPartyDeckId, name = "Barkada IRL", createdAt = now + 2),
            MonikersCategoryEntity(id = monCatChaosId, deckId = monPartyDeckId, name = "Wild Icons", createdAt = now + 3),
            MonikersCategoryEntity(id = monCatFoodId, deckId = monFoodDeckId, name = "Cravings", createdAt = now + 4),
            MonikersCategoryEntity(id = monCatVibesId, deckId = monFoodDeckId, name = "Everyday Vibes", createdAt = now + 5)
        )

        var monTs = now + 900
        fun mon(deckId: String, catId: String, name: String, hint: String) =
            MonikersCardEntity(UUID.randomUUID().toString(), deckId, catId, name, hint, false, monTs++)

        val monikersCards = listOf(
            // Party Legends - Pop Culture
            mon(monPartyDeckId, monCatPopId, "Taylor Swift", "Pop icon & Eras Tour"),
            mon(monPartyDeckId, monCatPopId, "Spider-Man", "Web-slinging neighborhood hero"),
            mon(monPartyDeckId, monCatPopId, "Barbie", "Pink dreamhouse superstar"),
            mon(monPartyDeckId, monCatPopId, "Darth Vader", "Heavy-breathing sci-fi villain"),
            mon(monPartyDeckId, monCatPopId, "Pikachu", "Yellow electric pocket mascot"),
            mon(monPartyDeckId, monCatPopId, "Beyonce", "Queen B mic drop"),
            mon(monPartyDeckId, monCatPopId, "Harry Potter", "Boy wizard with lightning scar"),
            mon(monPartyDeckId, monCatPopId, "Shrek", "Green swamp ogre"),

            // Party Legends - Barkada IRL
            mon(monPartyDeckId, monCatBarkadaId, "Tita at a Reunion", "Asks why you're still single"),
            mon(monPartyDeckId, monCatBarkadaId, "Jeepney Driver", "Pull the string to stop"),
            mon(monPartyDeckId, monCatBarkadaId, "Videoke Champion", "Hogging the mic at 98 score"),
            mon(monPartyDeckId, monCatBarkadaId, "Ghoster", "Replies after three months"),
            mon(monPartyDeckId, monCatBarkadaId, "Gym Bro", "Never skips arm day selfie"),
            mon(monPartyDeckId, monCatBarkadaId, "Taho Vendor", "Morning shout down the street"),
            mon(monPartyDeckId, monCatBarkadaId, "Online Shopper", "Add to cart at midnight"),

            // Party Legends - Wild Icons
            mon(monPartyDeckId, monCatChaosId, "T-Rex", "Giant dino with tiny arms"),
            mon(monPartyDeckId, monCatChaosId, "Moonwalk", "Gliding backwards dance step"),
            mon(monPartyDeckId, monCatChaosId, "Mona Lisa", "Mysterious museum smile"),
            mon(monPartyDeckId, monCatChaosId, "Sleepwalking", "Eyes closed wandering the house"),
            mon(monPartyDeckId, monCatChaosId, "Paparazzi", "Flashing cameras everywhere"),
            mon(monPartyDeckId, monCatChaosId, "Astronaut", "Floating in zero gravity"),

            // Food & Chaos - Cravings
            mon(monFoodDeckId, monCatFoodId, "Halo-Halo", "Shaved ice & ube mix"),
            mon(monFoodDeckId, monCatFoodId, "Samgyupsal", "All-you-can-eat tabletop grill"),
            mon(monFoodDeckId, monCatFoodId, "Bubble Tea", "Chewy tapioca pearls & straw"),
            mon(monFoodDeckId, monCatFoodId, "Pineapple Pizza", "Sweet vs savory debate"),
            mon(monFoodDeckId, monCatFoodId, "Balut", "Street snack you crack open"),
            mon(monFoodDeckId, monCatFoodId, "Lumpia", "Crispy party roll disappearing fast"),
            mon(monFoodDeckId, monCatFoodId, "Ice Cream Brain Freeze", "Too fast on a cold bite"),

            // Food & Chaos - Everyday Vibes
            mon(monFoodDeckId, monCatVibesId, "Low Battery 1%", "Sprinting for a charger"),
            mon(monFoodDeckId, monCatVibesId, "Traffic Jam", "Honking horns not moving"),
            mon(monFoodDeckId, monCatVibesId, "Alarm Snoozer", "Five more minutes ten times"),
            mon(monFoodDeckId, monCatVibesId, "Group Photo", "Everyone shouting one more"),
            mon(monFoodDeckId, monCatVibesId, "Wi-Fi Down", "Staring at the spinning wheel"),
            mon(monFoodDeckId, monCatVibesId, "Stubbing Your Toe", "Silent scream on the couch")
        )

        val extendedPacks = StarterDecksExtended.createExtendedPacks(now)

        return SeedBundle(
            groups = groups,
            players = players,
            decks = decks,
            categories = categories,
            cards = cards,
            spectrumPairs = spectrumPairs,
            justOneDecks = justOneDecks,
            justOneCards = justOneCards,
            monikersDecks = monikersDecks,
            monikersCategories = monikersCategories,
            monikersCards = monikersCards,
            partyPackDecks = extendedPacks.decks,
            partyPackCategories = extendedPacks.categories,
            partyPackItems = extendedPacks.items
        )
    }
}
