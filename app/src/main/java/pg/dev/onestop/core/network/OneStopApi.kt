package pg.dev.onestop.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OneStopApi {

    // Auth
    @POST("v1/auth/register-family")
    suspend fun registerFamily(@Body request: RegisterFamilyRequest): AuthResponse

    @POST("v1/auth/register-invited")
    suspend fun registerInvited(@Body request: RegisterInvitedRequest): AuthResponse

    @POST("v1/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("v1/auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<AuthResponse>

    @POST("v1/auth/logout")
    suspend fun logout(@Body request: LogoutRequest): OkResponse

    @POST("v1/auth/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): AuthResponse

    @GET("v1/auth/me")
    suspend fun me(): MeResponse

    // Family & Invites
    @GET("v1/family/members")
    suspend fun listFamilyMembers(): FamilyMembersResponse

    @GET("v1/family/invites")
    suspend fun listFamilyInvites(): FamilyInvitesResponse

    @POST("v1/family/invites")
    suspend fun createFamilyInvite(@Body request: CreateInviteRequest): CreateInviteResponse

    @DELETE("v1/family/invites/{inviteId}")
    suspend fun revokeFamilyInvite(@Path("inviteId") inviteId: String): OkResponse

    @DELETE("v1/family/members/{memberId}")
    suspend fun removeFamilyMember(@Path("memberId") memberId: String): OkResponse

    // 1. Finance
    @GET("v1/finance/summary")
    suspend fun getFinanceSummary(@Query("month") month: String? = null): FinanceSummaryResponse

    @GET("v1/finance/budgets")
    suspend fun listBudgets(@Query("month") month: String): BudgetsResponse

    @POST("v1/finance/budgets")
    suspend fun upsertBudget(@Body request: UpsertBudgetRequest): BudgetEnvelope

    @DELETE("v1/finance/budgets/{id}")
    suspend fun deleteBudget(@Path("id") id: String): OkResponse

    @GET("v1/finance/expenses")
    suspend fun listExpenses(
        @Query("month") month: String? = null,
        @Query("category") category: String? = null
    ): ExpensesResponse

    @POST("v1/finance/expenses")
    suspend fun createExpense(@Body request: CreateExpenseRequest): ExpenseEnvelope

    @DELETE("v1/finance/expenses/{id}")
    suspend fun deleteExpense(@Path("id") id: String): OkResponse

    @GET("v1/finance/loans")
    suspend fun listLoans(): LoansResponse

    @POST("v1/finance/loans")
    suspend fun createLoan(@Body request: CreateLoanRequest): LoanEnvelope

    @PUT("v1/finance/loans/{id}")
    suspend fun updateLoan(@Path("id") id: String, @Body request: CreateLoanRequest): LoanEnvelope

    @DELETE("v1/finance/loans/{id}")
    suspend fun deleteLoan(@Path("id") id: String): OkResponse

    @GET("v1/finance/insurances")
    suspend fun listInsurances(): InsurancesResponse

    @POST("v1/finance/insurances")
    suspend fun createInsurance(@Body request: CreateInsuranceRequest): InsuranceEnvelope

    @PUT("v1/finance/insurances/{id}")
    suspend fun updateInsurance(@Path("id") id: String, @Body request: CreateInsuranceRequest): InsuranceEnvelope

    @DELETE("v1/finance/insurances/{id}")
    suspend fun deleteInsurance(@Path("id") id: String): OkResponse

    @GET("v1/finance/investments")
    suspend fun listInvestments(@Query("type") type: String? = null): InvestmentsResponse

    @POST("v1/finance/investments")
    suspend fun createInvestment(@Body request: CreateInvestmentRequest): InvestmentEnvelope

    @PUT("v1/finance/investments/{id}")
    suspend fun updateInvestment(@Path("id") id: String, @Body request: CreateInvestmentRequest): InvestmentEnvelope

    @DELETE("v1/finance/investments/{id}")
    suspend fun deleteInvestment(@Path("id") id: String): OkResponse

    // 2. Grocery
    @GET("v1/grocery/master")
    suspend fun listMasterGroceryItems(): GroceryMasterListResponse

    @POST("v1/grocery/master")
    suspend fun createMasterGroceryItem(@Body request: CreateMasterItemRequest): GroceryMasterItemEnvelope

    @DELETE("v1/grocery/master/{id}")
    suspend fun deleteMasterGroceryItem(@Path("id") id: String): OkResponse

    @GET("v1/grocery/requirements")
    suspend fun listGroceryRequirements(@Query("month") month: String): GroceryRequirementsResponse

    @POST("v1/grocery/requirements")
    suspend fun createGroceryRequirement(@Body request: CreateGroceryRequirementRequest): GroceryRequirementEnvelope

    @PATCH("v1/grocery/requirements/{id}/done")
    suspend fun markGroceryDone(@Path("id") id: String): GroceryRequirementEnvelope

    @PATCH("v1/grocery/requirements/{id}/reopen")
    suspend fun reopenGroceryRequirement(@Path("id") id: String): GroceryRequirementEnvelope

    @DELETE("v1/grocery/requirements/{id}")
    suspend fun deleteGroceryRequirement(@Path("id") id: String): OkResponse

    // 3. Health Records & Fever Manager
    @GET("v1/health-records/profiles")
    suspend fun listHealthProfiles(): HealthProfilesResponse

    @POST("v1/health-records/profiles")
    suspend fun createHealthProfile(@Body request: CreateHealthProfileRequest): HealthProfileEnvelope

    @DELETE("v1/health-records/profiles/{id}")
    suspend fun deleteHealthProfile(@Path("id") id: String): OkResponse

    @GET("v1/health-records/profiles/{id}/measurements")
    suspend fun listHealthMeasurements(@Path("id") profileId: String): HealthMeasurementsResponse

    @POST("v1/health-records/profiles/{id}/measurements")
    suspend fun createHealthMeasurement(
        @Path("id") profileId: String,
        @Body request: CreateMeasurementRequest
    ): HealthMeasurementEnvelope

    @DELETE("v1/health-records/measurements/{id}")
    suspend fun deleteHealthMeasurement(@Path("id") measurementId: String): OkResponse

    @GET("v1/health-records/profiles/{id}/fever-logs")
    suspend fun listFeverLogs(@Path("id") profileId: String): FeverLogsResponse

    @POST("v1/health-records/profiles/{id}/fever-logs")
    suspend fun createFeverLog(
        @Path("id") profileId: String,
        @Body request: CreateFeverLogRequest
    ): FeverLogEnvelope

    @DELETE("v1/health-records/fever-logs/{id}")
    suspend fun deleteFeverLog(@Path("id") feverLogId: String): OkResponse

    // 4. Tours
    @GET("v1/tours")
    suspend fun listTours(): ToursListResponse

    @POST("v1/tours")
    suspend fun createTour(@Body request: CreateTourRequest): CreateTourResponse

    @GET("v1/tours/{id}")
    suspend fun getTourDetail(@Path("id") tourId: String): TourDetailResponse

    @DELETE("v1/tours/{id}")
    suspend fun deleteTour(@Path("id") tourId: String): OkResponse

    @POST("v1/tours/{id}/participants")
    suspend fun addTourParticipant(
        @Path("id") tourId: String,
        @Body request: AddParticipantRequest
    ): AddParticipantResponse

    @DELETE("v1/tours/{id}/participants/{participantId}")
    suspend fun deleteTourParticipant(
        @Path("id") tourId: String,
        @Path("participantId") participantId: String
    ): OkResponse

    @POST("v1/tours/{id}/expenses")
    suspend fun createTourExpense(
        @Path("id") tourId: String,
        @Body request: CreateTourExpenseRequest
    ): TourExpenseEnvelope

    @DELETE("v1/tours/{id}/expenses/{expenseId}")
    suspend fun deleteTourExpense(
        @Path("id") tourId: String,
        @Path("expenseId") expenseId: String
    ): OkResponse

    @GET("v1/tours/{id}/settlement")
    suspend fun getTourSettlement(@Path("id") tourId: String): TourSettlementResponse
}
