package com.sisindia.ai.android.di.components;

import com.sisindia.ai.android.features.dashboard.DashBoardViewModel;
import com.sisindia.ai.android.features.imagecapture.CaptureImageViewModel;
import com.sisindia.ai.android.features.imagecapture.CaptureVideoViewModel;
import com.sisindia.ai.android.features.login.number.LoginMobileNumberViewModel;
import com.sisindia.ai.android.features.login.otp.EnterOtpViewModel;
import com.sisindia.ai.android.features.nudges.NudgesDynamicViewModel;
import com.sisindia.ai.android.features.nudges.NudgesViewModel;
import com.sisindia.ai.android.features.onboard.OnBoardViewModel;
import com.sisindia.ai.android.features.predashboard.PreDashboardViewModel;
import com.sisindia.ai.android.features.rota.RotaViewModel;
import com.sisindia.ai.android.features.splash.SplashViewModel;
import com.sisindia.ai.android.features.videocall.VideoCallViewModel;

import org.jetbrains.annotations.NotNull;

import dagger.Subcomponent;

@Subcomponent
public interface ViewModelSubComponent {

    @NotNull DashBoardViewModel dashBoardViewModel();

    @NotNull OnBoardViewModel onBoardViewModel();

    @NotNull SplashViewModel splashViewViewModel();

    @NotNull LoginMobileNumberViewModel loginMobileNumberViewModel();

    @NotNull EnterOtpViewModel enterOtpViewModel();

    @NotNull CaptureVideoViewModel captureVideoVM();

//    @NotNull RotaViewModel dashBoardRotaViewModel();

//    @NotNull DashBoardUnitsViewModel dashBoardUnitsViewModel();

//    @NotNull PreDashboardViewModel preDashboardViewModel();

/*
    @NotNull EffortsViewModel effortsViewModel();

    @NotNull ResultsViewModel resultsViewModel();

    @NotNull ReviewInformationViewModel reviewInformationViewModel();

    @NotNull DayNightCheckViewModel dayCheckViewModel();

    @NotNull SitePostListViewModel prePostCheckViewModel();

    @NotNull PostCheckViewModel postCheckViewModel();

    @NotNull ScanGuardViewModel scanGuardViewModel();

    @NotNull QRScannerViewModel qRScannerViewModel();

    @NotNull GuardNotAvailableViewModel guardNotAvailableViewModel();

    @NotNull PostGuardScanViewModel postGuardScanViewModel();

    @NotNull GuardCheckScanSuccessViewModel guardCheckScanResultViewModel();

    @NotNull GuardPhotoEvaluationResultViewModel vmGuardPhotoEvaluationResultViewModel();

    @NotNull LiveImageCameraViewModel vmLiveImageCameraViewModel();

    @NotNull AddTaskViewModel vmAddTaskViewModel();

    @NotNull GuardTurnOutViewModel vmGuardTurnOutViewModel();

    @NotNull GuardAddRewardFineViewModel vmGuardDutyHistoryViewModel();

    @NotNull AddSignatureViewModel vmAddSignatureViewModel();

    @NotNull RotaComplianceViewModel vmRotaComplianceViewModel();

    @NotNull ComplianceDWMViewModel vmRotaCompDWMViewModel();

    @NotNull AddRewardFineViewModel vmAddRewardFineViewModel();

    @NotNull GuardSummaryViewModel vmAddGuardSummaryViewModel();

    @NotNull LoadFactorViewModel vmLoadFactorViewModel();

    @NotNull LoadFactorDWMViewModel vmLoadFactorDWMViewModel();

    @NotNull OtherTaskViewModel vmOtherTaskViewModel();

    @NotNull BillSubmissionViewModel vmBSViewModel();

    @NotNull AddGrievancesViewModel vmAddGrievancesViewModel();

    @NotNull AddGrievanceSelectGuardViewModel vmAddGrievancesGuardDetailsViewModel();

    @NotNull GuardGrievanceDetailsViewModel vmAddGrievancesDetailsViewModel();

    @NotNull RegisterCheckViewModel vmRegisterCheckViewModel();

    @NotNull BillCollectionViewModel vmBCViewModel();

    @NotNull ClientCoordinationViewModel vmCCRViewModel();

    @NotNull AudioRecordingViewModel vmAudioRecordingViewModel();

    @NotNull StrengthCheckViewModel vmStrengthCheckViewModel();

    @NotNull UnitDetailViewModel vmUnitDetailViewModel();

    @NotNull UnitGeneralViewModel vmUnitGeneralViewModel();

    @NotNull SelectSiteViewModel vmSelectSiteViewModel();

    @NotNull SelectReasonViewModel vmSelectReasonViewModel();

    @NotNull UnitStrengthViewModel vmStrengthViewModel();

    @NotNull UnitPostsViewModel vmPostsViewModel();

    @NotNull AddEditPostViewModel vmAddEditViewModel();

    @NotNull AddEquipmentViewModel vmAddEquipmentViewModel();

    @NotNull AILocationViewModel vmAILocationViewModel();

    @NotNull BillChecklistViewModel vmBillCheckListViewModel();

    @NotNull UnitAtRiskViewModel vmUARViewModel();

    @NotNull POAViewModel vmPOAViewModel();

    @NotNull GuardAvailableViewModel vmScanGuardQrViewModel();

    @NotNull ClosePOAViewModel vmClosePOAViewModel();

    @NotNull AddedGrievanceViewModel vmAddedGrievanceViewModel();

    @NotNull ReviewInformationDetailViewModel vmReviewInformationDetailViewModel();

    @NotNull AddSecurityRiskViewModel vmAddSecurityRiskViewModel();

    @NotNull ClientHandshakeViewModel vmHandshakeViewModel();

    @NotNull HandshakeFragViewModel vmHandshakeFragViewModel();

    @NotNull NotMetReasonsViewModel vmReasonViewModel();

    @NotNull AddClientViewModel vmAddClientViewModel();

    @NotNull ClientFeedbackViewModel vmClientFeedbackModel();

    @NotNull FeedbackOtpSheetViewModel vmFeedbackOTPModel();

    @NotNull SummaryHandshakeViewModel vmSummaryHandshake();

    @NotNull AddKitRequestViewModel vmAddKitRequestViewModel();

    @NotNull AddedKitRequestViewModel vmAddedKitRequestViewModel();

    @NotNull AKRViewModel vmAKRViewModel();

    @NotNull KitAssignedDistributedViewModel vmAssignDistributedModel();

    @NotNull KitReplaceViewModel vmKitReplaceViewModel();

    @NotNull BarrackListingViewModel vmBarrackListingViewModel();

    @NotNull BarrackInspectionViewModel vmBarrackInspectionViewModel();

    @NotNull BarrackInspectionHomeViewModel vmBIHomeViewModel();

    @NotNull BarrackStrengthViewModel vmBIStrengthViewModel();

    @NotNull BarrackOthersViewModel vmBIOthersViewModel();

    @NotNull BarrackMetLandlordViewModel vmBILandlordViewModel();

    @NotNull BarrackSpaceViewModel vmBISpaceViewModel();

    @NotNull BarrackTaggingViewModel vmBarrackTaggingViewModel();

    @NotNull SiteCheckListViewModel vmSiteCheckListViewModel();

    @NotNull PostCheckListViewModel vmPostCheckListViewModel();

    @NotNull DocumentCaptureViewModel vmDocumentCaptureViewModel();

    @NotNull IssueManagementViewModel vmIssueManagementViewModel();

    @NotNull ComplaintIssueManagementViewModel vmComplaintIssueManagementViewModel();

    @NotNull GrievanceIssueManagementViewModel vmGrievanceIssueManagementViewModel();

    @NotNull ImprovementPlanIssueManagementViewModel vmImprovementPlanIssueManagementViewModel();

    @NotNull CreateGrievanceIssueViewModel vmCreateGrievanceIssueViewModel();

    @NotNull IssueGrievanceViewDetail vmIssueGrievanceViewDetail();

    @NotNull ClientHandShakeAddComplaintViewModel vmClientHandShakeAddComplaint();

    @NotNull CreateComplaintIssueViewModel vmCreateComplaintIssueViewModel();

    @NotNull IssueComplaintViewDetail vmIssueComplaintViewDetail();

    @NotNull ComplaintStatusViewModel vmComplaintStatusViewModel();

    @NotNull RecruitmentViewModel vmRecruitment();

    @NotNull AddRecruitmentViewModel vmAddRecruitment();

    @NotNull PerformanceViewModel vmPerformance();

    @NotNull PerformanceResultsViewModel vmPerformanceResults();

    @NotNull ManualSyncViewModel vmManualSyncViewModel();

    @NotNull MonInputViewModel vmMonInputViewModel();

    */
/*@NotNull UnitRaisingHomeViewModel vmUnitRaisingHomeViewModel();

    @NotNull UnitRaisingOptionsViewModel vmRaisingOptionsViewModel();

    @NotNull UnitRaisingInsideOptionsViewModel vmRaisingInsideOptionViewModel();*//*


    @NotNull SelectTaskTypeViewModel vmSelectTaskTypeViewModel();

    @NotNull CreateTaskViewModel vmCreateTaskViewModel();

    @NotNull SelectBarrackViewModel vmSelectBarrackViewModel();

    @NotNull SelectSubTaskTypeViewModel vmSelectSubTaskTypeViewModel();

    @NotNull TimeLineViewModel vmTimeLineViewModel();

    @NotNull TodayTimeLineViewModel vmTodayTimeLineViewModel();

    @NotNull YesterDayTimeLineViewModel vmYesterDayTimeLineViewModel();

    @NotNull PerformanceEffortsViewModel vmPerformanceEffortsViewModel();

    @NotNull MyKpiViewModel vmMyKpiViewModel();

    @NotNull ConveyanceViewModel vmConveyanceViewModel();

    @NotNull MapRegistersViewModel vmMapRegistersViewModel();

    @NotNull SiteTaskSummaryViewModel vmSiteTaskSummaryViewModel();

    @NotNull SelfieViewModel vmSelfieViewModel();

    @NotNull ImprovementPlansViewModel vmImprovementPlansViewModel();

    @NotNull ImprovePoaListViewModel vmIPListViewModel();

    @NotNull CloseIPPoaViewModel vmCloseIPViewModel();

    @NotNull SelfServiceViewModel vmSelfServiceViewModel();

//    @NotNull ChatBotViewModel vmChatBotViewModel();

    @NotNull SalesReferenceViewModel vmSalesRefViewModel();

    @NotNull DynamicTaskViewModel vmDynamicViewModel();

    @NotNull GenericDashboardViewModel vmGenDashViewModel();

    @NotNull MaskDistributionViewModel vmMaskViewModel();

//    @NotNull VProtectAlarmViewModel vmVProtectViewModel();

    @NotNull EventsViewModel vmEventsViewModel();

    @NotNull DisbandmentViewModel vmDisbandment();

    @NotNull PractoTaskViewModel vmPractoTask();

    @NotNull PractoSheetViewModel vmPractoSheetTask();
*/

    @NotNull CaptureImageViewModel vmCaptureImageViewModel();

    @NotNull NudgesViewModel vmNudges();

    @NotNull NudgesDynamicViewModel vmDynamicNudges();

    @NotNull VideoCallViewModel vmVideoCall();

    @Subcomponent.Builder
    interface Builder {
        ViewModelSubComponent build();
    }
}
