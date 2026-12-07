
package ua.kpi.its.arch.data

enum class EmployeeRole {
    Developer,
    Designer,
}

data class ExperienceBonus(
    val minYearsExclusive: Int,
    val multiplier: Double,
    val flatBonus: Double,
)

data class RankBand(
    val title: String,
    val min: Double,
    val minInclusive: Boolean,
    val max: Double?,
)

interface SalaryRepository {
    fun calculateSalary(
        baseSalary: Double,
        experience: Int,
        role: EmployeeRole,
        efficiency: Double,
    ): Double

    fun rankFor(salary: Double): String
}

class InMemorySalaryRepository : SalaryRepository {

    private val experienceBonuses: List<ExperienceBonus> = listOf(
        ExperienceBonus(minYearsExclusive = 5, multiplier = 1.2, flatBonus = 500.0),
        ExperienceBonus(minYearsExclusive = 2, multiplier = 1.0, flatBonus = 200.0),
    )

    private val rankBands: List<RankBand> = listOf(
        RankBand(title = "Junior", min = 0.0, minInclusive = true, max = 1000.0),
        RankBand(title = "Middle", min = 1000.0, minInclusive = false, max = 2000.0),
        RankBand(title = "Senior", min = 2000.0, minInclusive = false, max = 3000.0),
        RankBand(title = "Oligarch", min = 3000.0, minInclusive = false, max = null),
    )

    override fun calculateSalary(
        baseSalary: Double,
        experience: Int,
        role: EmployeeRole,
        efficiency: Double,
    ): Double {
        val bonus = experienceBonuses.firstOrNull {
            experience > it.minYearsExclusive
        }

        val salary = if (bonus != null) {
            baseSalary * bonus.multiplier + bonus.flatBonus
        } else {
            baseSalary
        }

        return when (role) {
            EmployeeRole.Developer -> salary
            EmployeeRole.Designer -> salary * efficiency
        }
    }

    override fun rankFor(salary: Double): String {
        return rankBands.firstOrNull { band ->
            val meetsMinimum = if (band.minInclusive) {
                salary >= band.min
            } else {
                salary > band.min
            }

            val meetsMaximum = band.max == null || salary <= band.max

            meetsMinimum && meetsMaximum
        }?.title ?: rankBands.first().title
    }
}
