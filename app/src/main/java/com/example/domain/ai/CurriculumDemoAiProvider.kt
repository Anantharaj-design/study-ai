package com.example.domain.ai

import com.example.model.AppLanguage
import com.example.model.ExplanationDepth
import com.example.model.GradeBand

class CurriculumDemoAiProvider : AiTutorProvider {
    override val providerId: String = "curriculum_demo_v1"
    override val providerDisplayName: String = "Demo Mode • Curriculum Engine"
    override val isLiveServerBackend: Boolean = false

    override suspend fun generateReply(request: TutorRequest): TutorResponse {
        val detection = if (request.tanglishAutoDetect) {
            LanguageDetector.detect(request.query, request.activeLanguage)
        } else {
            LanguageDetectionResult(request.activeLanguage, false, false)
        }
        val lang = detection.detectedLanguage
        val qLower = request.query.lowercase()
        val band = request.student.gradeBandEnum()

        // 1. Check explicit language switch greeting
        if (detection.explicitSwitchRequested && request.query.split(" ").size <= 6) {
            val switchText = when (lang) {
                AppLanguage.TAMIL -> "சரி! இனி நான் எளிய தமிழில் கற்றுத் தருகிறேன். எந்த பாடத்தைப் பற்றி கேட்க விரும்புகிறீர்கள்?"
                AppLanguage.ENGLISH -> "Sure! I will continue in clear English now. Which topic or problem would you like to explore?"
                AppLanguage.HINDI -> "बिल्कुल! अब मैं सरल हिन्दी में समझाऊँगा। आप कौन-सा विषय पूछना चाहते हैं?"
                AppLanguage.TELUGU -> "సరే! ఇక నుండి నేను సులభమైన తెలుగులో వివరిస్తాను. మీరు ఏ అంశం తెలుసుకోవాలనుకుంటున్నారు?"
                AppLanguage.MALAYALAM -> "ശരി! ഇനി ഞാൻ ലളിതമായ മലയാളത്തിൽ വിശദീകരിക്കാം. ഏത് വിഷയമാണ് പഠിക്കേണ്ടത്?"
                AppLanguage.KANNADA -> "ಸರಿ! ಇನ್ನು ಮುಂದೆ ನಾನು ಸರಳ ಕನ್ನಡದಲ್ಲಿ ವಿವರಿಸುತ್ತೇನೆ. ಯಾವ ವಿಷಯವನ್ನು ಕಲಿಯಲು ಇಷ್ಟಪಡುತ್ತೀರಿ?"
            }
            return TutorResponse(
                replyText = switchText,
                spokenText = switchText,
                detectedLanguage = lang,
                isCodeSwitched = detection.isTanglishCodeSwitched,
                providerBadge = providerDisplayName,
                isDemoMode = true,
                verifiedSourceNote = "Curriculum Demo Mode • Language switched to ${lang.displayName}"
            )
        }

        // 2. Check deterministic MathStepSolver first
        MathStepSolver.trySolve(request.query)?.let { math ->
            return buildMathResponse(math, request, lang, detection.isTanglishCodeSwitched)
        }

        // 3. Handle Study Plan / Revision Notes / Practice Questions intents
        when (request.intent) {
            TutorIntent.STUDY_PLAN -> return buildStudyPlan(request, lang, detection.isTanglishCodeSwitched)
            TutorIntent.REVISION_NOTES -> return buildRevisionNotes(qLower, request, lang, detection.isTanglishCodeSwitched)
            TutorIntent.PRACTICE_QUESTIONS -> return buildPracticeQuestions(qLower, request, lang, detection.isTanglishCodeSwitched)
            TutorIntent.CHECK_ANSWER -> return buildAnswerCheck(request, lang, detection.isTanglishCodeSwitched)
            else -> Unit
        }

        // 4. Verified Curriculum Topic Knowledge Base (Tamil, Tanglish, English, Hindi, Telugu, Malayalam, Kannada)
        if (qLower.contains("photosynthesis") || qLower.contains("ஒளிச்சேர்க்கை") || qLower.contains("प्रकाश संश्लेषण")) {
            return photosynthesisResponse(band, request.depth, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("newton") || qLower.contains("force") || qLower.contains("motion") || qLower.contains("இயக்கம்")) {
            return newtonLawsResponse(band, request.depth, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("water cycle") || qLower.contains("evaporation") || qLower.contains("நீர் சுழற்சி")) {
            return waterCycleResponse(band, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("fraction") || qLower.contains("பின்னம்")) {
            return fractionConceptResponse(band, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("thirukkural") || qLower.contains("திருக்குறள்") || qLower.contains("tamil")) {
            return tamilLiteratureResponse(lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("coding") || qLower.contains("loop") || qLower.contains("variable") || qLower.contains("python")) {
            return codingConceptResponse(band, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("solar") || qLower.contains("planet") || qLower.contains("earth") || qLower.contains("சூரிய")) {
            return solarSystemResponse(band, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("noun") || qLower.contains("verb") || qLower.contains("grammar") || qLower.contains("sentence")) {
            return grammarResponse(band, lang, detection.isTanglishCodeSwitched)
        }
        if (qLower.contains("hello") || qLower.contains("hi") || qLower.contains("vanakkam") || qLower.contains("வணக்கம்") || qLower.contains("namaste")) {
            return greetingResponse(request.student.studentName, band, lang, detection.isTanglishCodeSwitched)
        }

        // 5. Honest uncertainty fallback — never invent textbook facts!
        val honestText = when (lang) {
            AppLanguage.TAMIL -> "நல்ல கேள்வி! ஆனால் இந்த தலைப்புக்கான சரிபார்க்கப்பட்ட பாடப்புத்தக விளக்கம் தற்போது ஆஃப்லைன் டெமோ பதிப்பில் இல்லை. நான் தவறான தகவலைக் கூற மாட்டேன். Photosynthesis, Fractions, Newton's Laws, Water Cycle, Thirukkural, அல்லது கணிதக் கணக்குகள் (எ.கா: 2x + 4 = 12) குறித்து கேளுங்கள்; அல்லது Settings-இல் சரிபார்க்கப்பட்ட AI சேவையகத்தை இணைக்கவும்."
            AppLanguage.HINDI -> "यह अच्छा प्रश्न है, लेकिन इस विषय की सत्यापित पाठ्यपुस्तक सामग्री अभी ऑफ़लाइन डेमो मोड में उपलब्ध नहीं है। मैं गलत तथ्य नहीं बनाऊँगा। कृपया Photosynthesis, Fractions, Newton's Laws, Water Cycle, या गणित के समीकरण (जैसे 2x + 4 = 12) पूछें।"
            else -> "That is a thoughtful question! In Demo Mode, I only answer topics backed by verified curriculum notes or deterministic math solving so I never invent textbook facts. Try asking about Photosynthesis, Newton's Laws, Water Cycle, Fractions, Grammar, Coding Loops, Thirukkural, or a math problem like '2x + 4 = 12' or '25% of 200'!"
        }

        return TutorResponse(
            replyText = honestText,
            spokenText = honestText,
            detectedLanguage = lang,
            isCodeSwitched = detection.isTanglishCodeSwitched,
            followUpQuestion = "Would you like a study plan or practice quiz for ${request.student.gradeLabel}?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Honest Uncertainty Guard • No external AI backend configured"
        )
    }

    private fun buildMathResponse(
        math: MathSolutionResult,
        request: TutorRequest,
        lang: AppLanguage,
        isCodeSwitched: Boolean
    ): TutorResponse {
        val showHintsOnly = request.intent == TutorIntent.HINTS_FIRST
        val body = if (showHintsOnly) {
            buildString {
                appendLine(
                    if (lang == AppLanguage.TAMIL) "முதலில் விடையைக் கண்டுபிடிக்க முயற்சிப்போம்! இதோ சில குறிப்புகள் (Hints):"
                    else "Let's try solving '${math.expression}' together! Here are hints before the answer:"
                )
                math.hints.forEach { appendLine("• $it") }
                appendLine("\nTry writing your step, then tap 'Show Full Steps' or tell me your answer!")
            }
        } else {
            buildString {
                appendLine(
                    if (lang == AppLanguage.TAMIL) "'${math.expression}' கணக்கின் படிப்படியான தீர்வு:"
                    else "Step-by-step solution for ${math.expression}:"
                )
                math.steps.forEachIndexed { i, step -> appendLine("${i + 1}. $step") }
            }
        }
        return TutorResponse(
            replyText = body.trim(),
            spokenText = if (showHintsOnly) math.hints.joinToString(". ") else "${math.steps.joinToString(". ")}.",
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            hints = math.hints,
            stepByStep = if (showHintsOnly) emptyList() else math.steps,
            followUpQuestion = if (showHintsOnly) "What value did you get for step 1?" else "Would you like a similar practice problem?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Deterministic Math Engine • Verified Calculation"
        )
    }

    private fun photosynthesisResponse(
        band: GradeBand,
        depth: ExplanationDepth,
        lang: AppLanguage,
        isCodeSwitched: Boolean
    ): TutorResponse {
        val isSenior = band == GradeBand.GRADE_9_10 || band == GradeBand.GRADE_11_12 || depth == ExplanationDepth.ADVANCED
        val text = when (lang) {
            AppLanguage.TAMIL -> if (isCodeSwitched) {
                "சூப்பர் கேள்வி! Photosynthesis (ஒளிச்சேர்க்கை) என்றால் தாவரங்கள் தமக்குத் தேவையான உணவைத் தாமே தயாரிக்கும் முறை.\n\n1. இலைகளில் உள்ள Chlorophyll (பச்சையம்) சூரிய ஒளியை உறிஞ்சுகிறது.\n2. வேர்கள் மண்ணிலிருந்து நீரை (H2O) எடுத்துச் செல்கின்றன.\n3. இலைகளின் ஸ்டோமாட்டா வழியாக காற்றிலிருந்து Carbon Dioxide (CO2) உள்ளே வருகிறது.\n4. இவை சேர்ந்து Glucose (சர்க்கரை உணவு) மற்றும் Oxygen (O2) உருவாகின்றன.\n\nஎளிய உதாரணம்: நம் வீட்டு சமையலறை போல, இலையே தாவரத்தின் சமையலறை!"
            } else {
                "ஒளிச்சேர்க்கை (Photosynthesis) என்பது பச்சைத் தாவரங்கள் சூரிய ஒளியின் உதவியால் தமக்குத் தேவையான உணவைத் தயாரிக்கும் உயிரியல் செயல்முறையாகும்.\n\n• சூரிய ஒளி + நீர் (H₂O) + கார்பன் டை ஆக்சைடு (CO₂) → குளுக்கோஸ் (உணவு) + ஆக்ஸிஜன் (O₂).\n• இலைகளில் உள்ள பச்சையம் (Chlorophyll) சூரிய ஆற்றலைப் பிடிக்கிறது.\n• உதாரணம்: நம் வீட்டில் சமையலறையில் உணவு சமைப்பது போல, தாவரங்களுக்கு இலைகளே சமையலறை!"
            }
            AppLanguage.HINDI -> "प्रकाश संश्लेषण (Photosynthesis) वह प्रक्रिया है जिससे हरे पौधे सूर्य के प्रकाश, पानी (H₂O) और कार्बन डाइऑक्साइड (CO₂) की मदद से अपना भोजन (ग्लूकोज़) और ऑक्सीजन (O₂) बनाते हैं।\n\n• पत्तियों में मौजूद क्लोरोफिल सूर्य की रोशनी को सोखता है।\n• उदाहरण: जैसे हमारे घर की रसोई में खाना बनता है, वैसे ही पत्तियाँ पौधे की रसोई हैं।"
            else -> if (isSenior) {
                "Photosynthesis is the biochemical process in chloroplasts where photoautotrophs convert light energy into chemical energy:\n\n6CO₂ + 6H₂O + Light (Chlorophyll) → C₆H₁₂O₆ + 6O₂\n\n• Light-dependent reactions (thylakoid membranes): Photolysis of water releases O₂ and generates ATP & NADPH.\n• Calvin Cycle (stroma): Fixes CO₂ via RuBisCO into glucose.\n• Exam Tip: Mention both reactants, chlorophyll catalyst, and products clearly for full board marks."
            } else {
                "Photosynthesis is how green plants make their own food using sunlight!\n\n1. Leaves catch sunlight using a green pigment called Chlorophyll.\n2. Roots drink water (H₂O) from the soil.\n3. Tiny pores on leaves breathe in Carbon Dioxide (CO₂) from the air.\n4. Inside the leaf, they combine to make Glucose (plant food) and release fresh Oxygen (O₂) for us to breathe!\n\nReal-world example: Just like a kitchen cooks rice using heat and water, a green leaf is the plant's sunlit kitchen."
            }
        }
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            hints = listOf("Remember the 3 inputs: Sunlight, Water, and Carbon Dioxide."),
            stepByStep = listOf("Light absorption by chlorophyll", "Water transport via xylem", "CO₂ intake via stomata", "Glucose & Oxygen production"),
            realWorldExample = "A green leaf acts like a solar-powered kitchen!",
            followUpQuestion = if (lang == AppLanguage.TAMIL) "தாவரங்கள் வெளியிடும் வாயு எது என்று சொல்ல முடியுமா?" else "Can you name the gas plants release during photosynthesis?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "NCERT / Samacheer Science Textbook Summary"
        )
    }

    private fun newtonLawsResponse(band: GradeBand, depth: ExplanationDepth, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = when (lang) {
            AppLanguage.TAMIL -> "நியூட்டனின் இயக்க விதிகள் (Newton's Laws):\n1. முதல் விதி (நிலைமம்): புற விசை செயல்படாத வரை, ஓய்வில் உள்ள பொருள் ஓய்விலும், இயக்கத்தில் உள்ள பொருள் தொடர்ந்து இயக்கத்திலும் இருக்கும்.\n2. இரண்டாவது விதி: F = m × a (விசை = நிறை × முடுக்கம்).\n3. மூன்றாவது விதி: ஒவ்வொரு வினைக்கும் சமமான எதிர்வினை உண்டு (எ.கா: ராக்கெட் ஏவுதல்)."
            else -> if (band == GradeBand.GRADE_9_10 || band == GradeBand.GRADE_11_12 || depth == ExplanationDepth.ADVANCED) {
                "Newton's Three Laws of Motion:\n1. Law of Inertia: An object remains at rest or uniform velocity unless acted upon by a net external force.\n2. F = ma: Net force equals rate of change of momentum (dp/dt = ma for constant mass).\n3. Action-Reaction: Forces always act in equal and opposite pairs on two different bodies.\n\nReal-world example: When you jump off a boat onto a dock, you push the boat backward (action) and the boat pushes you forward (reaction)."
            } else {
                "Newton's Laws explain why things move or stay still!\n1. Things keep doing what they're doing unless pushed or pulled (like a football staying still until you kick it).\n2. Heavier things need a stronger push (F = m × a).\n3. Every push pushes back equally (like a balloon zooming when air rushes out!)."
            }
        }
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "Kicking a football and releasing an air-filled balloon.",
            followUpQuestion = "If a bus stops suddenly, why do passengers lean forward?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Verified Physics Curriculum Notes"
        )
    }

    private fun waterCycleResponse(band: GradeBand, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = when (lang) {
            AppLanguage.TAMIL -> "நீர் சுழற்சி (Water Cycle) என்பது பூமியில் நீர் தொடர்ந்து சுழலும் முறை:\n1. ஆவியாதல் (Evaporation): சூரிய வெப்பத்தால் கடல் நீர் நீராவியாகிறது.\n2. குளிர்தல் (Condensation): நீராவி மேலே சென்று மேகங்களாகிறது.\n3. மழை பொழிவு (Precipitation): மேகங்கள் குளிர்ந்து மழையாகப் பெய்கிறது.\n4. சேகரிப்பு (Collection): மழைநீர் ஆறு, கடலுக்குத் திரும்புகிறது."
            else -> "The Water Cycle moves water around Earth in 4 key steps:\n1. Evaporation: Sunlight warms rivers and oceans into water vapor.\n2. Condensation: High in the cool sky, vapor forms clouds (like steam turning into droplets on a cold lid).\n3. Precipitation: Heavy droplets fall as rain or snow.\n4. Collection: Water flows back to rivers, groundwater, and oceans!"
        }
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "Water droplets forming on the lid of a warm pot.",
            followUpQuestion = "Which step turns invisible water vapor back into visible clouds?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "EVS / Geography Verified Curriculum"
        )
    }

    private fun fractionConceptResponse(band: GradeBand, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = when (lang) {
            AppLanguage.TAMIL -> "பின்னம் (Fraction) என்பது ஒரு முழுப் பொருளின் சம பாகத்தைக் குறிக்கும்.\n• மேலே உள்ள எண் = தொகுதி (Numerator) — நாம் எடுத்த பாகங்கள்.\n• கீழே உள்ள எண் = பகுதி (Denominator) — மொத்த சம பாகங்கள்.\nஉதாரணம்: ஒரு தோசையை 4 சம துண்டுகளாக வெட்டி 1 துண்டு எடுத்தால், அது 1/4 ஆகும்."
            else -> "A Fraction shows equal parts of a whole!\n• Top number (Numerator): How many parts you have.\n• Bottom number (Denominator): Total equal parts in the whole.\n\nReal-world example: If a dosa or pizza is cut into 4 equal slices and you eat 1 slice, you ate 1/4!"
        }
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "Sharing 1 pizza or dosa equally among 4 friends (1/4 each).",
            followUpQuestion = "Try asking me to solve a fraction like '1/2 + 1/3'!",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Mathematics Verified Curriculum"
        )
    }

    private fun tamilLiteratureResponse(lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = "திருக்குறள் (Thirukkural) — உலகப் பொதுமறை:\n\"கற்க கசடறக் கற்பவை கற்றபின்\nநிற்க அதற்குத் தக.\"\n\nபொருள் (Meaning): கற்க வேண்டிய நல்ல நூல்களைக் குற்றமறக் கற்க வேண்டும்; கற்ற பிறகு, அந்த அறிவுக்கு ஏற்ப நன்னெறியில் நடக்க வேண்டும்.\nEnglish meaning: Learn thoroughly without flaws whatever is worth learning, and then live your life in accordance with that wisdom."
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = if (lang == AppLanguage.ENGLISH) AppLanguage.TAMIL else lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "Learning traffic safety rules and actually wearing a helmet every ride.",
            followUpQuestion = "Would you like to practice another Thirukkural or Tamil grammar topic?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Samacheer Kalvi Tamil Curriculum"
        )
    }

    private fun codingConceptResponse(band: GradeBand, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = "In programming, a **Loop** lets a computer repeat an instruction automatically without rewriting it!\n\nExample in Python:\n`for step in range(1, 6):`\n`    print(\"Step\", step)`\n\nReal-world example: Brushing each tooth or walking 5 steps forward — same action repeated until finished!"
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "Repeating a song chorus 3 times.",
            followUpQuestion = "How many times will `range(1, 6)` run?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Computer Science Curriculum"
        )
    }

    private fun solarSystemResponse(band: GradeBand, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = "Our Solar System has the Sun at the center and 8 planets orbiting around it:\nMercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus, and Neptune.\n\n• Earth is the 3rd planet from the Sun — in the 'Goldilocks Zone' where liquid water can exist!\n• Jupiter is the largest planet, while Mercury is closest to the Sun."
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "A merry-go-round where the center lamp is the Sun and riders are planets.",
            followUpQuestion = "Which planet is known as the Red Planet?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Science & Astronomy Verified Notes"
        )
    }

    private fun grammarResponse(band: GradeBand, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val text = "Every strong English sentence needs at least a Subject (Noun/Pronoun) and an Action (Verb):\n• Noun: Naming word (e.g., Mitra, book, Chennai)\n• Verb: Action or state word (e.g., reads, shines, learns)\n• Adjective: Describing word (e.g., bright star, curious student)\n\nExample: 'Curious Mitra reads a bright book.'"
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            realWorldExample = "Building with LEGO blocks: Nouns are the bricks, Verbs are the hinges that make them move!",
            followUpQuestion = "Can you spot the verb in: 'The peacock dances in the rain'?",
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "English Grammar Curriculum"
        )
    }

    private fun greetingResponse(name: String, band: GradeBand, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val studentName = name.ifBlank { "Friend" }
        val text = when (lang) {
            AppLanguage.TAMIL -> "வணக்கம் $studentName! நான் உங்கள் ஆசிரியர் மித்ரா (Mitra). ${band.title} பாடங்களில் இன்று எதைப் படிக்கலாம்? Photosynthesis, Fractions, Thirukkural, அல்லது கணிதம் பற்றி கேளுங்கள்!"
            AppLanguage.HINDI -> "नमस्ते $studentName! मैं आपका शिक्षक मित्र (Mitra) हूँ। आज ${band.title} के किस विषय से शुरुआत करें?"
            else -> "Hello $studentName! I'm Mitra, your learning companion for ${band.title}. Ask me any topic like Photosynthesis, Fractions, Newton's Laws, or type a math problem like '2x + 4 = 12'!"
        }
        return TutorResponse(
            replyText = text,
            spokenText = text,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "EduMitra AI Curriculum Demo"
        )
    }

    private fun buildStudyPlan(request: TutorRequest, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val subjects = request.student.subjectsOfInterest.ifEmpty { request.student.gradeBandEnum().coreSubjects.take(3) }
        val plan = buildString {
            appendLine("Personalized 3-Day Learning Plan for ${request.student.studentName} (${request.student.gradeLabel}, ${request.student.boardEnum().shortCode}):")
            appendLine("• Day 1 (20 min): Core Concept — ${subjects.getOrElse(0) { "Mathematics" }} + 5 practice questions.")
            appendLine("• Day 2 (20 min): Reading & Expression — ${subjects.getOrElse(1) { "English / Phonics" }} oral reading & summary.")
            appendLine("• Day 3 (25 min): Active Recall — ${subjects.getOrElse(2) { "Science" }} real-world experiment + Daily Quiz check.")
        }
        return TutorResponse(
            replyText = plan.trim(),
            spokenText = plan.trim(),
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Personalized Plan for ${request.student.levelEnum().title} Level"
        )
    }

    private fun buildRevisionNotes(qLower: String, request: TutorRequest, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val topic = request.query.ifBlank { request.student.gradeBandEnum().coreSubjects.first() }
        val notes = "Quick Revision Notes ($topic • ${request.student.gradeLabel}):\n1. Key Idea: Understand why the rule works before memorizing formulas.\n2. Memory Anchor: Connect the concept to one everyday object at home.\n3. Common Mistake Check: Verify units, signs (+ / -), and spelling.\n4. Self-Test: Explain the concept aloud in 2 sentences without looking!"
        return TutorResponse(
            replyText = notes,
            spokenText = notes,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Structured Study Revision Template"
        )
    }

    private fun buildPracticeQuestions(qLower: String, request: TutorRequest, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val qs = when (request.student.gradeBandEnum()) {
            GradeBand.LKG_UKG, GradeBand.GRADE_1_2 ->
                "Practice Questions (${request.student.gradeLabel}):\n1. Sound out the word 'CAT': /k/ - /a/ - /t/.\n2. What comes after 14? (13, 14, ___)\n3. Name 2 fruits that are yellow or red."
            GradeBand.GRADE_3_5, GradeBand.GRADE_6_8 ->
                "Practice Questions (${request.student.gradeLabel}):\n1. Solve step by step: 25% of 200.\n2. Which part of a plant absorbs water from the soil?\n3. Write one sentence using an action verb."
            GradeBand.GRADE_9_10, GradeBand.GRADE_11_12 ->
                "Board Practice Questions (${request.student.gradeLabel}):\n1. Solve for x: 3x - 9 = 15.\n2. State the balanced equation for Photosynthesis.\n3. Explain Newton's 3rd law with one real-world example."
        }
        return TutorResponse(
            replyText = qs,
            spokenText = qs,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Grade-Calibrated Practice Set"
        )
    }

    private fun buildAnswerCheck(request: TutorRequest, lang: AppLanguage, isCodeSwitched: Boolean): TutorResponse {
        val solved = MathStepSolver.trySolve(request.query)
        val attempt = request.studentAttempt.trim()
        val reply = if (solved != null && attempt.isNotBlank()) {
            val normalizedAns = solved.finalAnswer.replace("x =", "").trim()
            if (attempt.equals(solved.finalAnswer, ignoreCase = true) || attempt.equals(normalizedAns, ignoreCase = true)) {
                "Well done! Your answer '$attempt' matches the verified result (${solved.finalAnswer}). Explaining each step keeps your method strong!"
            } else {
                "Good effort trying '$attempt'! Let's check why the verified result is ${solved.finalAnswer}:\n" +
                    solved.steps.joinToString("\n") { "• $it" }
            }
        } else {
            "Share both the question (e.g., '2x + 4 = 12') and your attempt so I can check your steps gently!"
        }
        return TutorResponse(
            replyText = reply,
            spokenText = reply,
            detectedLanguage = lang,
            isCodeSwitched = isCodeSwitched,
            providerBadge = providerDisplayName,
            isDemoMode = true,
            verifiedSourceNote = "Guided Answer Checker"
        )
    }
}
