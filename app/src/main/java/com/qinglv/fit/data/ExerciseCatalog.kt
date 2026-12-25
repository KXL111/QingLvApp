package com.qinglv.fit.data

import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.ExerciseGuide
import com.qinglv.fit.data.model.MetricPreset
import com.qinglv.fit.data.model.SplitDay
import com.qinglv.fit.data.model.SplitPreset

object ExerciseCatalog {

    val metricPresets: List<MetricPreset> = listOf(
        MetricPreset(name = "腰围", unit = "cm", colorHex = 0xFFA3450B, lowerIsBetter = true),
        MetricPreset(name = "臀围", unit = "cm", colorHex = 0xFF7040B9, lowerIsBetter = true),
        MetricPreset(name = "胸围", unit = "cm", colorHex = 0xFF005D54, lowerIsBetter = false),
        MetricPreset(name = "骨骼肌", unit = "kg", colorHex = 0xFF006D59, lowerIsBetter = false),
        MetricPreset(name = "静息心率", unit = "bpm", colorHex = 0xFFB52E50, lowerIsBetter = true)
    )

    val metricColorPalette: List<Long> = listOf(
        0xFF165CB9, // Mineral Blue
        0xFF7040B9, // Slate Violet
        0xFF006D59, // Botanical Green
        0xFFA3450B, // Burnished Amber
        0xFFB52E50, // Editorial Crimson
        0xFF005D54  // Deep Teal
    )

    private val defaults: List<ExerciseGuide> = listOf(
        // ==================== 推日（胸 · 肩 · 三头） ====================
        ExerciseGuide(
            id = "dumbbell-floor-press",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.CHEST,
            nameZh = "地板哑铃卧推",
            nameEn = "Dumbbell Floor Press",
            targetMuscle = "胸大肌",
            postureTag = "地面仰卧",
            quickTip = "大臂轻触地面即停，保护肩关节同时强化推力。",
            steps = listOf(
                "仰卧在瑜伽垫或地面上，双膝屈曲，双脚踩稳地面。",
                "双手对握或正握哑铃举于胸前上方，沉肩收紧肩胛。",
                "缓慢屈肘下放，使上臂与躯干呈约 45°，直到肱三头肌轻触地面短暂停顿。",
                "胸肌发力垂直推起哑铃至双臂接近伸直，顶端不猛锁肘关节。"
            ),
            breathing = "下放时缓慢吸气，发力推起时呼气。",
            cautions = "避免手肘外展到 90°；下放时不要让肘部砸击地面。",
            primaryMuscles = listOf("chest"),
            secondaryMuscles = listOf("triceps", "deltoids"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "db-svend-press",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.CHEST,
            nameZh = "站姿哑铃夹胸推",
            nameEn = "Dumbbell Svend Press",
            targetMuscle = "胸肌中缝",
            postureTag = "站姿",
            quickTip = "双手用力对挤哑铃向前平推，持续感受胸肌内侧发力。",
            steps = listOf(
                "双脚与肩同宽站立，微屈膝收紧核心，保持上身挺直。",
                "双手掌心相对夹住哑铃贴于胸骨前，肩部自然下沉。",
                "维持向内挤压的力道，缓慢将哑铃水平向前推出至双臂接近伸直。",
                "在最远端顶峰收缩 1 秒，再有控制地收回胸前。"
            ),
            breathing = "推出时呼气，收回胸前时吸气。",
            cautions = "不要耸肩借力；全程保持向内夹紧的张力。",
            primaryMuscles = listOf("chest"),
            secondaryMuscles = listOf("deltoids"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "one-arm-dumbbell-shoulder-press",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.SHOULDERS,
            nameZh = "站姿单臂哑铃推举",
            nameEn = "One-Arm Shoulder Press",
            targetMuscle = "三角肌前中束",
            postureTag = "站姿",
            quickTip = "单侧推举同步激活核心抗侧屈稳定性，左右交替完成。",
            steps = listOf(
                "双脚与肩同宽站稳，臀部与腹部收紧，单手将哑铃举至肩侧。",
                "另一只手自然叉腰或轻展维持平衡，保持骨盆与肋骨中立。",
                "呼气沿略微靠前的轨道向上推举，直至大臂贴近耳侧。",
                "缓慢下放回肩侧，完成一侧后再换另一侧练习。"
            ),
            breathing = "向上推起时呼气，缓慢下放时吸气。",
            cautions = "避免向对侧大幅倾斜身体或过度塌腰借力。",
            primaryMuscles = listOf("deltoids"),
            secondaryMuscles = listOf("triceps", "abs"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "lateral-raise",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.SHOULDERS,
            nameZh = "站姿哑铃侧平举",
            nameEn = "Dumbbell Lateral Raise",
            targetMuscle = "三角肌中束",
            postureTag = "站姿",
            quickTip = "手肘微微前移并保持微屈，以肘带动向两侧画弧。",
            steps = listOf(
                "自然站立，双手各持轻至中等重量哑铃垂于身体两侧。",
                "微微沉肩，躯干可极轻微前倾约 10° 以更好贴合中束肌纤维。",
                "手肘微屈固定角度，将双臂向两侧抬起至与肩齐平。",
                "顶端停顿半秒，再慢速有控制地落回起始位置。"
            ),
            breathing = "抬起时呼气，控制下放时吸气。",
            cautions = "切勿耸肩或靠甩动惯性举起；手臂不用高于肩膀。",
            primaryMuscles = listOf("deltoids"),
            secondaryMuscles = listOf("trapezius"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "dumbbell-tricep-extension",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.TRICEPS,
            nameZh = "站姿颈后哑铃臂屈伸",
            nameEn = "Overhead Tricep Extension",
            targetMuscle = "肱三头肌",
            postureTag = "站姿",
            quickTip = "大臂贴近头部保持稳定，只通过肘关节屈伸完成发力。",
            steps = listOf(
                "双脚开立与肩同宽，核心收紧避免下背部反弓。",
                "双手高举哑铃过头顶，掌心相对，大臂垂直地面。",
                "固定大臂位置，缓慢屈肘将哑铃放至脑后，感受三头长头拉伸。",
                "发力伸直肘部将哑铃推回正上方，顶端轻轻挤紧后臂。"
            ),
            breathing = "下放至颈后时吸气，向上伸肘时呼气。",
            cautions = "若双臂同时举不稳定，可略减重量保证大臂不外扩。",
            primaryMuscles = listOf("triceps"),
            secondaryMuscles = listOf("deltoids"),
            preferBackView = true
        ),

        // ==================== 拉日（背 · 后束 · 二头） ====================
        ExerciseGuide(
            id = "bent-over-db-row",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BACK,
            nameZh = "俯身双臂哑铃划船",
            nameEn = "Bent-Over Dumbbell Row",
            targetMuscle = "背阔肌 / 中背",
            postureTag = "俯身站姿",
            quickTip = "保持脊柱中立平直，想象用手肘向后上方拉动。",
            steps = listOf(
                "双脚与肩同宽微屈膝，屈髋向后推臀，使上身前倾约 45°。",
                "背部始终挺直，双手持哑铃自然下垂于膝盖前方。",
                "启动背部发力，肘部贴近身体两侧向髋部方向拉起。",
                "顶端夹紧肩胛骨 1 秒，再缓慢下放至背阔肌充分延展。"
            ),
            breathing = "向上拉起时呼气，下放还原时吸气。",
            cautions = "全程严禁弓背弯腰，也不要抬头过度挤压颈椎。",
            primaryMuscles = listOf("upper-back"),
            secondaryMuscles = listOf("biceps", "deltoids", "lower-back"),
            preferBackView = true
        ),
        ExerciseGuide(
            id = "dumbbell-reverse-fly",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BACK,
            nameZh = "俯身哑铃反向飞鸟",
            nameEn = "Dumbbell Reverse Fly",
            targetMuscle = "三角肌后束",
            postureTag = "俯身站姿",
            quickTip = "选用偏轻重量，专注展开双肩与后束的细腻收缩。",
            steps = listOf(
                "屈髋俯身保持背部平直，双手对握轻哑铃自然垂于胸下。",
                "手肘保持微微弯曲且角度全程不变。",
                "后束与上背发力，将双臂呈弧线向身体两侧展开至接近水平。",
                "顶峰微停感受肩后侧酸胀，缓慢落回起始位。"
            ),
            breathing = "向两侧展开时呼气，收回时吸气。",
            cautions = "不要起身借力甩动，也不必刻意用力夹斜方肌耸肩。",
            primaryMuscles = listOf("deltoids", "upper-back"),
            secondaryMuscles = listOf("trapezius"),
            preferBackView = true
        ),
        ExerciseGuide(
            id = "db-shrug",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BACK,
            nameZh = "站姿哑铃耸肩",
            nameEn = "Dumbbell Shrug",
            targetMuscle = "上斜方肌",
            postureTag = "站姿",
            quickTip = "垂直向上提起双肩，顶端停留 1 秒后慢放，不要绕圈。",
            steps = listOf(
                "自然挺直站立，双手持哑铃垂于身体两侧，掌心朝向大腿。",
                "保持双臂伸直不屈肘，头部中立目视前方。",
                "斜方肌发力将双肩垂直向耳朵方向耸起。",
                "在最高点停顿 1 秒，随后缓慢下沉回起始位置。"
            ),
            breathing = "耸起时呼气，缓慢下放时吸气。",
            cautions = "避免前后绕肩转圈，减少肩关节不必要的磨损。",
            primaryMuscles = listOf("trapezius"),
            secondaryMuscles = listOf("forearm"),
            preferBackView = true
        ),
        ExerciseGuide(
            id = "bicep-curl",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BICEPS,
            nameZh = "站姿哑铃弯举",
            nameEn = "Dumbbell Bicep Curl",
            targetMuscle = "肱二头肌",
            postureTag = "站姿",
            quickTip = "大臂贴住身体两侧不要前甩，缓慢离心下放更高效。",
            steps = listOf(
                "双脚与肩同宽站立，双手持哑铃掌心朝前垂于体侧。",
                "收紧核心与肩胛，固定上臂贴近肋骨两侧。",
                "呼气屈肘将哑铃向上弯举至肩前高度，顶峰收缩二头肌。",
                "用约 2 秒速度缓慢下放至双臂接近自然伸直。"
            ),
            breathing = "弯举向上时呼气，下放还原时吸气。",
            cautions = "切忌后仰晃腰借力，若出现借力请适当降低重量。",
            primaryMuscles = listOf("biceps"),
            secondaryMuscles = listOf("forearm"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "hammer-curl",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BICEPS,
            nameZh = "站姿哑铃锤式弯举",
            nameEn = "Dumbbell Hammer Curl",
            targetMuscle = "肱肌 / 前臂",
            postureTag = "站姿",
            quickTip = "保持掌心全程相对如握锤，有效增加手臂立体围度。",
            steps = listOf(
                "自然站立，双手对握哑铃（掌心始终相对）垂于体侧。",
                "保持手腕中立挺直、大臂紧贴躯干两侧。",
                "屈肘将哑铃垂直向上抬至肩前，挤压肱肌与前臂。",
                "控制速度缓慢放回原位，可双臂同步或左右交替完成。"
            ),
            breathing = "抬起时呼气，下放时吸气。",
            cautions = "避免抬举时手腕内扣或外翻，保持稳定握持。",
            primaryMuscles = listOf("biceps", "forearm"),
            secondaryMuscles = emptyList(),
            preferBackView = false
        ),

        // ==================== 腿日（股四 · 臀 · 腘绳 · 小腿） ====================
        ExerciseGuide(
            id = "db-goblet-squat",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "哑铃高脚杯深蹲",
            nameEn = "Dumbbell Goblet Squat",
            targetMuscle = "股四头肌 / 臀部",
            postureTag = "站姿",
            quickTip = "哑铃贴近胸口有助于挺直躯干，是无架练腿的黄金动作。",
            steps = listOf(
                "双脚略宽于肩，脚尖自然外展约 15°–30°。",
                "双手竖向托住一只哑铃上端贴于胸前，手肘朝下微收。",
                "吸气屈髋屈膝下蹲，膝盖顺着脚尖方向外展，保持脚掌稳贴地面。",
                "蹲至大腿与地面平行或略低，脚后跟发力蹬地站起。"
            ),
            breathing = "下蹲过程吸气并稳住核心，蹬地站起时呼气。",
            cautions = "避免膝盖内扣或脚跟离地；脊柱全程保持中立挺拔。",
            primaryMuscles = listOf("quadriceps"),
            secondaryMuscles = listOf("gluteal", "abs"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "dumbbell-romanian-deadlift",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "哑铃罗马尼亚硬拉",
            nameEn = "Romanian Deadlift",
            targetMuscle = "腘绳肌 / 臀大肌",
            postureTag = "站姿",
            quickTip = "核心是「臀部水平向后推」，哑铃始终贴着腿前滑动。",
            steps = listOf(
                "双脚与髋同宽站立，双手持哑铃置于大腿前侧，挺胸收腹。",
                "保持膝盖微微弯曲且角度基本固定，有控制地向后推臀俯身。",
                "让哑铃紧贴腿部向下滑至小腿中段，感受大腿后侧明显拉伸。",
                "臀部收紧向前顶髋带动起身，站直即可不必过度后仰。"
            ),
            breathing = "屈髋下放时吸气，臀腿发力起身时呼气。",
            cautions = "下放深度以背部不弯曲为准，切勿用下腰代偿硬拉。",
            primaryMuscles = listOf("hamstring", "gluteal"),
            secondaryMuscles = listOf("lower-back"),
            preferBackView = true
        ),
        ExerciseGuide(
            id = "db-lunge",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "哑铃箭步蹲",
            nameEn = "Dumbbell Lunge",
            targetMuscle = "臀腿单侧",
            postureTag = "站姿",
            quickTip = "双脚保持约髋宽的横向轨道，重心垂直下沉更稳不晃。",
            steps = listOf(
                "挺直站立，双手各持哑铃垂于身体两侧。",
                "一脚向前迈出一步，脚掌稳踏后身体垂直向下蹲。",
                "下蹲至前膝与后膝均接近 90°，前膝对齐脚尖、后膝轻近地面。",
                "前脚脚跟发力推地收回起始位，左右交替或单侧依次完成。"
            ),
            breathing = "迈步下蹲时吸气，发力推起还原时呼气。",
            cautions = "跨步不要踩在一条直线上，避免骨盆左右歪斜晃动。",
            primaryMuscles = listOf("quadriceps", "gluteal"),
            secondaryMuscles = listOf("hamstring"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "db-sumo-squat",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "哑铃相扑深蹲",
            nameEn = "Dumbbell Sumo Squat",
            targetMuscle = "内收肌 / 臀大肌",
            postureTag = "宽距站姿",
            quickTip = "宽站距配合脚尖外展，重点刺激大腿内侧与臀部。",
            steps = listOf(
                "双脚明显宽于肩站立，脚尖向外展约 35°–45°。",
                "双手竖向握持一只哑铃垂于身体正中前方。",
                "保持上身挺直，垂直向下蹲，膝盖积极朝脚尖方向打开。",
                "蹲至大腿接近平行后，双脚外侧发力蹬地起身夹臀。"
            ),
            breathing = "缓慢下蹲时吸气，起身时呼气。",
            cautions = "避免弯腰弓背导致重心前扑；不要让膝盖向内塌陷。",
            primaryMuscles = listOf("adductors", "quadriceps"),
            secondaryMuscles = listOf("gluteal"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "dumbbell-calf-raise",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "站姿哑铃提踵",
            nameEn = "Dumbbell Calf Raise",
            targetMuscle = "小腿肌群",
            postureTag = "站姿",
            quickTip = "顶峰尽量踮高并停留 1 秒，缓慢落下感受充分牵伸。",
            steps = listOf(
                "双脚与髋同宽自然站立，双手各持哑铃垂于身体两侧。",
                "收紧核心稳定躯干，双膝保持微直不锁死。",
                "前脚掌发力将脚跟尽可能高地提起，顶峰收缩小腿 1 秒。",
                "缓慢有控制地放回地面，切忌自由落体式弹震。"
            ),
            breathing = "提踵向上时呼气，控制落下时吸气。",
            cautions = "尽量保持脚踝中立不向外翻，动作节奏宜慢不宜快。",
            primaryMuscles = listOf("calves"),
            secondaryMuscles = emptyList(),
            preferBackView = true
        )
    )

    private val extras: List<ExerciseGuide> = listOf(
        // ==================== 推日扩展（+3） ====================
        ExerciseGuide(
            id = "diamond-push-up",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.TRICEPS,
            nameZh = "钻石俯卧撑",
            nameEn = "Diamond Push-Up",
            targetMuscle = "肱三头肌 / 内侧胸肌",
            postureTag = "自重俯撑",
            quickTip = "双手拇指与食指轻扣成菱形置于胸下，手肘贴紧躯干慢下快起。",
            steps = listOf(
                "俯卧撑高平板姿势撑地，双手在胸骨正下方靠近，拇指与食指相触呈菱形。",
                "双脚并拢或略宽保持稳定，收紧腹部与臀部使身体呈一条直线。",
                "吸气缓慢屈肘下放，手肘贴近身体两侧向后收，直到胸口接近手背。",
                "呼气发力推起至双臂接近伸直，顶端感受三头肌与胸肌内侧收缩。"
            ),
            breathing = "缓慢屈肘下放时吸气，推起回到高位时呼气。",
            cautions = "若腕关节压力大，可将双手略微打开或垫在俯卧撑支架上。",
            primaryMuscles = listOf("triceps", "chest"),
            secondaryMuscles = listOf("deltoids", "abs"),
            preferBackView = false,
            bodyweight = true
        ),
        ExerciseGuide(
            id = "dumbbell-floor-fly",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.CHEST,
            nameZh = "地板哑铃飞鸟",
            nameEn = "Dumbbell Floor Fly",
            targetMuscle = "胸大肌",
            postureTag = "地面仰卧",
            quickTip = "手肘保持微屈角度固定，大臂轻触地面即停，专注胸肌向内合拢。",
            steps = listOf(
                "仰卧在瑜伽垫上，双膝屈曲双脚踩实，双手对握哑铃举于胸前上方。",
                "沉肩收紧肩胛骨，手肘微屈并锁定角度。",
                "吸气沿宽弧线缓慢向两侧打开双臂，直到上臂后侧轻触地面。",
                "呼气用胸肌内收的力道将哑铃画弧带回胸前正上方。"
            ),
            breathing = "双臂向两侧打开时吸气，合拢回胸前时呼气。",
            cautions = "勿使用过重哑铃导致手肘伸直或过度牵拉肩前囊。",
            primaryMuscles = listOf("chest"),
            secondaryMuscles = listOf("deltoids"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "arnold-press",
            splitDay = SplitDay.PUSH,
            bodyPart = BodyPart.SHOULDERS,
            nameZh = "站姿阿诺德推举",
            nameEn = "Standing Arnold Press",
            targetMuscle = "三角肌前中束",
            postureTag = "站姿",
            quickTip = "从掌心朝内旋转推举至掌心朝前，一次行程同时刺激肩前与中束。",
            steps = listOf(
                "双脚与肩同宽站稳，核心与臀部收紧，双手持哑铃置于下巴前，掌心朝向自己。",
                "呼气向两侧展开双肘并顺势旋转手腕，将哑铃垂直向上推举。",
                "接近最高点时掌心完全朝前，大臂靠近耳侧但不要猛锁肘关节。",
                "吸气沿着原轨迹边旋转回掌心朝内边缓慢下放至胸肩前。"
            ),
            breathing = "旋转向上推起时呼气，控制下放转回时吸气。",
            cautions = "相比普通推举宜选用稍轻重量，全程避免塌腰后仰借力。",
            primaryMuscles = listOf("deltoids"),
            secondaryMuscles = listOf("triceps", "trapezius"),
            preferBackView = false
        ),

        // ==================== 拉日扩展（+3） ====================
        ExerciseGuide(
            id = "one-arm-dumbbell-row",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BACK,
            nameZh = "单臂俯身哑铃划船",
            nameEn = "One-Arm Dumbbell Row",
            targetMuscle = "背阔肌 / 中背",
            postureTag = "单侧俯身",
            quickTip = "非发力手轻扶前腿稳定躯干，把哑铃拉向同侧髋部而非肩膀。",
            steps = listOf(
                "双脚前后弓步站稳，上身前倾约 45° 保持背部平直，非发力手撑在前大腿上。",
                "另一只手持哑铃自然垂直下垂，肩胛骨放松微向下延展。",
                "背部发力带动肘部贴近身体向髋部后上方拉起，顶端停顿 1 秒。",
                "缓慢有控制地放回垂直位，完成目标次数后换另一侧练习。"
            ),
            breathing = "拉起哑铃时呼气，缓慢下放还原时吸气。",
            cautions = "避免大幅旋转躯干借力，也不要低头弓背。",
            primaryMuscles = listOf("upper-back"),
            secondaryMuscles = listOf("biceps", "deltoids", "lower-back"),
            preferBackView = true
        ),
        ExerciseGuide(
            id = "superman-hold",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BACK,
            nameZh = "俯卧超人挺身",
            nameEn = "Superman Hold",
            targetMuscle = "竖脊肌 / 臀部",
            postureTag = "自重俯卧",
            quickTip = "轻抬胸口与双腿离地即可，保持颈部中立目视地面不仰头。",
            steps = listOf(
                "俯卧在瑜伽垫上，双臂向前伸直贴近耳侧，双腿自然并拢伸直。",
                "颈部保持中立位置，视线轻落于垫面正下方。",
                "呼气同时收缩下背与臀部，将胸口、双臂及双腿轻柔抬离地面。",
                "顶端保持稳定 1–2 秒，吸气缓慢放回垫面放松。"
            ),
            breathing = "抬起发力时呼气，缓慢放回地面时吸气。",
            cautions = "不要追求过大反弓幅度，腰部有刺痛感时立即减小抬起高度。",
            primaryMuscles = listOf("lower-back", "gluteal"),
            secondaryMuscles = listOf("upper-back", "hamstring"),
            preferBackView = true,
            bodyweight = true
        ),
        ExerciseGuide(
            id = "concentration-curl",
            splitDay = SplitDay.PULL,
            bodyPart = BodyPart.BICEPS,
            nameZh = "坐姿哑铃集中弯举",
            nameEn = "Concentration Curl",
            targetMuscle = "肱二头肌",
            postureTag = "坐姿单侧",
            quickTip = "肘后侧抵稳大腿内侧减少借力，顶峰刻意挤压二头肌肌峰 1 秒。",
            steps = listOf(
                "坐在平凳或稳固座椅边缘，双脚宽开踩稳地面，身体微微前倾。",
                "非发力手轻撑在对侧膝上稳定躯干，发力手肘后侧抵住同侧大腿内侧，手持哑铃垂直下垂。",
                "保持上臂固定不动，呼气屈肘将哑铃向上弯举至肩前高度。",
                "顶峰收缩 1 秒后缓慢下放至手臂接近伸直，完成一侧再换边。"
            ),
            breathing = "向上弯举时呼气，缓慢下放时吸气。",
            cautions = "切忌晃动肩膀或借助躯干后仰的惯性甩起重量。",
            primaryMuscles = listOf("biceps"),
            secondaryMuscles = listOf("forearm"),
            preferBackView = false
        ),

        // ==================== 腿日扩展（+3） ====================
        ExerciseGuide(
            id = "bulgarian-split-squat",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "后脚抬高分腿蹲",
            nameEn = "Bulgarian Split Squat",
            targetMuscle = "股四头肌 / 臀大肌",
            postureTag = "单侧站姿",
            quickTip = "后脚仅轻搭于矮凳或沙发沿平衡，重心稳稳落在前脚全掌。",
            steps = listOf(
                "背对矮凳或稳固台阶站立，将一侧脚背轻搭在后方支撑面上，双手持哑铃垂于体侧。",
                "前脚向前调整至合适步距，收紧核心保持上身挺拔或微前倾。",
                "吸气屈膝垂直向下蹲，直至前大腿接近平行地面、后膝轻近地面。",
                "前脚全掌发力蹬地站起还原，单侧完成后再切换另一条腿。"
            ),
            breathing = "下蹲过程吸气，蹬地站起时呼气。",
            cautions = "避免前脚离凳太近导致脚跟抬起或膝盖过度前冲。",
            primaryMuscles = listOf("quadriceps", "gluteal"),
            secondaryMuscles = listOf("hamstring"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "reverse-lunge",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "哑铃后撤箭步蹲",
            nameEn = "Dumbbell Reverse Lunge",
            targetMuscle = "臀部 / 股四头肌",
            postureTag = "站姿",
            quickTip = "向后迈步对膝关节更友好，更容易找到臀部与前脚跟的发力感。",
            steps = listOf(
                "自然挺直站立，双手各持哑铃垂于身体两侧，双脚与髋同宽。",
                "吸气将一脚向后稳稳迈出，前脚保持全掌贴地并垂直向下沉胯。",
                "下蹲至双膝均接近 90°，前小腿近似垂直，后膝轻近地面。",
                "前脚脚跟发力推动身体向前上方站起并收回后脚，交替完成。"
            ),
            breathing = "向后撤步下蹲时吸气，前腿发力站回时呼气。",
            cautions = "两脚横向保持约髋宽轨道，避免前后踩在一条直线上晃动。",
            primaryMuscles = listOf("gluteal", "quadriceps"),
            secondaryMuscles = listOf("hamstring"),
            preferBackView = false
        ),
        ExerciseGuide(
            id = "wall-sit",
            splitDay = SplitDay.LEGS,
            bodyPart = BodyPart.LEGS,
            nameZh = "靠墙静蹲",
            nameEn = "Wall Sit",
            targetMuscle = "股四头肌",
            postureTag = "自重靠墙",
            quickTip = "背部与后腰贴稳墙面，膝盖正对脚尖不内扣，以稳定秒数循序渐进。",
            steps = listOf(
                "背对平整墙面站立，双脚与肩同宽并向前迈出约一小腿长度。",
                "整个背部与臀部贴紧墙面，缓慢向下滑动至大腿与地面平行。",
                "调整脚的位置使小腿基本垂直地面、膝关节呈约 90° 角。",
                "双手轻放于身侧或轻搭大腿上，保持均匀呼吸稳定坚持。"
            ),
            breathing = "全程保持平稳深呼吸，切勿憋气。",
            cautions = "不要用手按压大腿借力；若膝盖前侧不适可略微抬高蹲位。",
            primaryMuscles = listOf("quadriceps"),
            secondaryMuscles = listOf("gluteal", "calves"),
            preferBackView = false,
            bodyweight = true,
            countSeconds = true
        )
    )

    val exercises = defaults + homeAlternatives.values + extras

    val defaultSplitPlan: Map<SplitDay, Set<BodyPart>> = mapOf(
        SplitDay.PUSH to setOf(BodyPart.CHEST, BodyPart.SHOULDERS, BodyPart.TRICEPS),
        SplitDay.PULL to setOf(BodyPart.BACK, BodyPart.BICEPS),
        SplitDay.LEGS to setOf(BodyPart.LEGS)
    )

    val splitPresets: List<SplitPreset> = listOf(
        SplitPreset("ppl", "推拉腿", defaultSplitPlan),
        SplitPreset(
            "arnold",
            "胸背·肩臂·腿",
            mapOf(
                SplitDay.PUSH to setOf(BodyPart.CHEST, BodyPart.BACK),
                SplitDay.PULL to setOf(BodyPart.SHOULDERS, BodyPart.BICEPS, BodyPart.TRICEPS),
                SplitDay.LEGS to setOf(BodyPart.LEGS)
            )
        ),
        SplitPreset(
            "classic",
            "胸三·背二·腿肩",
            mapOf(
                SplitDay.PUSH to setOf(BodyPart.CHEST, BodyPart.TRICEPS),
                SplitDay.PULL to setOf(BodyPart.BACK, BodyPart.BICEPS),
                SplitDay.LEGS to setOf(BodyPart.LEGS, BodyPart.SHOULDERS)
            )
        )
    )

    fun isValidSplitPlan(plan: Map<SplitDay, Set<BodyPart>>): Boolean {
        if (SplitDay.entries.any { plan[it].isNullOrEmpty() }) return false
        val allAssigned = SplitDay.entries.flatMap { plan[it].orEmpty() }
        return allAssigned.size == BodyPart.entries.size && allAssigned.toSet() == BodyPart.entries.toSet()
    }

    fun isDefaultSplitPlan(plan: Map<SplitDay, Set<BodyPart>>): Boolean =
        SplitDay.entries.all { plan[it] == defaultSplitPlan[it] }

    fun partsFor(
        day: SplitDay,
        splitPlan: Map<SplitDay, Set<BodyPart>> = defaultSplitPlan
    ): List<BodyPart> {
        val assigned = splitPlan[day] ?: defaultSplitPlan.getValue(day)
        return BodyPart.entries.filter { it in assigned }
    }

    fun exerciseCountForPart(part: BodyPart): Int =
        defaults.count { it.bodyPart == part } + extras.count { it.bodyPart == part }

    fun dayTitle(
        day: SplitDay,
        splitPlan: Map<SplitDay, Set<BodyPart>> = defaultSplitPlan
    ): String = if (isDefaultSplitPlan(splitPlan)) {
        day.shortTitle
    } else {
        when (day) {
            SplitDay.PUSH -> "分化一"
            SplitDay.PULL -> "分化二"
            SplitDay.LEGS -> "分化三"
        }
    }

    fun daySubtitle(
        day: SplitDay,
        splitPlan: Map<SplitDay, Set<BodyPart>> = defaultSplitPlan
    ): String = if (isDefaultSplitPlan(splitPlan)) {
        when (day) {
            SplitDay.PUSH -> "胸肩三头"
            SplitDay.PULL -> "背二头"
            SplitDay.LEGS -> "臀腿"
        }
    } else {
        partsFor(day, splitPlan).joinToString("·") { it.label }
    }

    fun bannerTitle(
        day: SplitDay,
        splitPlan: Map<SplitDay, Set<BodyPart>> = defaultSplitPlan
    ): String = if (isDefaultSplitPlan(splitPlan)) {
        "${day.shortTitle}训练"
    } else {
        "${dayTitle(day, splitPlan)} · ${daySubtitle(day, splitPlan)}"
    }

    fun pairs(
        day: SplitDay,
        splitPlan: Map<SplitDay, Set<BodyPart>> = defaultSplitPlan
    ): List<Pair<ExerciseGuide, ExerciseGuide>> =
        partsFor(day, splitPlan).flatMap { part ->
            defaults.filter { it.bodyPart == part }.map { base ->
                base to homeAlternatives.getValue(base.id)
            }
        }

    // 既有完成记录优先于偏好，换动作不重写今天已做过的训练。
    fun exercisesFor(
        day: SplitDay,
        choices: Set<String> = emptySet(),
        completed: Set<String> = emptySet(),
        splitPlan: Map<SplitDay, Set<BodyPart>> = defaultSplitPlan
    ): List<ExerciseGuide> =
        partsFor(day, splitPlan).flatMap { part ->
            val partPairs = defaults
                .filter { it.bodyPart == part }
                .map { base -> base to homeAlternatives.getValue(base.id) }
            val resolved = partPairs.map { (base, alternative) ->
                when {
                    base.id in completed -> base
                    alternative.id in completed -> alternative
                    alternative.id in choices -> alternative
                    else -> base
                }
            }
            resolved + extras.filter { it.bodyPart == part }
        }
}
