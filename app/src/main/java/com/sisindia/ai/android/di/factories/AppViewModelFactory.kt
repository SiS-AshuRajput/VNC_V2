package com.sisindia.ai.android.di.factories

//import com.sisindia.ai.android.features.chatbot.ChatBotViewModel
import androidx.collection.ArrayMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sisindia.ai.android.di.components.ViewModelSubComponent
import com.sisindia.ai.android.features.dashboard.DashBoardViewModel
import com.sisindia.ai.android.features.imagecapture.CaptureImageViewModel
import com.sisindia.ai.android.features.imagecapture.CaptureVideoViewModel
import com.sisindia.ai.android.features.login.number.LoginMobileNumberViewModel
import com.sisindia.ai.android.features.login.otp.EnterOtpViewModel
import com.sisindia.ai.android.features.nudges.NudgesDynamicViewModel
import com.sisindia.ai.android.features.nudges.NudgesViewModel
import com.sisindia.ai.android.features.onboard.OnBoardViewModel
import com.sisindia.ai.android.features.rota.RotaViewModel
import com.sisindia.ai.android.features.splash.SplashViewModel
import com.sisindia.ai.android.features.videocall.VideoCallViewModel
import java.util.concurrent.Callable
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppViewModelFactory @Inject
constructor(viewModelSubComponent: ViewModelSubComponent) : ViewModelProvider.Factory {
    private val creators: ArrayMap<Class<*>, Callable<out ViewModel>> = ArrayMap()

    init {

        creators[OnBoardViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.onBoardViewModel() }

        creators[DashBoardViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.dashBoardViewModel() }

        creators[SplashViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.splashViewViewModel() }

        creators[LoginMobileNumberViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.loginMobileNumberViewModel() }

        creators[EnterOtpViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.enterOtpViewModel() }

        creators[CaptureVideoViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.captureVideoVM() }

        /*creators[RotaViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.dashBoardRotaViewModel() }*/

        /*creators[DashBoardUnitsViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.dashBoardUnitsViewModel() }

        creators[PreDashboardViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.preDashboardViewModel() }*/

        /*    creators[ScanGuardViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.scanGuardViewModel() }

            creators[QRScannerViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.qRScannerViewModel() }

            creators[GuardNotAvailableViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.guardNotAvailableViewModel() }

            creators[PostGuardScanViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.postGuardScanViewModel() }

            creators[GuardCheckScanSuccessViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.guardCheckScanResultViewModel() }

            creators[GuardPhotoEvaluationResultViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmGuardPhotoEvaluationResultViewModel() }

            creators[AddTaskViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddTaskViewModel() }

            creators[GuardTurnOutViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmGuardTurnOutViewModel() }

            creators[GuardAddRewardFineViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmGuardDutyHistoryViewModel() }

            creators[AddSignatureViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddSignatureViewModel() }

            creators[RotaComplianceViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmRotaComplianceViewModel() }

            creators[ComplianceDWMViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmRotaCompDWMViewModel() }

            creators[AddRewardFineViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddRewardFineViewModel() }

            creators[GuardSummaryViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddGuardSummaryViewModel() }

            creators[AddGrievancesViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddGrievancesViewModel() }

            creators[AddGrievanceSelectGuardViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddGrievancesGuardDetailsViewModel() }

            creators[GuardGrievanceDetailsViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddGrievancesDetailsViewModel() }

            creators[RegisterCheckViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmRegisterCheckViewModel() }

            creators[LoadFactorViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmLoadFactorViewModel() }

            creators[LoadFactorDWMViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmLoadFactorDWMViewModel() }

            creators[OtherTaskViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmOtherTaskViewModel() }

            creators[BillSubmissionViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBSViewModel() }

            creators[BillCollectionViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBCViewModel() }

            creators[ClientCoordinationViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmCCRViewModel() }

            creators[AudioRecordingViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAudioRecordingViewModel() }

            creators[StrengthCheckViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmStrengthCheckViewModel() }

            creators[UnitDetailViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmUnitDetailViewModel() }

            creators[UnitGeneralViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmUnitGeneralViewModel() }

            creators[SelectSiteViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmSelectSiteViewModel() }

            creators[SelectReasonViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmSelectReasonViewModel() }

            creators[LiveImageCameraViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmLiveImageCameraViewModel() }

            creators[UnitStrengthViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmStrengthViewModel() }

            creators[UnitPostsViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmPostsViewModel() }

            creators[AddEditPostViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddEditViewModel() }

            creators[AddEquipmentViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddEquipmentViewModel() }

            creators[BillChecklistViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBillCheckListViewModel() }

            creators[AILocationViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAILocationViewModel() }

            creators[UnitAtRiskViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmUARViewModel() }

            creators[POAViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmPOAViewModel() }

            creators[GuardAvailableViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmScanGuardQrViewModel() }

            creators[ClosePOAViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmClosePOAViewModel() }

            creators[AddedGrievanceViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddedGrievanceViewModel() }

            creators[ReviewInformationDetailViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmReviewInformationDetailViewModel() }

            creators[AddSecurityRiskViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddSecurityRiskViewModel() }

            creators[ClientHandshakeViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmHandshakeViewModel() }

            creators[HandshakeFragViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmHandshakeFragViewModel() }

            creators[NotMetReasonsViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmReasonViewModel() }

            creators[AddClientViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddClientViewModel() }

            creators[ClientFeedbackViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmClientFeedbackModel() }

            creators[FeedbackOtpSheetViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmFeedbackOTPModel() }

            creators[SummaryHandshakeViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmSummaryHandshake() }

            creators[AddKitRequestViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddKitRequestViewModel() }

            creators[AddedKitRequestViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddedKitRequestViewModel() }

            creators[AKRViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAKRViewModel() }

            creators[KitAssignedDistributedViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAssignDistributedModel() }

            creators[KitReplaceViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmKitReplaceViewModel() }

            creators[BarrackListingViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBarrackListingViewModel() }

            creators[BarrackInspectionViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBarrackInspectionViewModel() }

            creators[BarrackInspectionHomeViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBIHomeViewModel() }

            creators[BarrackStrengthViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBIStrengthViewModel() }

            creators[BarrackOthersViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBIOthersViewModel() }

            creators[BarrackMetLandlordViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBILandlordViewModel() }

            creators[BarrackSpaceViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBISpaceViewModel() }

            creators[BarrackTaggingViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmBarrackTaggingViewModel() }

            creators[SiteCheckListViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmSiteCheckListViewModel() }

            creators[PostCheckListViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmPostCheckListViewModel() }

            creators[DocumentCaptureViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmDocumentCaptureViewModel() }

            creators[IssueManagementViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmIssueManagementViewModel() }

            creators[ComplaintIssueManagementViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmComplaintIssueManagementViewModel() }

            creators[GrievanceIssueManagementViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmGrievanceIssueManagementViewModel() }

            creators[ImprovementPlanIssueManagementViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmImprovementPlanIssueManagementViewModel() }

            creators[CreateGrievanceIssueViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmCreateGrievanceIssueViewModel() }

            creators[IssueGrievanceViewDetail::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmIssueGrievanceViewDetail() }

            creators[ClientHandShakeAddComplaintViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmClientHandShakeAddComplaint() }

            creators[CreateComplaintIssueViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmCreateComplaintIssueViewModel() }

            creators[IssueComplaintViewDetail::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmIssueComplaintViewDetail() }

            creators[ComplaintStatusViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmComplaintStatusViewModel() }

            creators[RecruitmentViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmRecruitment() }

            creators[AddRecruitmentViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmAddRecruitment() }

            creators[PerformanceViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmPerformance() }

            creators[PerformanceResultsViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmPerformanceResults() }

            creators[ManualSyncViewModel::class.java] =
                Callable<ViewModel> { viewModelSubComponent.vmManualSyncViewModel() }*/

        creators[CaptureImageViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.vmCaptureImageViewModel() }

        /* creators[MonInputViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmMonInputViewModel() }

         creators[SelectTaskTypeViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSelectTaskTypeViewModel() }

         creators[CreateTaskViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmCreateTaskViewModel() }

         creators[SelectBarrackViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSelectBarrackViewModel() }

         creators[SelectSubTaskTypeViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSelectSubTaskTypeViewModel() }

         creators[TimeLineViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmTimeLineViewModel() }

         creators[YesterDayTimeLineViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmYesterDayTimeLineViewModel() }

         creators[TodayTimeLineViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmTodayTimeLineViewModel() }

         creators[PerformanceEffortsViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmPerformanceEffortsViewModel() }

         creators[MyKpiViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmMyKpiViewModel() }

         creators[ConveyanceViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmConveyanceViewModel() }

         creators[MapRegistersViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmMapRegistersViewModel() }

         creators[SiteTaskSummaryViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSiteTaskSummaryViewModel() }

         creators[SelfieViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSelfieViewModel() }

         creators[ImprovementPlansViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmImprovementPlansViewModel() }

         creators[ImprovePoaListViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmIPListViewModel() }

         creators[CloseIPPoaViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmCloseIPViewModel() }

         creators[SelfServiceViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSelfServiceViewModel() }

         creators[SalesReferenceViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmSalesRefViewModel() }

         creators[DynamicTaskViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmDynamicViewModel() }

         creators[GenericDashboardViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmGenDashViewModel() }

         creators[MaskDistributionViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmMaskViewModel() }

         creators[EventsViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmEventsViewModel() }

         creators[DisbandmentViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmDisbandment() }

         creators[PractoTaskViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmPractoTask() }

         creators[PractoSheetViewModel::class.java] =
             Callable<ViewModel> { viewModelSubComponent.vmPractoSheetTask() }*/

        creators[NudgesViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.vmNudges() }

        creators[NudgesDynamicViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.vmDynamicNudges() }

        creators[VideoCallViewModel::class.java] =
            Callable<ViewModel> { viewModelSubComponent.vmVideoCall() }
    }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        var creator = creators[modelClass]
        if (creator == null) {
            for ((key, value) in creators) {
                if (modelClass.isAssignableFrom(key)) {
                    creator = value
                    break
                }
            }
        }
        if (creator == null) {
            throw IllegalArgumentException("Unknown model. class $modelClass")
        }
        try {
            return creator.call() as T
        } catch (e: Exception) {
            throw RuntimeException(e)
        }
    }
}