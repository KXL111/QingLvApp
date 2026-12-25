package com.qinglv.fit.data

import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.ExerciseGuide
import com.qinglv.fit.data.model.SplitDay

// 动作名称和部位参考 openGym catalogue/browse，插图来自 RepDB 免费版。
internal val homeAlternatives = mapOf(
    // openGym 0662
    "dumbbell-floor-press" to ExerciseGuide(
        id = "push-up", splitDay = SplitDay.PUSH, bodyPart = BodyPart.CHEST,
        nameZh = "标准俯卧撑", nameEn = "push up",
        targetMuscle = "胸大肌", postureTag = "徒手",
        quickTip = "弯肘让胸部下降，肘部斜向后。",
        steps = listOf("双手略宽于肩，脚尖撑地，躯干保持一条直线。", "弯肘让胸部下降，肘部斜向后。", "用手掌推地，胸和髋一起回到起点。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "避免塌腰，难以控制时可改为跪姿。",
        primaryMuscles = listOf("chest"),
        secondaryMuscles = listOf("triceps", "deltoids"),
        preferBackView = false, bodyweight = true
    ),
    // openGym 1182
    "db-svend-press" to ExerciseGuide(
        id = "knee-push-ups", splitDay = SplitDay.PUSH, bodyPart = BodyPart.CHEST,
        nameZh = "跪姿俯卧撑", nameEn = "knee push ups",
        targetMuscle = "胸大肌", postureTag = "徒手",
        quickTip = "肩、髋、膝保持一线，缓慢屈肘下放。",
        steps = listOf("双膝着地，手掌撑在肩外侧。", "肩、髋、膝保持一线，缓慢屈肘下放。", "推地还原，保持腹部收紧。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "膝盖下可垫软垫，不要只低头。",
        primaryMuscles = listOf("chest"),
        secondaryMuscles = listOf("triceps", "deltoids"),
        preferBackView = false, bodyweight = true
    ),
    // openGym 0310
    "one-arm-dumbbell-shoulder-press" to ExerciseGuide(
        id = "dumbbell-front-raise", splitDay = SplitDay.PUSH, bodyPart = BodyPart.SHOULDERS,
        nameZh = "哑铃前平举", nameEn = "dumbbell front raise",
        targetMuscle = "三角肌前束", postureTag = "双哑铃",
        quickTip = "沿身体前方抬起哑铃至肩高以内。",
        steps = listOf("站稳，哑铃置于大腿前，肘部稍弯。", "沿身体前方抬起哑铃至肩高以内。", "停稳后沿原路缓慢放下。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "用轻重量，不后仰借力。",
        primaryMuscles = listOf("deltoids"),
        secondaryMuscles = listOf(),
        preferBackView = false
    ),
    // openGym 4967
    "lateral-raise" to ExerciseGuide(
        id = "bodyweight-lateral-raise", splitDay = SplitDay.PUSH, bodyPart = BodyPart.SHOULDERS,
        nameZh = "徒手侧平举", nameEn = "bodyweight lateral raise",
        targetMuscle = "三角肌中束", postureTag = "徒手",
        quickTip = "肘部微弯，双臂向两侧抬至肩高以内。",
        steps = listOf("站直，肩膀放松，双臂自然垂下。", "肘部微弯，双臂向两侧抬至肩高以内。", "停顿后缓慢收回，保持躯干平稳。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "不耸肩，不甩手，适合减轻负荷。",
        primaryMuscles = listOf("deltoids"),
        secondaryMuscles = listOf(),
        preferBackView = false, bodyweight = true
    ),
    // openGym 0333
    "dumbbell-tricep-extension" to ExerciseGuide(
        id = "tricep-kickback", splitDay = SplitDay.PUSH, bodyPart = BodyPart.TRICEPS,
        nameZh = "俯身哑铃臂屈伸", nameEn = "tricep kickback",
        targetMuscle = "肱三头肌", postureTag = "双哑铃",
        quickTip = "保持上臂不动，向后伸肘。",
        steps = listOf("屈髋俯身，双肘靠近身体，上臂贴近躯干。", "保持上臂不动，向后伸肘。", "控制前臂回到肘部下方。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "避免摆动上臂或猛锁肘。",
        primaryMuscles = listOf("triceps"),
        secondaryMuscles = listOf(),
        preferBackView = true
    ),
    // openGym 2980
    "bent-over-db-row" to ExerciseGuide(
        id = "renegade-row", splitDay = SplitDay.PULL, bodyPart = BodyPart.BACK,
        nameZh = "平板支撑哑铃划船", nameEn = "renegade row",
        targetMuscle = "背阔肌 / 中背", postureTag = "防滚哑铃",
        quickTip = "仅用不会滚动的平底哑铃，支撑不稳时换回俯身划船。",
        steps = listOf("用两只平底防滚哑铃支撑，脚分开，身体呈平板。", "一手稳住，另一侧屈肘把哑铃拉向腰侧。", "缓慢放稳，左右交替。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "哑铃会滚动或支撑不稳时不要做此动作。",
        primaryMuscles = listOf("upper-back"),
        secondaryMuscles = listOf("abs", "biceps"),
        preferBackView = true
    ),
    // openGym 5665
    "dumbbell-reverse-fly" to ExerciseGuide(
        id = "dumbbell-face-pull", splitDay = SplitDay.PULL, bodyPart = BodyPart.BACK,
        nameZh = "俯身哑铃高肘划船", nameEn = "dumbbell face pull",
        targetMuscle = "三角肌后束 / 上背", postureTag = "双哑铃",
        quickTip = "屈肘向两侧提起，哑铃靠近上胸两侧。",
        steps = listOf("双膝微屈，髋部后移，背部平直，双臂下垂。", "屈肘向两侧提起，哑铃靠近上胸两侧。", "控制下落，回到双臂自然下垂的位置。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "用轻重量，避免耸肩和抬头。",
        primaryMuscles = listOf("deltoids", "upper-back"),
        secondaryMuscles = listOf("trapezius"),
        preferBackView = true
    ),
    // openGym 2917
    "db-shrug" to ExerciseGuide(
        id = "dumbbell-farmers-walk", splitDay = SplitDay.PULL, bodyPart = BodyPart.BACK,
        nameZh = "哑铃农夫行走", nameEn = "dumbbell farmers walk",
        targetMuscle = "上斜方肌 / 握力", postureTag = "双哑铃",
        quickTip = "挺直身体，肩膀保持平稳，在空地上小步行走。",
        steps = listOf("双手各提一只哑铃，手臂自然下垂。", "挺直身体，肩膀保持平稳，在空地上小步行走。", "每落一步计一步，停稳后屈髋屈膝放下哑铃。"),
        breathing = "保持自然呼吸，不要憋气。", cautions = "提前清空路线，转弯放慢，不摇晃身体。",
        primaryMuscles = listOf("trapezius", "forearm"),
        secondaryMuscles = listOf("abs"),
        preferBackView = true, countSteps = true
    ),
    // openGym 0439
    "bicep-curl" to ExerciseGuide(
        id = "zottman-curl", splitDay = SplitDay.PULL, bodyPart = BodyPart.BICEPS,
        nameZh = "哑铃佐特曼弯举", nameEn = "zottman curl",
        targetMuscle = "肱二头肌 / 前臂", postureTag = "双哑铃",
        quickTip = "掌心向上弯举，在上方缓慢转成掌心向下。",
        steps = listOf("双手持哑铃，掌心朝前，上臂靠近身体。", "掌心向上弯举，在上方缓慢转成掌心向下。", "保持掌心向下慢慢放回，再转回起始握法。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "使用能控制下放的重量，手腕保持中立。",
        primaryMuscles = listOf("biceps", "forearm"),
        secondaryMuscles = listOf(),
        preferBackView = false
    ),
    // openGym 0298
    "hammer-curl" to ExerciseGuide(
        id = "cross-body-hammer-curl", splitDay = SplitDay.PULL, bodyPart = BodyPart.BICEPS,
        nameZh = "交叉锤式弯举", nameEn = "cross body hammer curl",
        targetMuscle = "肱肌 / 前臂", postureTag = "双哑铃",
        quickTip = "拇指朝上，一手向对侧胸前弯举。",
        steps = listOf("站稳，双手持铃于身体两侧，掌心相对。", "拇指朝上，一手向对侧胸前弯举。", "控制放回，再换另一手。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "避免转动躯干借力。",
        primaryMuscles = listOf("biceps", "forearm"),
        secondaryMuscles = listOf(),
        preferBackView = false
    ),
    // openGym 0413
    "db-goblet-squat" to ExerciseGuide(
        id = "db-squat", splitDay = SplitDay.LEGS, bodyPart = BodyPart.LEGS,
        nameZh = "双哑铃体侧深蹲", nameEn = "db squat",
        targetMuscle = "股四头肌 / 臀部", postureTag = "双哑铃",
        quickTip = "屈髋屈膝下蹲，膝盖朝脚尖方向移动。",
        steps = listOf("双脚自然分开，手持哑铃垂在腿两侧。", "屈髋屈膝下蹲，膝盖朝脚尖方向移动。", "脚掌踩稳，髋膝一起伸直站起。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "只蹲至能保持平衡和背部中立的位置。",
        primaryMuscles = listOf("quadriceps", "gluteal"),
        secondaryMuscles = listOf("abs"),
        preferBackView = false
    ),
    // openGym 2471
    "dumbbell-romanian-deadlift" to ExerciseGuide(
        id = "glute-bridge", splitDay = SplitDay.LEGS, bodyPart = BodyPart.LEGS,
        nameZh = "仰卧臀桥", nameEn = "glute bridge",
        targetMuscle = "臀大肌 / 腘绳肌", postureTag = "徒手",
        quickTip = "脚掌压地，抬髋至肩、髋、膝大致成线。",
        steps = listOf("仰卧屈膝，双脚平放在地面，手臂贴地。", "脚掌压地，抬髋至肩、髋、膝大致成线。", "停顿后缓慢将臀部放回地面。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "不要用腰部过度后弯来增加高度。",
        primaryMuscles = listOf("gluteal", "hamstring"),
        secondaryMuscles = listOf(),
        preferBackView = true, bodyweight = true
    ),
    // openGym 2960
    "db-lunge" to ExerciseGuide(
        id = "dumbbell-split-squat", splitDay = SplitDay.LEGS, bodyPart = BodyPart.LEGS,
        nameZh = "哑铃原地分腿蹲", nameEn = "dumbbell split squat",
        targetMuscle = "臀腿单侧", postureTag = "双哑铃",
        quickTip = "双脚位置固定，屈膝垂直下蹲。",
        steps = listOf("两脚前后分开，左右留出宽度，双手持铃。", "双脚位置固定，屈膝垂直下蹲。", "前脚踩稳起身，一侧做完再换边。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "保持前脚跟着地，后膝不要撞地。",
        primaryMuscles = listOf("quadriceps", "gluteal"),
        secondaryMuscles = listOf("hamstring"),
        preferBackView = false
    ),
    // openGym 2972
    "db-sumo-squat" to ExerciseGuide(
        id = "side-lunge", splitDay = SplitDay.LEGS, bodyPart = BodyPart.LEGS,
        nameZh = "徒手侧弓步", nameEn = "side lunge",
        targetMuscle = "内收肌 / 臀部", postureTag = "徒手",
        quickTip = "髋向后坐，迈出侧屈膝，另一腿自然伸展。",
        steps = listOf("站稳，双手在胸前，向侧方迈出一步。", "髋向后坐，迈出侧屈膝，另一腿自然伸展。", "迈出侧蹬地回到中间，再换方向。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "脚掌贴地，先用小步幅。",
        primaryMuscles = listOf("adductors", "gluteal"),
        secondaryMuscles = listOf("quadriceps"),
        preferBackView = false, bodyweight = true
    ),
    // openGym 3018
    "dumbbell-calf-raise" to ExerciseGuide(
        id = "bodyweight-calf-raise", splitDay = SplitDay.LEGS, bodyPart = BodyPart.LEGS,
        nameZh = "徒手站姿提踵", nameEn = "bodyweight calf raise",
        targetMuscle = "小腿肌群", postureTag = "徒手",
        quickTip = "前脚掌压地，双脚跟平稳抬起。",
        steps = listOf("双脚与髋同宽站立，可轻扶墙面。", "前脚掌压地，双脚跟平稳抬起。", "稍停后慢慢落地。"),
        breathing = "发力时呼气，回程时吸气。", cautions = "保持脚踝正直，避免弹跳。",
        primaryMuscles = listOf("calves"),
        secondaryMuscles = listOf(),
        preferBackView = true, bodyweight = true
    )
)
