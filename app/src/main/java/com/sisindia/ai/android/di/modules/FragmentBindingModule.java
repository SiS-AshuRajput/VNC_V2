package com.sisindia.ai.android.di.modules;

import com.droidcommons.dagger.qualifier.FragmentScoped;
import com.sisindia.ai.android.features.imagecapture.CaptureImageFragmentV2;
import com.sisindia.ai.android.features.imagecapture.CaptureImageFragmentV3;
import com.sisindia.ai.android.features.imagecapture.CaptureVideoFragmentV1;
import com.sisindia.ai.android.features.imagecapture.PreviewImageFragmentV2;
import com.sisindia.ai.android.features.login.number.LoginMobileNumberFragment;
import com.sisindia.ai.android.features.login.otp.EnterOtpFragment;
import com.sisindia.ai.android.features.nudges.NudgesDashboardFragment;
import com.sisindia.ai.android.features.selfie.SelfiePreviewFragmentV2;
import com.sisindia.ai.android.features.splash.SplashFragment;

import dagger.Module;
import dagger.android.ContributesAndroidInjector;

@Module
public abstract class FragmentBindingModule {

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SplashFragment bindSplashFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract LoginMobileNumberFragment bindLoginMobileNumberFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract EnterOtpFragment bindEnterOtpFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract CaptureVideoFragmentV1 bindVideoFragV1();

    /*@ContributesAndroidInjector
    @FragmentScoped
    abstract RotaFragment bindDashBoardRotaFragment();*/

    /*@ContributesAndroidInjector
    @FragmentScoped
    abstract DashBoardUnitsFragment bindDashBoardUnitsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract PreDashboardFragment bindPreDashboardFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract EffortsFragment bindEffortsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ResultsFragment bindResultsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GuardScanSuccessFragment bindGuardCheckScanResultFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GuardPhotoEvaluationResultFragment bindGuardPhotoEvaluationResultFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SelectTaskFragment bindGSelectTaskFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract CaptureImageFragment bindBarcodeDetectionFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract LiveImageRenderFragment bindLiveImageRenderFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract CreateTaskFragment bindAddDayCheckFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GuardAddRewardFineFragment bindGuardDutyHistoryFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract AddSignatureFragment bindAddSignatureFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ComplianceDayWeekMonthFragment bindCompDayWeekMonthFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SelectGuardForAddGrievanceFragment bindAddGrievancesGuardDetailsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GuardGrievanceDetailFragment bindAddGrievancesDetailsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract LoadFactorVPFragment bindLFDayWeekMonthFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract UnitGeneralFragment bindGeneralFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract UnitStrengthFragment bindStrengthFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract UnitPostsFragment bindPostsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract AddEquipmentBottomSheet bindAddEquipmentFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract AILocationFragment bindAiLocationFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BillChecklistBottomSheet bindBillChecklistFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GuardAvailableFragment bindScanGuardQrFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GuardNotAvailableFragment bindGuardNotAvailableFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract UnitAtRiskFragment bindUARFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ReviewInformationGrievanceFragment bindReviewInformationPagerFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ClientHandshakeFragment bindHandshakeFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ClientFeedbackFragment bindClientFeedbackFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SummaryOfHandshakeFragment bindSummaryHandshakeFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract AKRFragment bindAKRFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract KitAssignedDistributedFragment bindAssignDistributeFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract KitReplaceFragment bindKitReplaceFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BarrackListingFragment bindBarrackListingFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BarrackInspectionHomeFragment bindBIHomeFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BarrackStrengthFragment bindBIStrengthFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BarrackOthersFragment bindBIOthersFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BarrackMetLandlordFragment bindBIMetLandlordFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract BarrackSpaceFragment bindBISpaceFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract IssueManagementFragment issueManagementFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract GrievanceIssueManagementFragment grievanceIssueManagementFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ComplaintIssueManagementFragment complaintIssueManagementFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ImprovementPlanIssueManagementFragment improvementPlanIssueManagementFragmentI();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ClientHandShakeAddComplaintFragment clientHandShakeAddComplaintFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ReviewInformationComplaintFragment bindReviewInformationComplaintFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract RecruitmentFragment recruitmentFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract PerformanceFragment performanceFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract PerformanceResultsFragment performanceResultsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract PerformanceEffortsFragment performanceEffortsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ManualSyncFragment bindManualSyncFragment();*/

    @ContributesAndroidInjector
    @FragmentScoped
    abstract CaptureImageFragmentV2 bindCaptureImageFragmentV2();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract PreviewImageFragmentV2 bindPreviewImageFragmentV2();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract CaptureImageFragmentV3 bindCaptureV3();

    /*@ContributesAndroidInjector
    @FragmentScoped
    abstract TimeLineFragment bindTimeLineFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract TodayTimeLineFragment bindTodayDayTimeLineFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract YesterDayTimeLineFragment bindYesterDayTimeLineFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract MyKpiFragment bindMyKpiFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ConveyanceFragment bindConveyanceFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SiteTaskSummaryFragment bindSiteTaskSummaryFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ImprovementPlansFragment bindImprovementPlansFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract PlansOfActionFragment bindPOAFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract ConveyanceMonthlyFragment bindConveyanceMonthlyFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SelfServiceFragment bindSelfServiceFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract IncentiveFragment bindIncentiveFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SalesReferenceFragment bindSalesRefFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract MaskDistributionFragment bindMaskDistFragment();*/

    @ContributesAndroidInjector
    @FragmentScoped
    abstract SelfiePreviewFragmentV2 bindSelfiePreviewFragment();

    /*@ContributesAndroidInjector
    @FragmentScoped
    abstract EventsFragment bindEventsFragment();

    @ContributesAndroidInjector
    @FragmentScoped
    abstract DisbandmentFragment bindDisbandFragment();*/

    @ContributesAndroidInjector
    @FragmentScoped
    abstract NudgesDashboardFragment bindNudgesDashFragment();
}