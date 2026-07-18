package com.example.mathduel.logic

import java.util.Random
import kotlin.math.max
import kotlin.math.min

enum class Difficulty {
    EASY, MEDIUM, HARD, AUTO
}

enum class OperationType {
    ADD, SUB, MULT, DIV, MIXED, COMPARE, FRACTIONS, WORD_PROBLEMS, ALL
}

object QuestionGenerator {
    private val random = Random()

    private val boyNames = listOf("أحمد", "محمد", "خالد", "علي", "سامي", "يوسف", "كريم", "عمر")
    private val girlNames = listOf("فاطمة", "ليلى", "سارة", "نور", "مريم", "ريناد", "منى", "أمل")
    private val fruits = listOf("تفاحة", "برتقالة", "موزة", "فراولة", "ليمونة")
    private val items = listOf("كتابًا", "قلمًا", "دفترًا", "كرةً", "لعبةً")

    fun generateQuestion(
        id: Int,
        difficulty: Difficulty,
        type: OperationType
    ): Question {
        val activeDifficulty = if (difficulty == Difficulty.AUTO) {
            // Default to medium for auto, ViewModel can adjust dynamically
            Difficulty.MEDIUM
        } else {
            difficulty
        }

        val activeType = if (type == OperationType.ALL) {
            val enabledTypes = OperationType.values().filter { it != OperationType.ALL }
            enabledTypes[random.nextInt(enabledTypes.size)]
        } else {
            type
        }

        return when (activeType) {
            OperationType.ADD -> generateAddition(id, activeDifficulty)
            OperationType.SUB -> generateSubtraction(id, activeDifficulty)
            OperationType.MULT -> generateMultiplication(id, activeDifficulty)
            OperationType.DIV -> generateDivision(id, activeDifficulty)
            OperationType.MIXED -> generateMixed(id, activeDifficulty)
            OperationType.COMPARE -> generateCompare(id, activeDifficulty)
            OperationType.FRACTIONS -> generateFractions(id, activeDifficulty)
            OperationType.WORD_PROBLEMS -> generateWordProblem(id, activeDifficulty)
            else -> generateAddition(id, activeDifficulty) // Fallback
        }
    }

    private fun generateAddition(id: Int, difficulty: Difficulty): Question {
        val (num1, num2) = when (difficulty) {
            Difficulty.EASY -> Pair(random.nextInt(15) + 1, random.nextInt(15) + 1)
            Difficulty.MEDIUM -> Pair(random.nextInt(80) + 10, random.nextInt(80) + 10)
            Difficulty.HARD -> Pair(random.nextInt(800) + 100, random.nextInt(800) + 100)
            else -> Pair(5, 5)
        }
        val ans = num1 + num2
        val questionText = "$num1 + $num2"
        val options = generateNumericOptions(ans, difficulty)
        return Question(id, questionText, options, ans.toString(), "الجمع", difficulty.name)
    }

    private fun generateSubtraction(id: Int, difficulty: Difficulty): Question {
        val (num1, num2) = when (difficulty) {
            Difficulty.EASY -> {
                val n1 = random.nextInt(18) + 3
                val n2 = random.nextInt(n1) + 1 // Ensure no negative for kids
                Pair(n1, n2)
            }
            Difficulty.MEDIUM -> {
                val n1 = random.nextInt(90) + 10
                val n2 = random.nextInt(n1 - 5) + 5 // Ensure positive
                Pair(n1, n2)
            }
            Difficulty.HARD -> {
                val n1 = random.nextInt(800) + 100
                val n2 = random.nextInt(900) + 50 // Negative answers allowed in Hard
                Pair(n1, n2)
            }
            else -> Pair(10, 4)
        }
        val ans = num1 - num2
        val questionText = "$num1 - $num2"
        val options = generateNumericOptions(ans, difficulty)
        return Question(id, questionText, options, ans.toString(), "الطرح", difficulty.name)
    }

    private fun generateMultiplication(id: Int, difficulty: Difficulty): Question {
        val (num1, num2) = when (difficulty) {
            Difficulty.EASY -> Pair(random.nextInt(5) + 1, random.nextInt(10) + 1)
            Difficulty.MEDIUM -> Pair(random.nextInt(10) + 3, random.nextInt(10) + 3)
            Difficulty.HARD -> Pair(random.nextInt(20) + 5, random.nextInt(15) + 2)
            else -> Pair(4, 5)
        }
        val ans = num1 * num2
        val questionText = "$num1 × $num2"
        val options = generateNumericOptions(ans, difficulty)
        return Question(id, questionText, options, ans.toString(), "الضرب", difficulty.name)
    }

    private fun generateDivision(id: Int, difficulty: Difficulty): Question {
        // To guarantee exact division, we generate divisor and result first, then multiply them to get dividend
        val (divisor, quotient) = when (difficulty) {
            Difficulty.EASY -> Pair(random.nextInt(4) + 2, random.nextInt(6) + 1) // Divisor 2..5, Quotient 1..6
            Difficulty.MEDIUM -> Pair(random.nextInt(8) + 3, random.nextInt(10) + 3) // Divisor 3..10, Quotient 3..12
            Difficulty.HARD -> Pair(random.nextInt(15) + 5, random.nextInt(15) + 5) // Divisor 5..19, Quotient 5..19
            else -> Pair(3, 4)
        }
        val dividend = divisor * quotient
        val questionText = "$dividend ÷ $divisor"
        val options = generateNumericOptions(quotient, difficulty)
        return Question(id, questionText, options, quotient.toString(), "القسمة", difficulty.name)
    }

    private fun generateMixed(id: Int, difficulty: Difficulty): Question {
        return when (difficulty) {
            Difficulty.EASY -> {
                // simple 3 numbers addition/subtraction
                val n1 = random.nextInt(10) + 5
                val n2 = random.nextInt(8) + 2
                val n3 = random.nextInt(5) + 1
                val isAdd = random.nextBoolean()
                val ans = if (isAdd) n1 + n2 - n3 else n1 - n2 + n3
                val op1 = if (isAdd) "+" else "-"
                val op2 = if (isAdd) "-" else "+"
                val questionText = "$n1 $op1 $n2 $op2 $n3"
                val options = generateNumericOptions(ans, difficulty)
                Question(id, questionText, options, ans.toString(), "مختلط بسيط", difficulty.name)
            }
            Difficulty.MEDIUM -> {
                // Priority operations: (n1 * n2) + n3 or (n1 + n2) * n3
                val n1 = random.nextInt(6) + 2
                val n2 = random.nextInt(5) + 2
                val n3 = random.nextInt(15) + 1
                val useParentheses = random.nextBoolean()
                val ans = if (useParentheses) (n1 + n2) * n3 else n1 * n2 + n3
                val questionText = if (useParentheses) "($n1 + $n2) × $n3" else "$n1 × $n2 + $n3"
                val options = generateNumericOptions(ans, difficulty)
                Question(id, questionText, options, ans.toString(), "العمليات المختلطة", difficulty.name)
            }
            Difficulty.HARD -> {
                // Priority operations with division/parentheses
                val divisor = random.nextInt(5) + 2
                val quotient = random.nextInt(8) + 2
                val part1 = divisor * quotient
                val part2 = random.nextInt(50) + 10
                val ans = part1 / divisor + part2
                val questionText = "($part1 ÷ $divisor) + $part2"
                val options = generateNumericOptions(ans, difficulty)
                Question(id, questionText, options, ans.toString(), "العمليات المختلطة", difficulty.name)
            }
            else -> {
                val questionText = "5 × 4 + 3"
                val ans = 23
                val options = generateNumericOptions(ans, difficulty)
                Question(id, questionText, options, ans.toString(), "العمليات المختلطة", difficulty.name)
            }
        }
    }

    private fun generateCompare(id: Int, difficulty: Difficulty): Question {
        // Compare two math expressions
        val (exp1, exp2, val1, val2) = when (difficulty) {
            Difficulty.EASY -> {
                val n1 = random.nextInt(10) + 1
                val n2 = random.nextInt(10) + 1
                val n3 = random.nextInt(10) + 1
                val n4 = random.nextInt(10) + 1
                val sum1 = n1 + n2
                val sum2 = n3 + n4
                Quadruple("$n1 + $n2", "$n3 + $n4", sum1, sum2)
            }
            Difficulty.MEDIUM -> {
                val n1 = random.nextInt(10) + 2
                val n2 = random.nextInt(8) + 2
                val n3 = random.nextInt(50) + 5
                val n4 = random.nextInt(20) + 5
                Quadruple("$n1 × $n2", "$n3 - $n4", n1 * n2, n3 - n4)
            }
            Difficulty.HARD -> {
                val n1 = random.nextInt(50) + 20
                val n2 = random.nextInt(4) + 2
                val n3 = random.nextInt(8) + 5
                val n4 = random.nextInt(10) + 5
                Quadruple("$n1 ÷ $n2", "$n3 × $n4", n1 / n2, n3 * n4)
            }
            else -> Quadruple("5 + 3", "10 - 2", 8, 8)
        }

        val questionText = "$exp1 [ ? ] $exp2"
        val correctAnswer = when {
            val1 > val2 -> ">"
            val1 < val2 -> "<"
            else -> "="
        }
        val options = listOf(">", "<", "=", "≠") // High quality mathematical choices
        return Question(id, questionText, options, correctAnswer, "مقارنة الأعداد", difficulty.name)
    }

    private fun generateFractions(id: Int, difficulty: Difficulty): Question {
        return when (difficulty) {
            Difficulty.EASY -> {
                // Simple wording: "Half of 10" or "Quarter of 20"
                val isHalf = random.nextBoolean()
                val (base, res, word) = if (isHalf) {
                    val quotient = random.nextInt(10) + 1
                    Triple(quotient * 2, quotient, "نصف الـ")
                } else {
                    val quotient = random.nextInt(6) + 1
                    Triple(quotient * 4, quotient, "ربع الـ")
                }
                val questionText = "$word $base"
                val options = generateNumericOptions(res, difficulty)
                Question(id, questionText, options, res.toString(), "الكسور البسيطة", difficulty.name)
            }
            Difficulty.MEDIUM -> {
                // Percentages: 50% of X, 25% of X, 10% of X
                val pctChoice = random.nextInt(3)
                val (pct, divisor, pctWord) = when (pctChoice) {
                    0 -> Triple(50, 2, "50%")
                    1 -> Triple(25, 4, "25%")
                    else -> Triple(10, 10, "10%")
                }
                val quotient = random.nextInt(15) + 2
                val base = divisor * quotient
                val ans = base * pct / 100
                val questionText = "$pctWord من العدد $base"
                val options = generateNumericOptions(ans, difficulty)
                Question(id, questionText, options, ans.toString(), "النسب المئوية", difficulty.name)
            }
            Difficulty.HARD -> {
                // Operations with fractions or harder percentages: 75% of X, 20% of X, or Fraction Sums
                val isPct = random.nextBoolean()
                if (isPct) {
                    val pctChoice = random.nextBoolean()
                    val (pct, multiplier, divisor, pctWord) = if (pctChoice) {
                        Quadruple(75, 3, 4, "75%")
                    } else {
                        Quadruple(20, 1, 5, "20%")
                    }
                    val quotient = random.nextInt(15) + 3
                    val base = divisor * quotient
                    val ans = (base / divisor) * multiplier
                    val questionText = "$pctWord من العدد $base"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "النسب المئوية المتقدمة", difficulty.name)
                } else {
                    // Simple fraction addition, e.g. "3/4 + 1/4" or "1/2 + 1/2" representing in final numbers or simple terms
                    val base = random.nextInt(3)
                    val (numText, ans) = when (base) {
                        0 -> Pair("1/2 + 1/2", 1)
                        1 -> Pair("3/4 - 1/2", 1) // representing quarters, let's keep integer values or represent as strings
                        else -> Pair("5/5 + 2/2", 2)
                    }
                    val questionText = "احسب القيمة: $numText"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "الكسور المتقدمة", difficulty.name)
                }
            }
            else -> {
                Question(id, "نصف الـ 16", listOf("8", "6", "4", "10"), "8", "الكسور", difficulty.name)
            }
        }
    }

    private fun generateWordProblem(id: Int, difficulty: Difficulty): Question {
        val boy = boyNames[random.nextInt(boyNames.size)]
        val girl = girlNames[random.nextInt(girlNames.size)]
        val fruit = fruits[random.nextInt(fruits.size)]
        val item = items[random.nextInt(items.size)]

        return when (difficulty) {
            Difficulty.EASY -> {
                // Basic Add or Sub word problem
                val isAdd = random.nextBoolean()
                if (isAdd) {
                    val n1 = random.nextInt(8) + 2
                    val n2 = random.nextInt(6) + 1
                    val ans = n1 + n2
                    val questionText = "لدى $boy $n1 $fruit، واشترى $n2 $fruit أخرى. كم أصبح لديه؟"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "مسائل كلامية", difficulty.name)
                } else {
                    val n1 = random.nextInt(10) + 6
                    val n2 = random.nextInt(5) + 1
                    val ans = n1 - n2
                    val questionText = "مع $girl $n1 $fruit، أعطت $boy $n2 منها. كم بقي معها؟"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "مسائل كلامية", difficulty.name)
                }
            }
            Difficulty.MEDIUM -> {
                // Slightly harder: Double, Triple or simple multiplication problem
                val isDouble = random.nextBoolean()
                if (isDouble) {
                    val age1 = random.nextInt(8) + 4
                    val ans = age1 * 2
                    val questionText = "إذا كان عمر $boy $age1 سنوات، وكان عمر $girl ضعف عمره. فكم عمر $girl؟"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "مسائل كلامية", difficulty.name)
                } else {
                    val groups = random.nextInt(4) + 2 // 2..5
                    val count = random.nextInt(4) + 3 // 3..6
                    val ans = groups * count
                    val questionText = "اشترى $boy $groups علب من الـ $item، في كل علبة $count حبات. كم المجموع؟"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "مسائل كلامية", difficulty.name)
                }
            }
            Difficulty.HARD -> {
                // Hard multi-step problem
                val isAddSub = random.nextBoolean()
                if (isAddSub) {
                    val total = random.nextInt(30) + 20
                    val count1 = random.nextInt(10) + 5
                    val count2 = random.nextInt(8) + 2
                    val ans = total - (count1 + count2)
                    val questionText = "في موقف سيارات يوجد $total سيارة. خرجت منها $count1 سيارات صباحًا و $count2 سيارات مساءً. كم سيارة بقيت؟"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "مسائل كلامية", difficulty.name)
                } else {
                    val cost = random.nextInt(10) + 5
                    val quantity = random.nextInt(5) + 2
                    val paid = 100
                    val ans = paid - (cost * quantity)
                    val questionText = "اشترى $girl $quantity من الـ $item، سعر الواحد $cost قرشًا. إذا دفعت $paid قرشًا، كم يعاد لها؟"
                    val options = generateNumericOptions(ans, difficulty)
                    Question(id, questionText, options, ans.toString(), "مسائل كلامية", difficulty.name)
                }
            }
            else -> {
                Question(id, "مسألة تفكير", listOf("5", "4", "3", "2"), "3", "مسائل كلامية", difficulty.name)
            }
        }
    }

    private fun generateNumericOptions(correctAnswer: Int, difficulty: Difficulty): List<String> {
        val optionsSet = mutableSetOf<Int>()
        optionsSet.add(correctAnswer)

        // Try to generate 3 other smart, close answers
        val limit = when (difficulty) {
            Difficulty.EASY -> 10
            Difficulty.MEDIUM -> 30
            Difficulty.HARD -> 100
            else -> 10
        }

        val offsets = listOf(1, -1, 2, -2, 5, -5, 10, -10, 3, -3)

        // Fill with close values
        for (offset in offsets.shuffled()) {
            if (optionsSet.size >= 4) break
            val candidate = correctAnswer + offset
            // Avoid negative numbers for easy/medium difficulty unless original answer was negative
            if (candidate != correctAnswer && (difficulty == Difficulty.HARD || candidate >= 0)) {
                optionsSet.add(candidate)
            }
        }

        // If we still need more options, fill with random numbers
        while (optionsSet.size < 4) {
            val candidate = correctAnswer + random.nextInt(limit) - (limit / 2)
            if (candidate >= 0 || difficulty == Difficulty.HARD) {
                optionsSet.add(candidate)
            }
        }

        // Return as shuffled strings so that the correct answer's position is completely randomized
        return optionsSet.toList().shuffled().map { it.toString() }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
