package com.example.data

import com.example.model.IndianLanguage
import com.example.model.LessonUnit
import com.example.model.QuestionType
import com.example.model.QuizQuestion
import com.example.model.RegionalDialect
import com.example.model.WritingCharacter

object CurriculumCatalog {

    val languages: List<IndianLanguage> = listOf(
        IndianLanguage(
            id = "hindi",
            name = "Hindi",
            nativeName = "हिन्दी",
            scriptName = "Devanagari",
            localeTag = "hi-IN",
            accentColorHex = 0xFFE86A17,
            sampleAkshara = "अ",
            speakersInfo = "600M+ speakers across North & Central India",
            dialects = listOf(
                RegionalDialect(
                    id = "hindi_standard",
                    name = "Khadi Boli (Standard)",
                    region = "Delhi, NCR & Western UP",
                    signatureGreeting = "नमस्ते, आप कैसे हैं?",
                    greetingMeaning = "Hello, how are you?",
                    dialectNote = "Standard register used across media, schools, and formal conversations."
                ),
                RegionalDialect(
                    id = "hindi_bhojpuri",
                    name = "Bhojpuri",
                    region = "Eastern UP & Bihar",
                    signatureGreeting = "प्रणाम, का हाल बा?",
                    greetingMeaning = "Respectful hello, how are things?",
                    dialectNote = "Uses 'बा' (baa) for 'is/are' and warm community phrasing like 'रउआ' (rauaa)."
                ),
                RegionalDialect(
                    id = "hindi_awadhi",
                    name = "Awadhi",
                    region = "Lucknow & Central UP",
                    signatureGreeting = "का हाल हौ भइया?",
                    greetingMeaning = "How are you doing, brother?",
                    dialectNote = "Melodic literary dialect known for 'हौ' (hau) and gentle 'हम' (hum) self-reference."
                ),
                RegionalDialect(
                    id = "hindi_rajasthani",
                    name = "Marwari / Rajasthani",
                    region = "Jaipur, Jodhpur & Mewar",
                    signatureGreeting = "खम्मा घणी सा!",
                    greetingMeaning = "Many respectful greetings!",
                    dialectNote = "Respectful suffix 'सा' (sa) adds gracious hospitality to everyday speech."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "hi_unit_1",
                    unitNumber = 1,
                    title = "Warm Greetings & Respect",
                    subtitle = "Namaste, Khamma Ghani & Bhojpuri warmth",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "hi_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does this Khadi Boli greeting mean?",
                            targetPhrase = "नमस्ते, आप कैसे हैं?",
                            transliteration = "Namaste, aap kaise hain?",
                            dialectTag = "Khadi Boli",
                            options = listOf("Hello, how are you?", "Where is the train station?", "Thank you very much", "See you tomorrow"),
                            correctAnswer = "Hello, how are you?",
                            explanation = "'आप' (aap) is the polite, respectful form of 'you'."
                        ),
                        QuizQuestion(
                            id = "hi_q2",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "In Bhojpuri, how do locals warmly ask 'How are things?'",
                            targetPhrase = "का हाल बा?",
                            transliteration = "Kaa haal baa?",
                            dialectTag = "Bhojpuri",
                            options = listOf("का हाल बा?", "चलो चलते हैं", "मेरा नाम क्या है", "पानी दीजिए"),
                            correctAnswer = "का हाल बा?",
                            explanation = "'बा' (baa) replaces 'है' (hai) in everyday Bhojpuri speech."
                        ),
                        QuizQuestion(
                            id = "hi_q3",
                            type = QuestionType.SENTENCE_BUILDER,
                            prompt = "Build: 'Thank you very much' in Hindi",
                            targetPhrase = "बहुत धन्यवाद",
                            transliteration = "Bahut dhanyavaad",
                            dialectTag = "Khadi Boli",
                            options = emptyList(),
                            correctAnswer = "बहुत धन्यवाद",
                            wordBank = listOf("बहुत", "धन्यवाद", "पानी", "नमस्ते", "अच्छा"),
                            explanation = "'बहुत' means 'very/many' and 'धन्यवाद' means 'thank you'."
                        ),
                        QuizQuestion(
                            id = "hi_q4",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "Which Rajasthani greeting expresses deep respect?",
                            targetPhrase = "खम्मा घणी सा",
                            transliteration = "Khamma ghani sa",
                            dialectTag = "Marwari",
                            options = listOf("Respectful hello", "Good night", "How much does it cost?", "I am hungry"),
                            correctAnswer = "Respectful hello",
                            explanation = "Used across Rajasthan to welcome guests with grace."
                        )
                    )
                ),
                LessonUnit(
                    id = "hi_unit_2",
                    unitNumber = 2,
                    title = "Bazaar & Everyday Chai",
                    subtitle = "Ordering snacks, numbers & bargaining",
                    xpReward = 40,
                    questions = listOf(
                        QuizQuestion(
                            id = "hi_u2_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "Translate this bazaar question:",
                            targetPhrase = "यह कितने का है?",
                            transliteration = "Yah kitne ka hai?",
                            dialectTag = "Standard",
                            options = listOf("How much is this?", "Where is the market?", "Is this spicy?", "Please give me water"),
                            correctAnswer = "How much is this?",
                            explanation = "'कितने का' (kitne ka) asks the price of an item."
                        ),
                        QuizQuestion(
                            id = "hi_u2_q2",
                            type = QuestionType.SENTENCE_BUILDER,
                            prompt = "Build: 'One cup of tea, please'",
                            targetPhrase = "एक कप चाय दीजिए",
                            transliteration = "Ek kap chai dijiye",
                            dialectTag = "Standard",
                            options = emptyList(),
                            correctAnswer = "एक कप चाय दीजिए",
                            wordBank = listOf("एक", "कप", "चाय", "दीजिए", "दो", "पानी"),
                            explanation = "Adding 'दीजिए' (dijiye) makes any request polite."
                        ),
                        QuizQuestion(
                            id = "hi_u2_q3",
                            type = QuestionType.SCRIPT_RECOGNITION,
                            prompt = "Which Devanagari syllable represents 'Cha' as in Chai?",
                            targetPhrase = "च",
                            transliteration = "cha",
                            dialectTag = "Devanagari",
                            options = listOf("च", "क", "म", "प"),
                            correctAnswer = "च",
                            explanation = "च (cha) starts words like चाय (chai) and चलो (chalo)."
                        )
                    )
                ),
                LessonUnit(
                    id = "hi_unit_3",
                    unitNumber = 3,
                    title = "Travel & Directions",
                    subtitle = "Navigating cities & stations fluently",
                    xpReward = 45,
                    questions = listOf(
                        QuizQuestion(
                            id = "hi_u3_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "How do you ask 'Where is the station?'",
                            targetPhrase = "स्टेशन कहाँ है?",
                            transliteration = "Station kahaan hai?",
                            dialectTag = "Standard",
                            options = listOf("स्टेशन कहाँ है?", "मैं ठीक हूँ", "यह बहुत अच्छा है", "कल मिलेंगे"),
                            correctAnswer = "स्टेशन कहाँ है?",
                            explanation = "'कहाँ' (kahaan) means 'where'."
                        ),
                        QuizQuestion(
                            id = "hi_u3_q2",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "In Awadhi, 'हम जात हन' means:",
                            targetPhrase = "हम जात हन",
                            transliteration = "Ham jaat han",
                            dialectTag = "Awadhi",
                            options = listOf("I am going / We are going", "Please sit down", "What is your name?", "The food is delicious"),
                            correctAnswer = "I am going / We are going",
                            explanation = "Awadhi speakers traditionally use 'हम' (ham) affectionately even for singular 'I'."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("hi_w1", "अ", "a", "Like 'u' in 'cup'", "Start with '3' shape, middle bridge, vertical line, top bar", "अनार (Anaar)", "Pomegranate", "Vowel"),
                WritingCharacter("hi_w2", "आ", "aa", "Like 'a' in 'father'", "Draw अ then add a second vertical stem on the right", "आम (Aam)", "Mango", "Vowel"),
                WritingCharacter("hi_w3", "क", "ka", "Crisp 'k' sound", "Vertical stem first, loop on left, curve to right, top bar", "कमल (Kamal)", "Lotus", "Consonant"),
                WritingCharacter("hi_w4", "म", "ma", "Like 'm' in 'mother'", "Down-loop-across into vertical stem, finish with top bar", "मित्र (Mitra)", "Friend", "Consonant"),
                WritingCharacter("hi_w5", "न", "na", "Soft 'n' sound", "Small loop with horizontal stem meeting vertical bar", "नमस्ते (Namaste)", "Hello", "Consonant")
            )
        ),

        IndianLanguage(
            id = "tamil",
            name = "Tamil",
            nativeName = "தமிழ்",
            scriptName = "Tamil",
            localeTag = "ta-IN",
            accentColorHex = 0xFF0E7490,
            sampleAkshara = "அ",
            speakersInfo = "85M+ speakers across Tamil Nadu, Puducherry & diaspora",
            dialects = listOf(
                RegionalDialect(
                    id = "tamil_standard",
                    name = "Centamil (Standard)",
                    region = "Across Tamil Nadu",
                    signatureGreeting = "வணக்கம், எப்படி இருக்கிறீர்கள்?",
                    greetingMeaning = "Greetings, how are you?",
                    dialectNote = "Classical & formal Tamil used in literature, news, and polite introductions."
                ),
                RegionalDialect(
                    id = "tamil_madras",
                    name = "Madras Bashai (Chennai)",
                    region = "Chennai Metropolitan",
                    signatureGreeting = "என்ன மச்சி, சௌக்கியமா?",
                    greetingMeaning = "Hey buddy, all good?",
                    dialectNote = "Vibrant, fast-paced Chennai street slang blending friendly rhythm and wit."
                ),
                RegionalDialect(
                    id = "tamil_kongu",
                    name = "Kongu Tamil",
                    region = "Coimbatore, Erode & Tiruppur",
                    signatureGreeting = "நல்லா இருக்கீங்களா?",
                    greetingMeaning = "Are you doing well? (extra polite)",
                    dialectNote = "Known for ultra-courteous plural endings like '-ங்க' (-nga) even with peers."
                ),
                RegionalDialect(
                    id = "tamil_madurai",
                    name = "Madurai Tamil",
                    region = "Madurai & Southern TN",
                    signatureGreeting = "எப்படி இருக்கீங்க?",
                    greetingMeaning = "How are you doing?",
                    dialectNote = "Warm, expressive Southern intonation rich in traditional proverbs."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "ta_unit_1",
                    unitNumber = 1,
                    title = "Vanakkam & Courtesy",
                    subtitle = "Essential greetings & Kongu politeness",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "ta_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does this universal Tamil greeting mean?",
                            targetPhrase = "வணக்கம்",
                            transliteration = "Vanakkam",
                            dialectTag = "Centamil",
                            options = listOf("Hello / Respectful greeting", "Goodbye forever", "Where is water?", "How much?"),
                            correctAnswer = "Hello / Respectful greeting",
                            explanation = "'வணக்கம்' comes from bowing respectfully and works at any hour."
                        ),
                        QuizQuestion(
                            id = "ta_q2",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "In Kongu Tamil (Coimbatore), how do you politely say 'Thank you'?",
                            targetPhrase = "ரொம்ப நன்றிங்க",
                            transliteration = "Romba nandringa",
                            dialectTag = "Kongu Tamil",
                            options = listOf("ரொம்ப நன்றிங்க", "போயிட்டு வரேன்", "எனக்கு தெரியாது", "சாப்பிட்டாச்சா"),
                            correctAnswer = "ரொம்ப நன்றிங்க",
                            explanation = "Adding '-ங்க' (-nga) is a signature mark of Kongu warmth and respect."
                        ),
                        QuizQuestion(
                            id = "ta_q3",
                            type = QuestionType.SENTENCE_BUILDER,
                            prompt = "Build: 'I am doing well' in Tamil",
                            targetPhrase = "நான் நல்லா இருக்கேன்",
                            transliteration = "Naan nallaa irukken",
                            dialectTag = "Spoken Tamil",
                            options = emptyList(),
                            correctAnswer = "நான் நல்லா இருக்கேன்",
                            wordBank = listOf("நான்", "நல்லா", "இருக்கேன்", "தண்ணீர்", "வணக்கம்"),
                            explanation = "'நான்' (Naan = I), 'நல்லா' (well), 'இருக்கேன்' (am)."
                        )
                    )
                ),
                LessonUnit(
                    id = "ta_unit_2",
                    unitNumber = 2,
                    title = "Filter Coffee & Streets",
                    subtitle = "Madras Bashai & ordering food",
                    xpReward = 40,
                    questions = listOf(
                        QuizQuestion(
                            id = "ta_u2_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What is a friendly Tamil question asked before lunch?",
                            targetPhrase = "சாப்பிட்டீங்களா?",
                            transliteration = "Saappitteengalaa?",
                            dialectTag = "Everyday Tamil",
                            options = listOf("Have you eaten?", "What time is it?", "Where do you live?", "Is it raining?"),
                            correctAnswer = "Have you eaten?",
                            explanation = "Asking 'Have you eaten?' is a beloved way to show care across Tamil Nadu."
                        ),
                        QuizQuestion(
                            id = "ta_u2_q2",
                            type = QuestionType.SCRIPT_RECOGNITION,
                            prompt = "Which Tamil vowel makes the 'A' sound as in Amma (Mother)?",
                            targetPhrase = "அ",
                            transliteration = "a",
                            dialectTag = "Tamil Script",
                            options = listOf("அ", "க", "ம", "த"),
                            correctAnswer = "அ",
                            explanation = "அ (a) is the very first letter of the Tamil alphabet."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("ta_w1", "அ", "a", "Short 'u' in 'cup'", "Draw center spiral first, loop up and sweep down to right", "அம்மா (Amma)", "Mother", "Uyir Vowel"),
                WritingCharacter("ta_w2", "ஆ", "aa", "Long 'a' in 'father'", "Same as அ with a curving lower tail at the bottom right", "ஆலயம் (Aalayam)", "Temple", "Uyir Vowel"),
                WritingCharacter("ta_w3", "க", "ka / ga", "Crisp 'k'", "Vertical bar, horizontal roof, and curved inner hook", "கடல் (Kadal)", "Ocean", "Mei Consonant"),
                WritingCharacter("ta_w4", "த", "tha", "Soft 'th' as in 'think'", "Curved roof with an inner loop descending right", "தமிழ் (Tamil)", "Tamil", "Mei Consonant")
            )
        ),

        IndianLanguage(
            id = "telugu",
            name = "Telugu",
            nativeName = "తెలుగు",
            scriptName = "Telugu",
            localeTag = "te-IN",
            accentColorHex = 0xFF15803D,
            sampleAkshara = "అ",
            speakersInfo = "95M+ speakers across Andhra Pradesh & Telangana",
            dialects = listOf(
                RegionalDialect(
                    id = "telugu_coastal",
                    name = "Coastal Andhra",
                    region = "Vijayawada, Vizag & Guntur",
                    signatureGreeting = "నమస్కారం అండి, బాగున్నారా?",
                    greetingMeaning = "Hello sir/ma'am, are you well?",
                    dialectNote = "Melodic vowel-ending speech often called the 'Italian of the East'."
                ),
                RegionalDialect(
                    id = "telugu_telangana",
                    name = "Telangana",
                    region = "Hyderabad, Warangal & Nizamabad",
                    signatureGreeting = "ఎట్లున్నారు బాగున్నారా?",
                    greetingMeaning = "How are you, doing well?",
                    dialectNote = "Features expressive words like 'ఎట్లుంది' (etlundhi) and Hyderabadi warmth."
                ),
                RegionalDialect(
                    id = "telugu_rayalaseema",
                    name = "Rayalaseema",
                    region = "Tirupati, Kurnool & Kadapa",
                    signatureGreeting = "బాగుండావా?",
                    greetingMeaning = "Are you doing fine?",
                    dialectNote = "Distinctive earthy cadence and traditional verb endings."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "te_unit_1",
                    unitNumber = 1,
                    title = "Namaskaram & Bagunnara",
                    subtitle = "Coastal Andhra & Telangana greetings",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "te_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does 'బాగున్నారా?' mean?",
                            targetPhrase = "బాగున్నారా?",
                            transliteration = "Baagunnaaraa?",
                            dialectTag = "Coastal Andhra",
                            options = listOf("Are you doing well?", "What is your job?", "Where is the bus?", "Please open the door"),
                            correctAnswer = "Are you doing well?",
                            explanation = "'బాగున్నాను' (Baagunnaanu) is the reply meaning 'I am well'."
                        ),
                        QuizQuestion(
                            id = "te_q2",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "In Telangana Telugu, 'ఎట్లుంది?' means:",
                            targetPhrase = "ఎట్లుంది?",
                            transliteration = "Etlundhi?",
                            dialectTag = "Telangana",
                            options = listOf("How is it?", "Come inside", "Give me tea", "Good morning"),
                            correctAnswer = "How is it?",
                            explanation = "Coastal Andhra uses 'ఎలా ఉంది?' (Elaa undhi) while Telangana uses 'ఎట్లుంది?'."
                        ),
                        QuizQuestion(
                            id = "te_q3",
                            type = QuestionType.SENTENCE_BUILDER,
                            prompt = "Build: 'Thank you very much' in Telugu",
                            targetPhrase = "చాలా ధన్యవాదాలు",
                            transliteration = "Chaalaa dhanyavaadaalu",
                            dialectTag = "Standard",
                            options = emptyList(),
                            correctAnswer = "చాలా ధన్యవాదాలు",
                            wordBank = listOf("చాలా", "ధన్యవాదాలు", "నీళ్ళు", "నమస్కారం"),
                            explanation = "'చాలా' means 'very/many' and 'ధన్యవాదాలు' means 'thanks'."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("te_w1", "అ", "a", "Short 'u' in 'but'", "Rounded clockwise loop curving back up with tick", "అమ్మ (Amma)", "Mother", "Vowel"),
                WritingCharacter("te_w2", "ఆ", "aa", "Long 'a'", "Rounded double swirl with top checkmark", "ఆనందం (Aanandam)", "Joy", "Vowel"),
                WritingCharacter("te_w3", "త", "ta", "Soft dental 't'", "Round bowl with top checkmark talakattu", "తెలుగు (Telugu)", "Telugu", "Consonant")
            )
        ),

        IndianLanguage(
            id = "bengali",
            name = "Bengali",
            nativeName = "বাংলা",
            scriptName = "Bengali-Assamese",
            localeTag = "bn-IN",
            accentColorHex = 0xFF9333EA,
            sampleAkshara = "অ",
            speakersInfo = "100M+ speakers in West Bengal, Tripura & Barak Valley",
            dialects = listOf(
                RegionalDialect(
                    id = "bengali_rarhi",
                    name = "Rarhi (Kolkata Standard)",
                    region = "Kolkata, Howrah & Hooghly",
                    signatureGreeting = "নমস্কার, কেমন আছেন?",
                    greetingMeaning = "Hello, how are you?",
                    dialectNote = "Standard literary and spoken Kolkata Bengali with rounded 'o' vowels."
                ),
                RegionalDialect(
                    id = "bengali_bangal",
                    name = "Bangal",
                    region = "Eastern Bengal heritage",
                    signatureGreeting = "কেমন আছেন গো?",
                    greetingMeaning = "How are you doing?",
                    dialectNote = "Warm, expressive dialect fond of 'গো' and lively storytelling."
                ),
                RegionalDialect(
                    id = "bengali_sylheti",
                    name = "Sylheti",
                    region = "Barak Valley & Silchar",
                    signatureGreeting = "কিতা খবর, ভালা আছোইন নি?",
                    greetingMeaning = "What's the news, are you well?",
                    dialectNote = "Distinct northern-eastern tonal rhythm and unique vocabulary."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "bn_unit_1",
                    unitNumber = 1,
                    title = "Nomoshkar & Adda",
                    subtitle = "Kolkata greetings & sweet culture",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "bn_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "How do you reply 'I am fine' in Bengali?",
                            targetPhrase = "আমি ভালো আছি",
                            transliteration = "Aami bhaalo aachi",
                            dialectTag = "Rarhi",
                            options = listOf("I am fine", "I am lost", "Please sit", "What is this?"),
                            correctAnswer = "I am fine",
                            explanation = "'ভালো' (bhaalo) means good/well."
                        ),
                        QuizQuestion(
                            id = "bn_q2",
                            type = QuestionType.SENTENCE_BUILDER,
                            prompt = "Build: 'How are you?' in Bengali",
                            targetPhrase = "আপনি কেমন আছেন",
                            transliteration = "Aapni kemon aachen",
                            dialectTag = "Rarhi",
                            options = emptyList(),
                            correctAnswer = "আপনি কেমন আছেন",
                            wordBank = listOf("আপনি", "কেমন", "আছেন", "ধন্যবাদ", "জল"),
                            explanation = "'কেমন' (kemon) means 'how'."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("bn_w1", "অ", "o", "Rounded 'aw' sound", "Start with upper matra line, spiral circle, sweep down right", "অনেক (Onek)", "Many", "Vowel"),
                WritingCharacter("bn_w2", "আ", "aa", "Long 'a' sound", "Draw অ and add the vertical 'aa-kar' line on right", "আমি (Aami)", "I / Me", "Vowel"),
                WritingCharacter("bn_w3", "ব", "bo", "Soft 'b' sound", "Triangular loop hanging from the top horizontal matra", "বাংলা (Bangla)", "Bengali", "Consonant")
            )
        ),

        IndianLanguage(
            id = "marathi",
            name = "Marathi",
            nativeName = "मराठी",
            scriptName = "Devanagari (Balbodh)",
            localeTag = "mr-IN",
            accentColorHex = 0xFFD97706,
            sampleAkshara = "म",
            speakersInfo = "90M+ speakers across Maharashtra & Goa",
            dialects = listOf(
                RegionalDialect(
                    id = "marathi_puneri",
                    name = "Puneri (Standard)",
                    region = "Pune & Western Maharashtra",
                    signatureGreeting = "नमस्कार, कसे आहात?",
                    greetingMeaning = "Hello, how are you?",
                    dialectNote = "Clear, crisp standard pronunciation with distinctive 'ळ' (la) sound."
                ),
                RegionalDialect(
                    id = "marathi_malvani",
                    name = "Malvani",
                    region = "Konkan Coast (Sindhudurg)",
                    signatureGreeting = "कसा काय, बरा असा ना?",
                    greetingMeaning = "How's it going, all well?",
                    dialectNote = "Coastal Konkan cadence famous for warm hospitality and 'असा' verb forms."
                ),
                RegionalDialect(
                    id = "marathi_varhadi",
                    name = "Varhadi",
                    region = "Vidarbha (Nagpur & Amravati)",
                    signatureGreeting = "काय म्हणता बा?",
                    greetingMeaning = "What do you say, friend?",
                    dialectNote = "Lively Vidarbha intonation with affectionate particle 'बा' or 'जी'."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "mr_unit_1",
                    unitNumber = 1,
                    title = "Namaskar & Puneri Politeness",
                    subtitle = "Greetings, gratitude & Malvani flavor",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "mr_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does 'तुमचं नाव काय?' ask?",
                            targetPhrase = "तुमचं नाव काय?",
                            transliteration = "Tumcha naav kaay?",
                            dialectTag = "Puneri",
                            options = listOf("What is your name?", "Where do you live?", "How old are you?", "What time is it?"),
                            correctAnswer = "What is your name?",
                            explanation = "'नाव' (naav) means name and 'काय' (kaay) means what."
                        ),
                        QuizQuestion(
                            id = "mr_q2",
                            type = QuestionType.SENTENCE_BUILDER,
                            prompt = "Build: 'I am fine' in Marathi",
                            targetPhrase = "मी छान आहे",
                            transliteration = "Mee chhaan aahe",
                            dialectTag = "Standard",
                            options = emptyList(),
                            correctAnswer = "मी छान आहे",
                            wordBank = listOf("मी", "छान", "आहे", "पाणी", "धन्यवाद"),
                            explanation = "'छान' (chhaan) means lovely/fine."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("mr_w1", "म", "ma", "Like 'm' in 'man'", "Vertical drop, small left loop, crossbar to right stem", "मराठी (Marathi)", "Marathi", "Consonant"),
                WritingCharacter("mr_w2", "ळ", "la", "Retroflex 'L' (tongue curled back)", "Double rounded loops under top bar — iconic Marathi letter!", "कमळ (Kamal)", "Lotus", "Special Consonant")
            )
        ),

        IndianLanguage(
            id = "kannada",
            name = "Kannada",
            nativeName = "ಕನ್ನಡ",
            scriptName = "Kannada",
            localeTag = "kn-IN",
            accentColorHex = 0xFFB91C1C,
            sampleAkshara = "ಕ",
            speakersInfo = "55M+ speakers across Karnataka",
            dialects = listOf(
                RegionalDialect(
                    id = "kannada_mysuru",
                    name = "Mysuru-Bengaluru",
                    region = "Old Mysuru & Bengaluru",
                    signatureGreeting = "ನಮಸ್ಕಾರ, ಹೇಗಿದ್ದೀರಾ?",
                    greetingMeaning = "Hello, how are you?",
                    dialectNote = "Polite Southern Karnataka register widely heard in Bengaluru."
                ),
                RegionalDialect(
                    id = "kannada_dharwad",
                    name = "Hubballi-Dharwad",
                    region = "North Karnataka",
                    signatureGreeting = "ಏನ್ರಿ, ಆರಾಮ ಅದೀರಿ?",
                    greetingMeaning = "Hey there, are you comfortable/well?",
                    dialectNote = "Hearty Northern Karnataka expression with 'ಅದೀರಿ' (adeeri)."
                ),
                RegionalDialect(
                    id = "kannada_mangaluru",
                    name = "Mangaluru-Kundapura",
                    region = "Coastal Karnataka",
                    signatureGreeting = "ಎಂತ ಸುದ್ದಿ, ಚೆನ್ನಾಗಿದ್ದೀರಾ?",
                    greetingMeaning = "What's the news, are you well?",
                    dialectNote = "Crisp coastal speech known for 'ಎಂತ' (entha = what)."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "kn_unit_1",
                    unitNumber = 1,
                    title = "Namaskara & Bengaluru Basics",
                    subtitle = "Greetings, coffee & polite requests",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "kn_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does 'ಹೇಗಿದ್ದೀರಾ?' mean?",
                            targetPhrase = "ಹೇಗಿದ್ದೀರಾ?",
                            transliteration = "Hegiddeeraa?",
                            dialectTag = "Mysuru-Bengaluru",
                            options = listOf("How are you?", "Where are you going?", "How much is this?", "Good night"),
                            correctAnswer = "How are you?",
                            explanation = "Reply with 'ಚೆನ್ನಾಗಿದ್ದೇನೆ' (Chennaagiddene — I am fine)."
                        ),
                        QuizQuestion(
                            id = "kn_q2",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "In North Karnataka (Dharwad), 'ಆರಾಮ ಅದೀರಿ?' asks:",
                            targetPhrase = "ಆರಾಮ ಅದೀರಿ?",
                            transliteration = "Aaraama adeeri?",
                            dialectTag = "Hubballi-Dharwad",
                            options = listOf("Are you doing well?", "Is the bus late?", "What is the price?", "Where is water?"),
                            correctAnswer = "Are you doing well?",
                            explanation = "'ಆರಾಮ' (aaraama) means relaxed/well."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("kn_w1", "ಅ", "a", "Short 'a'", "Smooth circular arc curving up with a top crest", "ಅಮ್ಮ (Amma)", "Mother", "Vowel"),
                WritingCharacter("kn_w2", "ಕ", "ka", "Crisp 'k'", "Small top loop sweeping down and around with roof crest", "ಕನ್ನಡ (Kannada)", "Kannada", "Consonant")
            )
        ),

        IndianLanguage(
            id = "malayalam",
            name = "Malayalam",
            nativeName = "മലയാളം",
            scriptName = "Malayalam",
            localeTag = "ml-IN",
            accentColorHex = 0xFF047857,
            sampleAkshara = "മ",
            speakersInfo = "38M+ speakers in Kerala & Lakshadweep",
            dialects = listOf(
                RegionalDialect(
                    id = "malayalam_central",
                    name = "Central Kerala",
                    region = "Kochi, Thrissur & Ernakulam",
                    signatureGreeting = "നമസ്കാരം, സുഖമാണോ?",
                    greetingMeaning = "Hello, are you well?",
                    dialectNote = "Standard broadcast & everyday Kochi cadence."
                ),
                RegionalDialect(
                    id = "malayalam_malabar",
                    name = "Malabar",
                    region = "Kozhikode, Kannur & Malappuram",
                    signatureGreeting = "എന്തൊക്കെയുണ്ട് വിശേഷം?",
                    greetingMeaning = "What's all the news?",
                    dialectNote = "Rich northern Kerala vocabulary with warm hospitality."
                ),
                RegionalDialect(
                    id = "malayalam_travancore",
                    name = "Travancore",
                    region = "Thiruvananthapuram & Kollam",
                    signatureGreeting = "സുഖമല്ലേ?",
                    greetingMeaning = "All good, right?",
                    dialectNote = "Melodic southern inflection with distinctive polite particles."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "ml_unit_1",
                    unitNumber = 1,
                    title = "Sukhamano & Kerala Hospitality",
                    subtitle = "Greetings & everyday essentials",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "ml_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does 'സുഖമാണോ?' mean?",
                            targetPhrase = "സുഖമാണോ?",
                            transliteration = "Sukhamaano?",
                            dialectTag = "Central Kerala",
                            options = listOf("Are you well?", "Where is the beach?", "How much is this?", "Good bye"),
                            correctAnswer = "Are you well?",
                            explanation = "Reply 'സുഖമാണ്' (Sukhamaanu — I am well!)."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("ml_w1", "അ", "a", "Short 'a'", "Rounded triple-loop swirl characteristic of Malayalam", "അമ്മ (Amma)", "Mother", "Vowel"),
                WritingCharacter("ml_w2", "മ", "ma", "Soft 'm'", "Loop left, arch over, and curl smoothly at bottom right", "മലയാളം (Malayalam)", "Malayalam", "Consonant")
            )
        ),

        IndianLanguage(
            id = "gujarati",
            name = "Gujarati",
            nativeName = "ગુજરાતી",
            scriptName = "Gujarati",
            localeTag = "gu-IN",
            accentColorHex = 0xFFC2410C,
            sampleAkshara = "ગ",
            speakersInfo = "60M+ speakers across Gujarat, Daman & Diu",
            dialects = listOf(
                RegionalDialect(
                    id = "gujarati_standard",
                    name = "Charotari (Standard)",
                    region = "Ahmedabad & Vadodara",
                    signatureGreeting = "નમસ્તે, કેમ છો?",
                    greetingMeaning = "Hello, how are you?",
                    dialectNote = "Clean standard Gujarati without top shirorekha bar."
                ),
                RegionalDialect(
                    id = "gujarati_kathiawadi",
                    name = "Kathiawadi",
                    region = "Rajkot, Bhavnagar & Saurashtra",
                    signatureGreeting = "રામ રામ, મોજમાં ને?",
                    greetingMeaning = "Greetings, enjoying life?",
                    dialectNote = "Warm, joyful Saurashtra phrasing full of 'મોજ' (joy)."
                ),
                RegionalDialect(
                    id = "gujarati_surti",
                    name = "Surti",
                    region = "Surat & South Gujarat",
                    signatureGreeting = "કેમ છો, મજામાં ને?",
                    greetingMeaning = "How are you, having fun?",
                    dialectNote = "Lively South Gujarat dialect celebrated for food & humor."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "gu_unit_1",
                    unitNumber = 1,
                    title = "Kem Cho & Majama",
                    subtitle = "Iconic Gujarati greetings & Kathiawadi joy",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "gu_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "How do you respond to 'કેમ છો?' (Kem cho?)",
                            targetPhrase = "મજામાં છું",
                            transliteration = "Majaamaa chhu",
                            dialectTag = "Charotari",
                            options = listOf("I am doing great!", "I don't know", "Where is the road?", "Please wait"),
                            correctAnswer = "I am doing great!",
                            explanation = "'મજામાં' (majaamaa) literally means 'in joy/fun'!"
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("gu_w1", "ગ", "ga", "Hard 'g' in 'go'", "Curved left hook beside a clean vertical stroke (no top bar)", "ગુજરાત (Gujarat)", "Gujarat", "Consonant"),
                WritingCharacter("gu_w2", "ક", "ka", "Crisp 'k'", "Vertical line with left loop and right arc", "કમળ (Kamal)", "Lotus", "Consonant")
            )
        ),

        IndianLanguage(
            id = "punjabi",
            name = "Punjabi",
            nativeName = "ਪੰਜਾਬੀ",
            scriptName = "Gurmukhi",
            localeTag = "pa-IN",
            accentColorHex = 0xFF0369A1,
            sampleAkshara = "ੴ",
            speakersInfo = "35M+ speakers in Punjab, Chandigarh & Haryana",
            dialects = listOf(
                RegionalDialect(
                    id = "punjabi_majhi",
                    name = "Majhi (Standard)",
                    region = "Amritsar & Gurdaspur",
                    signatureGreeting = "ਸਤ ਸ੍ਰੀ ਅਕਾਲ, ਕੀ ਹਾਲ ਹੈ?",
                    greetingMeaning = "Respectful hello, how are you?",
                    dialectNote = "Prestige dialect of Amritsar and Gurmukhi literature."
                ),
                RegionalDialect(
                    id = "punjabi_malwai",
                    name = "Malwai",
                    region = "Ludhiana, Patiala & Bathinda",
                    signatureGreeting = "ਕੀ ਹਾਲ ਆ ਜੀ?",
                    greetingMeaning = "How are you doing?",
                    dialectNote = "Uses 'ਆ' (aa) instead of 'ਹੈ' (hai) for lively conversational rhythm."
                ),
                RegionalDialect(
                    id = "punjabi_doabi",
                    name = "Doabi",
                    region = "Jalandhar & Hoshiarpur",
                    signatureGreeting = "ਵਧੀਆ ਜੀ, ਤੁਸੀਂ ਸੁਣਾਓ?",
                    greetingMeaning = "Great! Tell me about yourself?",
                    dialectNote = "Warm dialect between the Beas and Sutlej rivers."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "pa_unit_1",
                    unitNumber = 1,
                    title = "Sat Sri Akal & Warmth",
                    subtitle = "Gurmukhi greetings & Malwai rhythm",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "pa_q1",
                            type = QuestionType.MULTIPLE_CHOICE,
                            prompt = "What does 'ਬਹੁਤ ਵਧੀਆ' mean?",
                            targetPhrase = "ਬਹੁਤ ਵਧੀਆ",
                            transliteration = "Bahut vadhiyaa",
                            dialectTag = "Majhi",
                            options = listOf("Very good / Awesome!", "See you later", "Too expensive", "Where is home?"),
                            correctAnswer = "Very good / Awesome!",
                            explanation = "'ਵਧੀਆ' (vadhiyaa) means excellent or great."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("pa_w1", "ਸ", "sa", "Crisp 's'", "Top bar, rounded left loop meeting right vertical stem", "ਸਤਿ (Sat)", "Truth", "Gurmukhi"),
                WritingCharacter("pa_w2", "ਪ", "pa", "Like 'p' in 'park'", "Open top curve descending into right vertical stem", "ਪੰਜਾਬ (Punjab)", "Punjab", "Gurmukhi")
            )
        ),

        IndianLanguage(
            id = "odia",
            name = "Odia",
            nativeName = "ଓଡ଼ିଆ",
            scriptName = "Odia",
            localeTag = "or-IN",
            accentColorHex = 0xFF7C3AED,
            sampleAkshara = "ଅ",
            speakersInfo = "40M+ speakers across Odisha",
            dialects = listOf(
                RegionalDialect(
                    id = "odia_cuttack",
                    name = "Cuttack-Puri (Standard)",
                    region = "Bhubaneswar, Cuttack & Puri",
                    signatureGreeting = "ନମସ୍କାର, କେମିତି ଅଛନ୍ତି?",
                    greetingMeaning = "Hello, how are you?",
                    dialectNote = "Rounded umbrella-like Odia script famous from coastal Odisha."
                ),
                RegionalDialect(
                    id = "odia_sambalpuri",
                    name = "Sambalpuri",
                    region = "Western Odisha (Sambalpur & Bargarh)",
                    signatureGreeting = "ଜୁହାର, କେନ୍ତା ଅଛନ୍?",
                    greetingMeaning = "Respectful Juhar greeting, how are you?",
                    dialectNote = "Celebrated Western Odisha dialect using 'ଜୁହାର' (Juhar) and 'କେନ୍ତା' (Kenta)."
                )
            ),
            units = listOf(
                LessonUnit(
                    id = "or_unit_1",
                    unitNumber = 1,
                    title = "Namaskar & Juhar",
                    subtitle = "Coastal Odia & Sambalpuri greetings",
                    xpReward = 35,
                    questions = listOf(
                        QuizQuestion(
                            id = "or_q1",
                            type = QuestionType.DIALECT_NUANCE,
                            prompt = "In Sambalpuri (Western Odisha), what is the iconic respectful greeting?",
                            targetPhrase = "ଜୁହାର",
                            transliteration = "Juhaar",
                            dialectTag = "Sambalpuri",
                            options = listOf("ଜୁହାର (Juhar)", "ଧନ୍ୟବାଦ", "ପାଣି", "ଭଲ"),
                            correctAnswer = "ଜୁହାର (Juhar)",
                            explanation = "'ଜୁହାର' is the proud, heartfelt greeting of Western Odisha."
                        )
                    )
                )
            ),
            writingCharacters = listOf(
                WritingCharacter("or_w1", "ଅ", "a", "Rounded 'aw'", "Signature Odia circular dome arching over inner curves", "ଅତିଥି (Atithi)", "Guest", "Vowel"),
                WritingCharacter("or_w2", "ଓ", "o", "Long 'o'", "Graceful double-curved umbrella arc", "ଓଡ଼ିଆ (Odia)", "Odia", "Vowel")
            )
        )
    )

    fun findLanguage(id: String): IndianLanguage =
        languages.firstOrNull { it.id == id } ?: languages.first()

    fun findDialect(language: IndianLanguage, dialectId: String): RegionalDialect =
        language.dialects.firstOrNull { it.id == dialectId } ?: language.dialects.first()
}
