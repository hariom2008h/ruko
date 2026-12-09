package com.ruko.app.core

enum class Language(val label: String) {
    HINGLISH("Hinglish"),
    HINDI("हिंदी"),
    ENGLISH("English")
}

/** Every word the app shows. Kept in code because Hinglish is not an Android locale. */
data class Strings(
    // Setup
    val setupTitle: String,
    val setupIntro: String,
    val accessibilityTitle: String,
    val accessibilityText: String,
    val openSettings: String,
    val restrictedHint: String,
    val openAppInfo: String,
    val overlayTitle: String,
    val overlayText: String,
    val allow: String,
    val granted: String,
    val start: String,
    // Home
    val brand: String,
    val rules: String,
    val youStopped: String,
    val times: (Int) -> String,
    val wentAhead: (Int) -> String,
    val passesToday: String,
    val passesLeft: (left: Int, total: Int) -> String,
    val blocking: String,
    val off: String,
    val lastReason: String,
    val tryPause: String,
    // Pause
    val stop: String,
    val breathe: String,
    val opened: (String) -> String,
    val seconds: String,
    val nthTime: (Int) -> String,
    val goBack: String,
    val stillWatch: String,
    val noPasses: String,
    // Reason
    val why: String,
    val reasonHint: String,
    val reasonExample: String,
    val howLong: String,
    val minute: String,
    val passesAfter: (Int) -> String,
    val neverMind: String,
    val letMeWatch: String,
    // Rules
    val back: String,
    val yourRules: String,
    val language: String,
    val dailyPasses: String,
    val dailyPassesSub: String,
    val fewer: String,
    val more: String,
    val growingWait: String,
    val growingWaitSub: String,
    val nightBlock: String,
    val nightBlockSub: String,
    val swipeStop: String,
    val swipeStopSub: String,
    val strict: String,
    val strictSub: String,
    // Messages
    val sentBack: String,
    val overlayMissing: String,
    // Error report
    val errorTitle: String,
    val errorHint: String,
    val errorClear: String,
    // Keep alive
    val batteryTitle: String,
    val batteryText: String,
    val batteryButton: String,
    val autostartButton: String,
    val batterySaverButton: String,
    val notifButton: String,
    // Reminder
    val offTitle: String,
    val offText: String,
    val runningTitle: String,
    val runningText: String,
    // Detection tools
    val detectionTitle: String,
    val detectionIntro: String,
    val detectionReportOn: String,
    val detectionReportSub: String,
    val copyReport: String,
    val clearReport: String,
    val reportEmpty: String,
    val extraIdsTitle: String,
    val extraIdsHint: String
) {
    companion object {
        fun of(language: Language): Strings = when (language) {
            Language.HINGLISH -> hinglish
            Language.HINDI -> hindi
            Language.ENGLISH -> english
        }

        private fun hindiOrdinal(n: Int): String = when (n) {
            1 -> "पहली"
            2 -> "दूसरी"
            3 -> "तीसरी"
            4 -> "चौथी"
            5 -> "पाँचवीं"
            6 -> "छठी"
            else -> "${n}वीं"
        }

        fun englishOrdinal(n: Int): String {
            val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
                1 -> "st"
                2 -> "nd"
                3 -> "rd"
                else -> "th"
            }
            return "$n$suffix"
        }

        private val hinglish = Strings(
            setupTitle = "दो अनुमति,\nफिर काम शुरू",
            setupIntro = "Shorts या Reels खुलते ही रुको आपको एक पल रोकेगा।",
            accessibilityTitle = "1. Accessibility",
            accessibilityText = "इससे पता चलता है कि screen पर short video खुला है। आपका text न save होता है, न कहीं भेजा जाता है।",
            openSettings = "Settings खोलें",
            restrictedHint = "अगर switch बंद (Restricted) दिखे: App info खोलें, ऊपर ⋮ दबाकर \"Allow restricted settings\" चुनें।",
            openAppInfo = "App info खोलें",
            overlayTitle = "2. दूसरे apps के ऊपर दिखना",
            overlayText = "इससे रोक वाली screen video के ऊपर आ पाती है।",
            allow = "अनुमति दें",
            granted = "✓ हो गया",
            start = "शुरू करें",
            brand = "रुको",
            rules = "नियम",
            youStopped = "आज आप रुके",
            times = { "$it बार" },
            wentAhead = { "और $it बार आगे बढ़े" },
            passesToday = "आज की छूट",
            passesLeft = { left, total -> "$total में से $left बाकी" },
            blocking = "रोक चालू",
            off = "बंद",
            lastReason = "पिछली बार आपने लिखा था",
            tryPause = "रोक वाली screen आज़माएँ",
            stop = "रुको।",
            breathe = "एक लंबी साँस लो।",
            opened = { "$it खुला था" },
            seconds = "सेकंड",
            nthTime = { "आज यह ${hindiOrdinal(it)} बार है।" },
            goBack = "वापस चलो",
            stillWatch = "फिर भी देखना है",
            noPasses = "आज की सारी छूट ख़त्म हो गई।",
            why = "क्यों देखना है?",
            reasonHint = "कम से कम 3 शब्द लिखें",
            reasonExample = "जैसे: दोस्त का भेजा video",
            howLong = "कितनी देर?",
            minute = "मिनट",
            passesAfter = { if (it == 0) "इसके बाद आज की कोई छूट नहीं बचेगी।" else "इसके बाद आज $it छूट बचेगी।" },
            neverMind = "रहने दो, वापस",
            letMeWatch = "देखने दो",
            back = "वापस",
            yourRules = "आपके नियम",
            language = "Language",
            dailyPasses = "रोज़ की छूट",
            dailyPassesSub = "दिन में कितनी बार",
            fewer = "छूट कम करें",
            more = "छूट बढ़ाएँ",
            growingWait = "हर बार इंतज़ार बढ़े",
            growingWaitSub = "15, 30, 60, 120 सेकंड",
            nightBlock = "रात में पूरी रोक",
            nightBlockSub = "रात 11 से सुबह 6",
            swipeStop = "5 swipe के बाद रोको",
            swipeStopSub = "छूट के दौरान भी",
            strict = "सख़्त mode",
            strictSub = "सवाल नहीं, सीधा वापस",
            sentBack = "रुको: वापस भेज दिया",
            overlayMissing = "रुको: \"दूसरे apps के ऊपर दिखना\" की अनुमति दें",
            errorTitle = "Service का log",
            errorHint = "Service कब चालू और कब बंद हुई, यहाँ लिखा है। दबाकर रखें, copy करें और भेज दें। यह phone से बाहर नहीं जाता।",
            errorClear = "Log हटाएँ",
            batteryTitle = "3. Phone इसे बंद न करे",
            batteryText = "कई phones battery बचाने के लिए Ruko को बंद कर देते हैं, और तब Accessibility भी बंद हो जाती है। ये बटन उसे रोकते हैं।",
            batteryButton = "Battery की छूट दें",
            autostartButton = "Auto-start खोलें",
            batterySaverButton = "Battery saver खोलें (Xiaomi)",
            notifButton = "Notification की अनुमति",
            offTitle = "रुको की Accessibility बंद है",
            offText = "Shorts नहीं रुकेंगे। दबाकर फिर चालू करें।",
            runningTitle = "रुको चालू है",
            runningText = "Shorts और Reels पर नज़र रख रहा है।",
            detectionTitle = "पहचान जाँचने के tools",
            detectionIntro = "अगर Shorts या Reels न रुकें: नीचे report चालू करें, उस app में video कुछ second देखें, फिर यहाँ लौटकर Copy करें और भेज दें। इसमें सिर्फ़ view ID, class और size होता है, screen का text नहीं।",
            detectionReportOn = "Detection report",
            detectionReportSub = "काम होने पर बंद कर दें",
            copyReport = "Report copy करें",
            clearReport = "Report हटाएँ",
            reportEmpty = "अभी कोई report नहीं।",
            extraIdsTitle = "अपने view ID जोड़ें",
            extraIdsHint = "हर app के लिए ID का खास हिस्सा (कम से कम 4 अक्षर), कॉमा से अलग।"
        )

        private val hindi = hinglish.copy(
            setupIntro = "छोटे वीडियो खुलते ही रुको आपको एक पल रोकेगा।",
            accessibilityTitle = "1. सुलभता सेवा",
            accessibilityText = "इससे पता चलता है कि पर्दे पर छोटा वीडियो खुला है। आपका लिखा हुआ न सहेजा जाता है, न कहीं भेजा जाता है।",
            openSettings = "सेटिंग खोलें",
            restrictedHint = "अगर स्विच बंद (Restricted) दिखे: ऐप की जानकारी खोलें, ऊपर ⋮ दबाकर \"Allow restricted settings\" चुनें।",
            openAppInfo = "ऐप की जानकारी खोलें",
            overlayTitle = "2. दूसरे ऐप के ऊपर दिखना",
            overlayText = "इससे रोक वाली स्क्रीन वीडियो के ऊपर आ पाती है।",
            tryPause = "रोक वाली स्क्रीन आज़माएँ",
            reasonExample = "जैसे: दोस्त का भेजा वीडियो",
            language = "भाषा",
            swipeStop = "5 वीडियो के बाद रोको",
            strict = "सख़्त तरीका",
            overlayMissing = "रुको: \"दूसरे ऐप के ऊपर दिखना\" की अनुमति दें",
            errorTitle = "सेवा का लॉग",
            errorHint = "सेवा कब चालू और कब बंद हुई, यहाँ लिखा है। दबाकर रखें, कॉपी करें और भेज दें। यह फ़ोन से बाहर नहीं जाता।",
            errorClear = "लॉग हटाएँ",
            batteryTitle = "3. फ़ोन इसे बंद न करे",
            batteryText = "कई फ़ोन बैटरी बचाने के लिए रुको को बंद कर देते हैं, और तब सुलभता सेवा भी बंद हो जाती है। ये बटन उसे रोकते हैं।",
            batteryButton = "बैटरी की छूट दें",
            autostartButton = "ऑटो-स्टार्ट खोलें",
            batterySaverButton = "बैटरी सेवर खोलें (Xiaomi)",
            notifButton = "सूचना की अनुमति",
            offTitle = "रुको की सुलभता सेवा बंद है",
            offText = "छोटे वीडियो नहीं रुकेंगे। दबाकर फिर चालू करें।",
            runningTitle = "रुको चालू है",
            runningText = "छोटे वीडियो पर नज़र रख रहा है।",
            detectionTitle = "पहचान जाँचने के औज़ार",
            detectionIntro = "अगर छोटे वीडियो न रुकें: नीचे रिपोर्ट चालू करें, उस ऐप में वीडियो कुछ सेकंड देखें, फिर यहाँ लौटकर कॉपी करें और भेज दें। इसमें सिर्फ़ व्यू आईडी, क्लास और आकार होता है, स्क्रीन का लिखा नहीं।",
            detectionReportOn = "पहचान रिपोर्ट",
            detectionReportSub = "काम होने पर बंद कर दें",
            copyReport = "रिपोर्ट कॉपी करें",
            clearReport = "रिपोर्ट हटाएँ",
            reportEmpty = "अभी कोई रिपोर्ट नहीं।",
            extraIdsTitle = "अपने व्यू आईडी जोड़ें",
            extraIdsHint = "हर ऐप के लिए आईडी का खास हिस्सा (कम से कम 4 अक्षर), कॉमा से अलग।"
        )

        private val english = Strings(
            setupTitle = "Two permissions,\nthen you are set",
            setupIntro = "Ruko stops you for a moment when Shorts or Reels open.",
            accessibilityTitle = "1. Accessibility",
            accessibilityText = "This tells Ruko a short video is on screen. Your text is never saved or sent.",
            openSettings = "Open Settings",
            restrictedHint = "If the switch says Restricted: open App info, tap ⋮ at the top and choose \"Allow restricted settings\".",
            openAppInfo = "Open App info",
            overlayTitle = "2. Show over other apps",
            overlayText = "This lets the pause screen appear on top of the video.",
            allow = "Allow",
            granted = "✓ Done",
            start = "Get started",
            brand = "Ruko",
            rules = "Rules",
            youStopped = "Today you stopped",
            times = { if (it == 1) "1 time" else "$it times" },
            wentAhead = { if (it == 1) "and went ahead 1 time" else "and went ahead $it times" },
            passesToday = "Passes today",
            passesLeft = { left, total -> "$left of $total left" },
            blocking = "Blocking",
            off = "Off",
            lastReason = "Last time you wrote",
            tryPause = "Try the pause screen",
            stop = "Stop.",
            breathe = "Take one long breath.",
            opened = { "You opened $it" },
            seconds = "seconds",
            nthTime = { "This is the ${englishOrdinal(it)} time today." },
            goBack = "Go back",
            stillWatch = "I still want to watch",
            noPasses = "You have used all of today's passes.",
            why = "Why do you want to watch?",
            reasonHint = "Write at least 3 words",
            reasonExample = "e.g. a video my friend sent",
            howLong = "For how long?",
            minute = "min",
            passesAfter = {
                when (it) {
                    0 -> "You will have no passes left today after this."
                    1 -> "You will have 1 pass left today after this."
                    else -> "You will have $it passes left today after this."
                }
            },
            neverMind = "Never mind, go back",
            letMeWatch = "Let me watch",
            back = "Back",
            yourRules = "Your rules",
            language = "Language",
            dailyPasses = "Daily passes",
            dailyPassesSub = "Times per day",
            fewer = "Fewer passes",
            more = "More passes",
            growingWait = "Longer wait each time",
            growingWaitSub = "15, 30, 60, 120 seconds",
            nightBlock = "Block fully at night",
            nightBlockSub = "11 pm to 6 am",
            swipeStop = "Stop after 5 swipes",
            swipeStopSub = "Even during a pass",
            strict = "Strict mode",
            strictSub = "No questions, straight back",
            sentBack = "Ruko sent you back",
            overlayMissing = "Ruko needs \"Show over other apps\"",
            errorTitle = "Service log",
            errorHint = "When the service started and stopped is written here. Press and hold to copy it and send it over. It never leaves the phone.",
            errorClear = "Clear log",
            batteryTitle = "3. Keep the phone from stopping Ruko",
            batteryText = "Many phones stop Ruko to save battery, and then Accessibility turns off too. These buttons prevent that.",
            batteryButton = "Allow battery use",
            autostartButton = "Open Auto-start",
            batterySaverButton = "Open Battery saver (Xiaomi)",
            notifButton = "Allow notifications",
            offTitle = "Ruko's Accessibility is off",
            offText = "Short videos will not be stopped. Tap to turn it back on.",
            runningTitle = "Ruko is on",
            runningText = "Watching for Shorts and Reels.",
            detectionTitle = "Detection tools",
            detectionIntro = "If Shorts or Reels are not stopped: turn the report on below, watch a video in that app for a few seconds, come back here, copy the report and send it. It holds only view IDs, classes and sizes, never what is written on screen.",
            detectionReportOn = "Detection report",
            detectionReportSub = "Turn it off when you are done",
            copyReport = "Copy report",
            clearReport = "Clear report",
            reportEmpty = "No report yet.",
            extraIdsTitle = "Add your own view IDs",
            extraIdsHint = "For each app, a distinctive part of the ID (at least 4 characters), separated by commas."
        )
    }
}
