package ua.kpi.its.arch.data

import kotlin.test.Test
import kotlin.test.assertEquals

class SalaryRepositoryTest {
    private val repository: SalaryRepository = InMemorySalaryRepository()

    @Test
    fun developerWithoutExperienceBonusKeepsBaseSalary() {
        assertSalary(expected = 1000.0, baseSalary = 1000.0, experience = 2, role = EmployeeRole.Developer, efficiency = 0.5)
    }

    @Test
    fun developerAboveTwoYearsGetsFlatBonus() {
        assertSalary(expected = 1200.0, baseSalary = 1000.0, experience = 3, role = EmployeeRole.Developer, efficiency = 0.5)
    }

    @Test
    fun developerAtFiveYearsStillUsesLowerBonus() {
        assertSalary(expected = 1200.0, baseSalary = 1000.0, experience = 5, role = EmployeeRole.Developer, efficiency = 1.0)
    }

    @Test
    fun developerAboveFiveYearsUsesHigherBonus() {
        assertSalary(expected = 1700.0, baseSalary = 1000.0, experience = 6, role = EmployeeRole.Developer, efficiency = 0.5)
    }

    @Test
    fun designerWithoutExperienceBonusMultipliesBaseByEfficiency() {
        assertSalary(expected = 400.0, baseSalary = 800.0, experience = 0, role = EmployeeRole.Designer, efficiency = 0.5)
    }

    @Test
    fun designerAboveTwoYearsMultipliesBonusByEfficiency() {
        assertSalary(expected = 960.0, baseSalary = 1000.0, experience = 3, role = EmployeeRole.Designer, efficiency = 0.8)
    }

    @Test
    fun designerAboveFiveYearsMultipliesHigherBonusByEfficiency() {
        assertSalary(expected = 850.0, baseSalary = 1000.0, experience = 6, role = EmployeeRole.Designer, efficiency = 0.5)
    }

    @Test
    fun rankBoundariesMatchStoredBands() {
        assertEquals("Junior", repository.rankFor(0.0))
        assertEquals("Junior", repository.rankFor(1000.0))
        assertEquals("Middle", repository.rankFor(1000.01))
        assertEquals("Middle", repository.rankFor(1500.0))
        assertEquals("Middle", repository.rankFor(2000.0))
        assertEquals("Senior", repository.rankFor(2000.01))
        assertEquals("Senior", repository.rankFor(3000.0))
        assertEquals("Oligarch", repository.rankFor(3000.01))
    }

    private fun assertSalary(
        expected: Double,
        baseSalary: Double,
        experience: Int,
        role: EmployeeRole,
        efficiency: Double,
    ) {
        assertEquals(
            expected = expected,
            actual = repository.calculateSalary(baseSalary, experience, role, efficiency),
            absoluteTolerance = 0.001,
        )
    }
}
