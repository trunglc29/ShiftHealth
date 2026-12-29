package com.shifthealth.app.domain

import androidx.annotation.StringRes
import com.shifthealth.app.R
import com.shifthealth.app.util.AppLanguage
import java.time.LocalDate

enum class QuoteCategory(@StringRes val labelRes: Int) {
    THO_KHANG(R.string.discipline_quote_book_tho_khang),
    DUC_HAI(R.string.discipline_quote_book_duc_hai),
    NOI_KINH(R.string.discipline_quote_book_noi_kinh),
    DUONG_SINH(R.string.discipline_quote_book_duong_sinh)
}

data class DisciplineQuote(
    val id: Int,
    val category: QuoteCategory,
    val textVi: String,
    val sourceVi: String,
    val textEn: String,
    val sourceEn: String,
    val textZh: String,
    val sourceZh: String
) {
    fun text(language: AppLanguage): String = when (language) {
        AppLanguage.VI -> textVi
        AppLanguage.EN -> textEn
        AppLanguage.ZH -> textZh
    }

    fun source(language: AppLanguage): String = when (language) {
        AppLanguage.VI -> sourceVi
        AppLanguage.EN -> sourceEn
        AppLanguage.ZH -> sourceZh
    }
}

object DisciplineQuoteRepository {

    val quotes: List<DisciplineQuote> = listOf(
        // ==================== THỌ KHANG BẢO GIÁM (10 câu) ====================
        DisciplineQuote(
            id = 1,
            category = QuoteCategory.THO_KHANG,
            textVi = "Người biết yêu quý sinh mệnh ắt phải giữ gìn tinh khí; tiết dục chính là gốc rễ của trường thọ và bình an.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "One who cherishes life must guard vital essence; moderation of desire is the true root of longevity and peace.",
            sourceEn = "Shoukang Baojian",
            textZh = "欲保生命，必先保精；节欲乃长寿康宁之根本。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 2,
            category = QuoteCategory.THO_KHANG,
            textVi = "Dục niệm buông lung trong khoảnh khắc, hao tổn nguyên khí nhiều ngày mới hồi phục; một lần nhẫn được là một lần tích phúc.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "A moment of indulgence depletes vital energy that takes days to rebuild; every act of restraint accumulates lasting merit.",
            sourceEn = "Shoukang Baojian",
            textZh = "纵欲一时，耗损元气累日难复；能忍一念，即是积福一分。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 3,
            category = QuoteCategory.THO_KHANG,
            textVi = "Thanh tâm quả dục thì tinh thần sáng suốt, tạng phủ yên hòa, bệnh tật khó bề xâm nhập.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "With a clear heart and few desires, the spirit stays lucid, internal organs remain harmonious, and illness finds no entry.",
            sourceEn = "Shoukang Baojian",
            textZh = "清心寡欲，则精神爽朗，脏腑安和，百病难侵。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 4,
            category = QuoteCategory.THO_KHANG,
            textVi = "Giữ mình ngay cả nơi không người thấy, đó mới thực là công phu chân chính của người quân tử.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "Guarding one's conduct even when no one is watching is the genuine discipline of a noble character.",
            sourceEn = "Shoukang Baojian",
            textZh = "暗室不欺，独处慎心，方为真修实练之工夫。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 5,
            category = QuoteCategory.THO_KHANG,
            textVi = "Mắt không nhìn cảnh loạn tâm, tai không nghe lời khơi dục; cửa giác quan đã đóng thì tâm tự yên bình.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "Keep the eyes from images that stir restlessness and the ears from provocative talk; when the senses are guarded, the mind settles naturally.",
            sourceEn = "Shoukang Baojian",
            textZh = "目不视邪色，耳不听淫声；六根既守，其心自定。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 6,
            category = QuoteCategory.THO_KHANG,
            textVi = "Sức khỏe, trí nhớ và ý chí đều bắt nguồn từ thận tinh sung mãn; biết tiết giữ là tự bảo vệ tương lai của chính mình.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "Strength, memory, and willpower all spring from abundant vital essence; self-restraint is protecting your own future.",
            sourceEn = "Shoukang Baojian",
            textZh = "体健、智明、志坚，皆由肾精充盈；能自节制，即护己前程。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 7,
            category = QuoteCategory.THO_KHANG,
            textVi = "Chớ vì mệt mỏi hay nhàn rỗi mà buông lỏng bản thân; lúc tinh thần rã rời chính là lúc cần giữ giới nhất.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "Never lower your guard out of fatigue or idleness; when energy is worn down is precisely when vigilance matters most.",
            sourceEn = "Shoukang Baojian",
            textZh = "勿因劳倦闲散而自纵；精神懈怠之时，尤当严守戒慎。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 8,
            category = QuoteCategory.THO_KHANG,
            textVi = "Người biết xa lánh sắc dục thì khí sắc tươi nhuận, bước đi vững vàng, tâm không hổ thẹn với trời đất.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "One who turns away from sensual excess gains a clear complexion, steady stride, and a conscience free of regret.",
            sourceEn = "Shoukang Baojian",
            textZh = "远离色欲者，气色清润，步履稳健，俯仰无愧于心。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 9,
            category = QuoteCategory.THO_KHANG,
            textVi = "Một ngày giữ trọn thanh tịnh là một ngày nuôi dưỡng chính khí; tích tiểu thành đại, vận mệnh theo đó mà đổi thay.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "Each single day kept pure nourishes upright vitality; small daily victories accumulate to transform one's destiny.",
            sourceEn = "Shoukang Baojian",
            textZh = "一日清净，便养一日正气；积微成著，命运随之而转。",
            sourceZh = "《寿康宝鉴》"
        ),
        DisciplineQuote(
            id = 10,
            category = QuoteCategory.THO_KHANG,
            textVi = "Lấy việc đọc sách lành, vận động thân thể và ngủ nghỉ điều độ làm bạn, dục vọng tự khắc không còn chỗ trú ngụ.",
            sourceVi = "Thọ Khang Bảo Giám",
            textEn = "Make wholesome reading, physical exercise, and regular rest your companions, and restless craving will find nowhere to dwell.",
            sourceEn = "Shoukang Baojian",
            textZh = "亲近善书、勤于运动、起居有节，则妄欲自无容身之地。",
            sourceZh = "《寿康宝鉴》"
        ),

        // ==================== DỤC HẢI HỒI CUỒNG - CHU AN SĨ (8 câu) ====================
        DisciplineQuote(
            id = 11,
            category = QuoteCategory.DUC_HAI,
            textVi = "Tà niệm vừa mới manh nha liền nhận biết và dứt ngay, như dập tia lửa nhỏ trước khi cháy lan thành rừng.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "Recognize an unruly thought the instant it arises and cut it off immediately, like extinguishing a spark before it burns a forest.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "邪念初起即觉，觉即斩断，如扑星火于未燃。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 12,
            category = QuoteCategory.DUC_HAI,
            textVi = "Không sợ niệm khởi, chỉ sợ giác chậm; một niệm tỉnh giác soi sáng liền tan mây mù mê lầm.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "Do not fear a thought arising—fear only slow awareness; a single flash of mindfulness disperses the fog of delusion.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "不怕念起，只怕觉迟；一念回光，迷云顿散。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 13,
            category = QuoteCategory.DUC_HAI,
            textVi = "Sóng dục cuồn cuộn cũng chỉ sinh ra từ một niệm chấp trước; quay đầu dừng lại, biển sóng liền hóa mặt hồ phẳng lặng.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "Even surging waves of craving spring from a single clinging thought; pause and turn back, and the storm becomes a still lake.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "欲海狂澜，皆由一念执着而生；回头即止，风浪顿成澄潭。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 14,
            category = QuoteCategory.DUC_HAI,
            textVi = "Đừng dùng ý chí để tranh cãi với dục niệm, hãy lập tức chuyển thân làm việc khác: đứng dậy, hít thở sâu, rời khỏi màn hình.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "Do not debate with temptation—redirect immediately: stand up, breathe deeply, and step away from the screen.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "莫与妄念纠缠，当即起身移步，深息静气，远离诱缘。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 15,
            category = QuoteCategory.DUC_HAI,
            textVi = "Biết lỗi mà lập tức sửa là dũng khí lớn; chớ vì một lần vấp ngã mà sinh tâm chán nản bỏ cuộc.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "Recognizing a slip and correcting it promptly is true courage; never let one stumble turn into despair or surrender.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "知过即改乃大勇，切忌因一时失足而自暴自弃。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 16,
            category = QuoteCategory.DUC_HAI,
            textVi = "Thân thể là thuyền chở ta qua biển đời; giữ thuyền lành lặn không rò rỉ mới mong cập bến bình an.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "The body is the vessel carrying you across life's ocean; keep it intact and free of leaks to reach the shore in peace.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "此身如渡海之舟，守其完固不漏，方能安抵彼岸。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 17,
            category = QuoteCategory.DUC_HAI,
            textVi = "Khi tâm còn trong sạch, một giấc ngủ cũng sâu, một bữa cơm cũng ngon, một ngày lao động cũng nhẹ nhàng.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "When the mind remains clean, sleep is deep, meals are nourishing, and a day of labor feels light.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "心境澄明之时，眠则深沉，食则甘美，劳作亦觉轻安。",
            sourceZh = "《欲海回狂》周安士"
        ),
        DisciplineQuote(
            id = 18,
            category = QuoteCategory.DUC_HAI,
            textVi = "Phòng dục như phòng giặc: chặt đứt nhân duyên từ ngoài cửa dễ hơn gấp trăm lần khi giặc đã vào trong nhà.",
            sourceVi = "Dục Hải Hồi Cuồng • Chu An Sĩ",
            textEn = "Guard against impulse like guarding a gate: cutting off triggers at the threshold is a hundred times easier than fighting them inside.",
            sourceEn = "Yuhai Huikuang • Zhou Anshi",
            textZh = "防欲如防寇，断缘于门外，易百倍于驱敌于室中。",
            sourceZh = "《欲海回狂》周安士"
        ),

        // ==================== HOÀNG ĐẾ NỘI KINH (10 câu) ====================
        DisciplineQuote(
            id = 19,
            category = QuoteCategory.NOI_KINH,
            textVi = "Điềm đạm hư vô, chân khí tòng chi; tinh thần nội thủ, bệnh an tòng lai — Lòng yên tĩnh ít ham muốn thì chân khí thuận hòa, tinh thần giữ bên trong thì bệnh từ đâu tới.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn (Thượng Cổ Thiên Chân Luận)",
            textEn = "When calm and free of restless craving, genuine qi flows smoothly; when spirit is guarded within, how can illness arise?",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "恬淡虚无，真气从之；精神内守，病安从来。",
            sourceZh = "《黄帝内经·素问·上古天真论》"
        ),
        DisciplineQuote(
            id = 20,
            category = QuoteCategory.NOI_KINH,
            textVi = "Phu tinh giả, thân chi bản dã — Tinh khí chính là gốc rễ nuôi dưỡng toàn thân; giữ được tinh thì thân mới vững bền.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn (Kim Quỹ Chân Ngôn Luận)",
            textEn = "Vital essence is the very foundation of the body; preserve the foundation and the whole frame stands firm.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "夫精者，身之本也。",
            sourceZh = "《黄帝内经·素问·金匮真言论》"
        ),
        DisciplineQuote(
            id = 21,
            category = QuoteCategory.NOI_KINH,
            textVi = "Dĩ dục kiệt kỳ tinh, dĩ hao tán kỳ chân — Đừng để dục vọng làm cạn kiệt tinh khí, đừng để buông thả làm tiêu tán chân nguyên.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn (Thượng Cổ Thiên Chân Luận)",
            textEn = "Do not exhaust your essence through indulgence, nor scatter your true vitality through carelessness.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "以欲竭其精，以耗散其真——古人所戒，今人当警。",
            sourceZh = "《黄帝内经·素问·上古天真论》"
        ),
        DisciplineQuote(
            id = 22,
            category = QuoteCategory.NOI_KINH,
            textVi = "Tích tinh toàn thần — Tích tụ tinh khí đầy đủ thì thần thái mới trọn vẹn, trí tuệ minh mẫn và tâm chí kiên định.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn",
            textEn = "Accumulate essence to keep the spirit whole—when vitality is full, clarity and resolve follow naturally.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "积精全神，寿敝天地，无有终时。",
            sourceZh = "《黄帝内经·素问·上古天真论》"
        ),
        DisciplineQuote(
            id = 23,
            category = QuoteCategory.NOI_KINH,
            textVi = "Thực ẩm hữu tiết, khởi cư hữu thường, bất vọng tác lao — Ăn uống điều độ, ngủ nghỉ có giờ giấc, không lao lực quá sức.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn",
            textEn = "Be moderate in diet, regular in waking and sleep, and avoid reckless exhaustion—thus body and spirit stay whole.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "食饮有节，起居有常，不妄作劳，故能形与神俱。",
            sourceZh = "《黄帝内经·素问·上古天真论》"
        ),
        DisciplineQuote(
            id = 24,
            category = QuoteCategory.NOI_KINH,
            textVi = "Chính khí tồn nội, tà bất khả can — Chính khí bên trong sung mãn thì mọi ngoại tà và tạp niệm đều không thể xâm phạm.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn",
            textEn = "When upright vitality abides within, harmful influences cannot intrude.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "正气存内，邪不可干。",
            sourceZh = "《黄帝内经·素问·刺法论》"
        ),
        DisciplineQuote(
            id = 25,
            category = QuoteCategory.NOI_KINH,
            textVi = "Chí nhàn nhi thiểu dục, tâm an nhi bất cụ — Ý chí ung dung ít ham muốn, lòng an định chẳng lo sợ, thân tuy lao nhọc mà khí không suy.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn",
            textEn = "With a tranquil will and few cravings, the heart rests free of fear; though the body works, vitality is not drained.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "志闲而少欲，心安而不惧，形劳而不倦。",
            sourceZh = "《黄帝内经·素问·上古天真论》"
        ),
        DisciplineQuote(
            id = 26,
            category = QuoteCategory.NOI_KINH,
            textVi = "Âm bình dương bí, tinh thần nãi trị — Âm tinh lắng dịu, dương khí bền chặt thì tinh thần tự nhiên điều hòa và vững vàng.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn (Sinh Khí Thông Thiên Luận)",
            textEn = "When yin is tranquil and yang is well-sealed, the spirit stays governed and balanced.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "阴平阳秘，精神乃治。",
            sourceZh = "《黄帝内经·素问·生气通天论》"
        ),
        DisciplineQuote(
            id = 27,
            category = QuoteCategory.NOI_KINH,
            textVi = "Thận chủ tàng tinh, chủ cốt sinh tủy, thông vu não — Giữ gìn thận tinh chính là nuôi dưỡng xương cốt khỏe mạnh và đầu óc minh mẫn.",
            sourceVi = "Hoàng Đế Nội Kinh • Linh Khu",
            textEn = "The kidneys store vital essence, nourish marrow, and fill the brain; protecting essence sustains both body strength and mental sharpness.",
            sourceEn = "Huangdi Neijing • Lingshu",
            textZh = "肾主藏精，生髓通脑；精足则髓满神清。",
            sourceZh = "《黄帝内经·灵枢》"
        ),
        DisciplineQuote(
            id = 28,
            category = QuoteCategory.NOI_KINH,
            textVi = "Thánh nhân bất trị dĩ bệnh trị vị bệnh — Bậc trí giả không đợi suy kiệt mới chữa, mà biết giữ gìn từ khi thân tâm còn khỏe mạnh.",
            sourceVi = "Hoàng Đế Nội Kinh • Tố Vấn (Tứ Khí Điều Thần Đại Luận)",
            textEn = "The wise do not wait for illness to treat it—they cultivate balance while body and mind are still well.",
            sourceEn = "Huangdi Neijing • Suwen",
            textZh = "圣人不治已病治未病，不治已乱治未乱。",
            sourceZh = "《黄帝内经·素问·四气调神大论》"
        ),

        // ==================== BỊ CẤP THIÊN KIM YẾU PHƯƠNG & CỔ NHÂN (10 câu) ====================
        DisciplineQuote(
            id = 29,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Phép dưỡng sinh cốt ở việc biết giữ gìn khi chưa tổn thương: ít suy nghĩ rối ren, ít dục vọng, ngủ đủ giấc, vận động điều hòa.",
            sourceVi = "Bị Cấp Thiên Kim Yếu Phương • Tôn Tư Mạc",
            textEn = "The art of nurturing life lies in restraint before depletion: quiet restless thoughts, curb desires, rest well, and move regularly.",
            sourceEn = "Beiji Qianjin Yaofang • Sun Simiao",
            textZh = "善养性者，则治未病之病；少思、少念、少欲、慎起居。",
            sourceZh = "《备急千金要方》孙思邈"
        ),
        DisciplineQuote(
            id = 30,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Thân thường muốn vận động nhẹ nhàng nhưng chớ để kiệt sức; tinh khí cần được giữ kín chứ không nên tiêu tán vô ích.",
            sourceVi = "Bị Cấp Thiên Kim Yếu Phương • Tôn Tư Mạc",
            textEn = "Keep the body gently active without exhausting it; preserve vital essence rather than squandering it heedlessly.",
            sourceEn = "Beiji Qianjin Yaofang • Sun Simiao",
            textZh = "养性之道，常欲小劳，但莫大疲；精气宜固，不可妄泄。",
            sourceZh = "《备急千金要方》孙思邈"
        ),
        DisciplineQuote(
            id = 31,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Dục vọng giống như ngọn đèn dầu: bớt hao dầu thì ánh sáng bền lâu, đốt phung phí thì sớm tắt lụi.",
            sourceVi = "Bị Cấp Thiên Kim Yếu Phương • Tôn Tư Mạc",
            textEn = "Vitality is like oil in a lamp: conserve it and the flame burns bright for decades; waste it and the light fades early.",
            sourceEn = "Beiji Qianjin Yaofang • Sun Simiao",
            textZh = "精如灯油，省之则明久，耗之则早熄。",
            sourceZh = "《备急千金要方》孙思邈"
        ),
        DisciplineQuote(
            id = 32,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Biết người là trí, biết mình là sáng; thắng người có sức, tự thắng mình mới thực sự mạnh mẽ.",
            sourceVi = "Đạo Đức Kinh • Lão Tử",
            textEn = "Knowing others is intelligence; knowing yourself is true wisdom. Mastering others takes strength; mastering yourself is true power.",
            sourceEn = "Tao Te Ching • Laozi",
            textZh = "知人者智，自知者明；胜人者有力，自胜者强。",
            sourceZh = "《道德经》老子"
        ),
        DisciplineQuote(
            id = 33,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Ngũ sắc khiến mắt mờ, ngũ âm khiến tai điếc; bậc thánh nhân giữ phần thực chất bên trong chứ không chạy theo hào nhoáng bên ngoài.",
            sourceVi = "Đạo Đức Kinh • Lão Tử",
            textEn = "Dazzling sights dull the eyes and excessive stimuli dull the senses; the wise nourish the inner core rather than chase fleeting stimulation.",
            sourceEn = "Tao Te Ching • Laozi",
            textZh = "五色令人目盲，五音令人耳聋；是以圣人为腹不为目。",
            sourceZh = "《道德经》老子"
        ),
        DisciplineQuote(
            id = 34,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Dưỡng tâm không gì hay bằng ít dục vọng — Lòng bớt tham cầu thì tâm trí tự nhiên sáng suốt và vững chãi.",
            sourceVi = "Mạnh Tử • Tận Tâm Hạ",
            textEn = "To nourish the heart, nothing surpasses having few desires—when cravings recede, clarity and steadiness remain.",
            sourceEn = "Mencius",
            textZh = "养心莫善于寡欲。",
            sourceZh = "《孟子·尽心下》"
        ),
        DisciplineQuote(
            id = 35,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Một ngày không tự kiểm điểm thì thói cũ dễ quay về; giữ nề nếp nhỏ mỗi ngày mới tạo nên bản lĩnh lớn.",
            sourceVi = "Tăng Quốc Phiên • Gia Thư",
            textEn = "Without daily self-reflection, old habits creep back; small, faithful daily disciplines forge unshakable character.",
            sourceEn = "Zeng Guofan • Family Letters",
            textZh = "日日自省，守拙持恒；小节既固，大志乃成。",
            sourceZh = "《曾国藩家书》"
        ),
        DisciplineQuote(
            id = 36,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Không nghe chuyện nhiễu loạn, không xem hình ảnh kích động, sớm ngủ đủ giấc sau ca làm — đó là phép giữ thân thiết thực nhất.",
            sourceVi = "Dưỡng Sinh Y Học Cổ Truyền",
            textEn = "Avoid agitating content, step away from stimulating feeds, and sleep soundly after your shift—the most practical way to preserve vitality.",
            sourceEn = "Traditional Wellness",
            textZh = "不听乱言，不观妄象，下班安眠，此即最切要之保身法。",
            sourceZh = "中医养生箴言"
        ),
        DisciplineQuote(
            id = 37,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Phá giặc trong núi dễ, phá giặc trong lòng khó; mỗi lần thắng được một cơn thôi thúc là một lần rèn thép cho ý chí.",
            sourceVi = "Vương Dương Minh",
            textEn = "Defeating bandits in the mountains is easy; defeating the bandit in the mind is hard. Every urge overcome tempers the will like steel.",
            sourceEn = "Wang Yangming",
            textZh = "破山中贼易，破心中贼难；每克一念，志如百炼。",
            sourceZh = "王阳明"
        ),
        DisciplineQuote(
            id = 38,
            category = QuoteCategory.DUONG_SINH,
            textVi = "Tĩnh năng sinh tuệ, định năng sinh lực — Khi thân tâm tĩnh tại, trí sáng và sức bền tự nhiên dồi dào.",
            sourceVi = "Cổ Nhân Dưỡng Sinh",
            textEn = "Stillness gives birth to wisdom; composure gives birth to strength. When body and mind settle, clarity and stamina abound.",
            sourceEn = "Classical Proverb",
            textZh = "静能生慧，定能生力；身心安顿，元气自充。",
            sourceZh = "古人养生格言"
        )
    )

    fun quoteOfTheDay(date: LocalDate = LocalDate.now()): DisciplineQuote {
        val index = Math.floorMod(date.toEpochDay(), quotes.size.toLong()).toInt()
        return quotes[index]
    }

    fun randomQuote(excludingId: Int? = null): DisciplineQuote {
        val pool = if (excludingId != null && quotes.size > 1) {
            quotes.filter { it.id != excludingId }
        } else {
            quotes
        }
        return pool.random()
    }

    fun byCategory(category: QuoteCategory?): List<DisciplineQuote> {
        return if (category == null) quotes else quotes.filter { it.category == category }
    }
}
