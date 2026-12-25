package pg.dev.onestop.core.network

import kotlinx.serialization.Serializable

/* ------------------------------------------------------------------ *
 * Error & Generic Envelopes
 * ------------------------------------------------------------------ */

@Serializable
data class ApiErrorEnvelope(
    val error: ApiErrorBody? = null
)

@Serializable
data class ApiErrorBody(
    val code: String = "unknown_error",
    val message: String = "Request failed"
)

@Serializable
data class OkResponse(
    val ok: Boolean = true,
    val id: String? = null
)

/* ------------------------------------------------------------------ *
 * Auth & Family
 * ------------------------------------------------------------------ */

@Serializable
data class UserDto(
    val id: String,
    val familyId: String,
    val familyName: String,
    val currencyCode: String = "INR",
    val fullName: String,
    val mobileNumber: String,
    val role: String,
    val isActive: Boolean = true,
    val createdAt: String = ""
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresIn: Long = 900,
    val user: UserDto
)

@Serializable
data class RegisterFamilyRequest(
    val familyName: String,
    val fullName: String,
    val mobileNumber: String,
    val password: String,
    val currencyCode: String = "INR"
)

@Serializable
data class RegisterInvitedRequest(
    val mobileNumber: String,
    val inviteCode: String,
    val fullName: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val mobileNumber: String,
    val password: String
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

@Serializable
data class LogoutRequest(
    val refreshToken: String? = null,
    val allDevices: Boolean = false
)

@Serializable
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

@Serializable
data class MeResponse(
    val user: UserDto
)

@Serializable
data class FamilyInfoDto(
    val id: String,
    val name: String,
    val currencyCode: String = "INR"
)

@Serializable
data class FamilyMemberDto(
    val id: String,
    val fullName: String,
    val mobileNumber: String,
    val role: String,
    val isActive: Boolean = true,
    val createdAt: String = ""
)

@Serializable
data class FamilyMembersResponse(
    val family: FamilyInfoDto,
    val members: List<FamilyMemberDto> = emptyList()
)

@Serializable
data class CreateInviteRequest(
    val mobileNumber: String,
    val inviteeName: String? = null
)

@Serializable
data class FamilyInviteDto(
    val id: String,
    val mobileNumber: String,
    val inviteeName: String? = null,
    val inviteCode: String,
    val status: String,
    val expiresAt: String,
    val acceptedAt: String? = null,
    val invitedByName: String? = null,
    val createdAt: String = ""
)

@Serializable
data class CreateInviteResponse(
    val invite: FamilyInviteDto
)

@Serializable
data class FamilyInvitesResponse(
    val invites: List<FamilyInviteDto> = emptyList()
)

/* ------------------------------------------------------------------ *
 * 1. Financial Information
 * ------------------------------------------------------------------ */

@Serializable
data class UpcomingRenewalDto(
    val id: String,
    val provider: String,
    val policyName: String,
    val renewalDate: String,
    val premiumAmount: Double,
    val coverageAmount: Double
)

@Serializable
data class FinanceSummaryResponse(
    val month: String,
    val currencyCode: String = "INR",
    val monthlyBudgetPlanned: Double = 0.0,
    val monthlyExpenseTotal: Double = 0.0,
    val totalMonthlyEmi: Double = 0.0,
    val totalLoanDue: Double = 0.0,
    val loanCount: Int = 0,
    val totalInvested: Double = 0.0,
    val totalInvestmentCurrentValue: Double = 0.0,
    val investmentCount: Int = 0,
    val upcomingInsuranceRenewals: List<UpcomingRenewalDto> = emptyList()
)

@Serializable
data class BudgetDto(
    val id: String,
    val month: String,
    val category: String,
    val plannedAmount: Double,
    val spentAmount: Double? = null,
    val notes: String? = null,
    val updatedByName: String? = null
)

@Serializable
data class BudgetsResponse(
    val month: String,
    val totalPlanned: Double = 0.0,
    val totalSpent: Double = 0.0,
    val budgets: List<BudgetDto> = emptyList()
)

@Serializable
data class UpsertBudgetRequest(
    val month: String,
    val category: String,
    val plannedAmount: Double,
    val notes: String? = null
)

@Serializable
data class BudgetEnvelope(val budget: BudgetDto)

@Serializable
data class ExpenseDto(
    val id: String,
    val month: String,
    val category: String,
    val title: String,
    val amount: Double,
    val expenseDate: String,
    val paymentMode: String? = null,
    val notes: String? = null,
    val createdByName: String? = null
)

@Serializable
data class ExpensesResponse(
    val totalAmount: Double = 0.0,
    val expenses: List<ExpenseDto> = emptyList()
)

@Serializable
data class CreateExpenseRequest(
    val category: String,
    val title: String,
    val amount: Double,
    val expenseDate: String,
    val paymentMode: String? = null,
    val notes: String? = null
)

@Serializable
data class ExpenseEnvelope(val expense: ExpenseDto)

@Serializable
data class LoanDto(
    val id: String,
    val lender: String,
    val loanType: String? = null,
    val principalAmount: Double? = null,
    val emiAmount: Double,
    val currentDue: Double,
    val interestRate: Double,
    val emiDueDay: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val notes: String? = null,
    val createdByName: String? = null
)

@Serializable
data class LoansResponse(
    val totalMonthlyEmi: Double = 0.0,
    val totalCurrentDue: Double = 0.0,
    val loans: List<LoanDto> = emptyList()
)

@Serializable
data class CreateLoanRequest(
    val lender: String,
    val loanType: String? = null,
    val principalAmount: Double? = null,
    val emiAmount: Double,
    val currentDue: Double,
    val interestRate: Double,
    val emiDueDay: Int? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val notes: String? = null
)

@Serializable
data class LoanEnvelope(val loan: LoanDto)

@Serializable
data class InsuranceDto(
    val id: String,
    val provider: String,
    val policyName: String,
    val policyNumber: String? = null,
    val policyType: String? = null,
    val insuredMemberName: String? = null,
    val renewalDate: String,
    val premiumAmount: Double,
    val premiumFrequency: String = "YEARLY",
    val coverageAmount: Double,
    val notes: String? = null,
    val createdByName: String? = null
)

@Serializable
data class InsurancesResponse(
    val totalCoverage: Double = 0.0,
    val totalAnnualPremium: Double = 0.0,
    val insurances: List<InsuranceDto> = emptyList()
)

@Serializable
data class CreateInsuranceRequest(
    val provider: String,
    val policyName: String,
    val policyNumber: String? = null,
    val policyType: String? = null,
    val insuredMemberName: String? = null,
    val renewalDate: String,
    val premiumAmount: Double,
    val premiumFrequency: String = "YEARLY",
    val coverageAmount: Double,
    val notes: String? = null
)

@Serializable
data class InsuranceEnvelope(val insurance: InsuranceDto)

@Serializable
data class InvestmentDto(
    val id: String,
    val name: String,
    val investmentType: String,
    val institution: String? = null,
    val accountOrFolioNo: String? = null,
    val investedAmount: Double,
    val currentValue: Double? = null,
    val expectedReturnRate: Double? = null,
    val startDate: String? = null,
    val maturityDate: String? = null,
    val isSip: Boolean = false,
    val sipAmount: Double? = null,
    val sipFrequency: String? = null,
    val ownerName: String? = null,
    val notes: String? = null,
    val createdByName: String? = null
)

@Serializable
data class InvestmentsResponse(
    val totalInvested: Double = 0.0,
    val totalCurrentValue: Double = 0.0,
    val investments: List<InvestmentDto> = emptyList()
)

@Serializable
data class CreateInvestmentRequest(
    val name: String,
    val investmentType: String,
    val institution: String? = null,
    val accountOrFolioNo: String? = null,
    val investedAmount: Double,
    val currentValue: Double? = null,
    val expectedReturnRate: Double? = null,
    val startDate: String? = null,
    val maturityDate: String? = null,
    val isSip: Boolean = false,
    val sipAmount: Double? = null,
    val sipFrequency: String? = null,
    val ownerName: String? = null,
    val notes: String? = null
)

@Serializable
data class InvestmentEnvelope(val investment: InvestmentDto)

/* ------------------------------------------------------------------ *
 * 2. Monthly Grocery List
 * ------------------------------------------------------------------ */

@Serializable
data class GroceryMasterItemDto(
    val id: String,
    val name: String,
    val category: String = "General",
    val defaultQuantity: Double = 1.0,
    val defaultUnit: String = "pcs",
    val createdByName: String? = null
)

@Serializable
data class GroceryMasterListResponse(
    val items: List<GroceryMasterItemDto> = emptyList()
)

@Serializable
data class CreateMasterItemRequest(
    val name: String,
    val category: String = "General",
    val defaultQuantity: Double = 1.0,
    val defaultUnit: String = "pcs"
)

@Serializable
data class GroceryMasterItemEnvelope(val item: GroceryMasterItemDto)

@Serializable
data class GroceryRequirementDto(
    val id: String,
    val masterItemId: String? = null,
    val itemName: String,
    val category: String = "General",
    val quantity: Double = 1.0,
    val unit: String = "pcs",
    val month: String,
    val status: String,
    val addedByUserId: String,
    val addedByName: String,
    val addedAt: String,
    val doneByUserId: String? = null,
    val doneByName: String? = null,
    val doneAt: String? = null,
    val notes: String? = null
)

@Serializable
data class GroceryRequirementsResponse(
    val month: String,
    val pendingCount: Int = 0,
    val doneCount: Int = 0,
    val items: List<GroceryRequirementDto> = emptyList()
)

@Serializable
data class CreateGroceryRequirementRequest(
    val masterItemId: String? = null,
    val itemName: String? = null,
    val category: String? = null,
    val quantity: Double? = null,
    val unit: String? = null,
    val month: String? = null,
    val notes: String? = null
)

@Serializable
data class GroceryRequirementEnvelope(val item: GroceryRequirementDto)

/* ------------------------------------------------------------------ *
 * 3. Family Member Health Record & Fever Manager
 * ------------------------------------------------------------------ */

@Serializable
data class HealthProfileDto(
    val id: String,
    val linkedUserId: String? = null,
    val memberName: String,
    val relation: String? = null,
    val dateOfBirth: String? = null,
    val bloodGroup: String? = null,
    val allergies: String? = null,
    val notes: String? = null,
    val latestHeightCm: Double? = null,
    val latestWeightKg: Double? = null,
    val latestBmi: Double? = null,
    val latestMeasurementAt: String? = null,
    val latestFeverTemp: Double? = null,
    val latestFeverUnit: String? = null,
    val latestFeverAt: String? = null
)

@Serializable
data class HealthProfilesResponse(
    val profiles: List<HealthProfileDto> = emptyList()
)

@Serializable
data class CreateHealthProfileRequest(
    val memberName: String,
    val relation: String? = null,
    val dateOfBirth: String? = null,
    val bloodGroup: String? = null,
    val allergies: String? = null,
    val notes: String? = null
)

@Serializable
data class HealthProfileEnvelope(val profile: HealthProfileDto)

@Serializable
data class HealthMeasurementDto(
    val id: String,
    val profileId: String,
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val bmi: Double? = null,
    val recordedAt: String,
    val recordedByName: String,
    val notes: String? = null
)

@Serializable
data class HealthMeasurementsResponse(
    val profileId: String,
    val memberName: String,
    val measurements: List<HealthMeasurementDto> = emptyList()
)

@Serializable
data class CreateMeasurementRequest(
    val heightCm: Double? = null,
    val weightKg: Double? = null,
    val recordedAt: String? = null,
    val notes: String? = null
)

@Serializable
data class HealthMeasurementEnvelope(val measurement: HealthMeasurementDto)

@Serializable
data class FeverLogDto(
    val id: String,
    val profileId: String,
    val temperature: Double,
    val temperatureUnit: String = "F",
    val medicineGiven: String? = null,
    val dosage: String? = null,
    val symptoms: String? = null,
    val recordedAt: String,
    val recordedByName: String,
    val notes: String? = null
)

@Serializable
data class FeverLogsResponse(
    val profileId: String,
    val memberName: String,
    val feverLogs: List<FeverLogDto> = emptyList()
)

@Serializable
data class CreateFeverLogRequest(
    val temperature: Double,
    val temperatureUnit: String = "F",
    val medicineGiven: String? = null,
    val dosage: String? = null,
    val symptoms: String? = null,
    val recordedAt: String? = null,
    val notes: String? = null
)

@Serializable
data class FeverLogEnvelope(val feverLog: FeverLogDto)

/* ------------------------------------------------------------------ *
 * 4. Tour Expense Details (Multi-Payer Support)
 * ------------------------------------------------------------------ */

@Serializable
data class TourDto(
    val id: String,
    val title: String,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val modeOfJourney: String,
    val notes: String? = null,
    val participantCount: Int = 0,
    val totalExpense: Double = 0.0,
    val createdByName: String? = null
)

@Serializable
data class ToursListResponse(
    val tours: List<TourDto> = emptyList()
)

@Serializable
data class TourParticipantDto(
    val id: String,
    val tourId: String,
    val userId: String? = null,
    val participantName: String
)

@Serializable
data class TourPayerDto(
    val id: String? = null,
    val participantId: String,
    val participantName: String = "",
    val paidAmount: Double
)

@Serializable
data class TourExpenseDto(
    val id: String,
    val tourId: String,
    val item: String,
    val totalAmount: Double,
    val category: String? = null,
    val expenseDate: String,
    val notes: String? = null,
    val createdByName: String? = null,
    val payers: List<TourPayerDto> = emptyList()
)

@Serializable
data class TourDetailResponse(
    val tour: TourDto,
    val participants: List<TourParticipantDto> = emptyList(),
    val expenses: List<TourExpenseDto> = emptyList()
)

@Serializable
data class CreateTourParticipantInput(
    val participantName: String,
    val userId: String? = null
)

@Serializable
data class CreateTourRequest(
    val title: String? = null,
    val destination: String,
    val startDate: String,
    val endDate: String,
    val modeOfJourney: String,
    val notes: String? = null,
    val participants: List<CreateTourParticipantInput> = emptyList()
)

@Serializable
data class CreateTourResponse(
    val tour: TourDto,
    val participants: List<TourParticipantDto> = emptyList()
)

@Serializable
data class AddParticipantRequest(
    val participantName: String,
    val userId: String? = null
)

@Serializable
data class AddParticipantResponse(
    val participant: TourParticipantDto
)

@Serializable
data class TourExpensePayerInput(
    val participantId: String,
    val paidAmount: Double
)

@Serializable
data class CreateTourExpenseRequest(
    val item: String,
    val totalAmount: Double,
    val category: String? = null,
    val expenseDate: String,
    val notes: String? = null,
    val payers: List<TourExpensePayerInput>
)

@Serializable
data class TourExpenseEnvelope(val expense: TourExpenseDto)

@Serializable
data class SettlementBalanceDto(
    val participantId: String,
    val participantName: String,
    val totalPaid: Double,
    val equalShare: Double,
    val netBalance: Double
)

@Serializable
data class SettlementTransferDto(
    val fromParticipantId: String,
    val fromParticipantName: String,
    val toParticipantId: String,
    val toParticipantName: String,
    val amount: Double
)

@Serializable
data class TourSettlementResponse(
    val tourId: String,
    val title: String,
    val destination: String,
    val totalExpense: Double = 0.0,
    val equalShare: Double = 0.0,
    val balances: List<SettlementBalanceDto> = emptyList(),
    val transfers: List<SettlementTransferDto> = emptyList()
)
