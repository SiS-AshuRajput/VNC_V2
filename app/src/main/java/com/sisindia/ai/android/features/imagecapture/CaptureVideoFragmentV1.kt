package com.sisindia.ai.android.features.imagecapture

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Message
import android.speech.tts.TextToSpeech
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.droidcommons.preference.Prefs
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseFragment
import com.sisindia.ai.android.constants.IntentConstants.QUESTION_MASTER_ID
import com.sisindia.ai.android.constants.IntentConstants.VIDEO_CALL_SITE_ID
import com.sisindia.ai.android.constants.IntentConstants.VIDEO_CALL_TASK_ID
import com.sisindia.ai.android.constants.NavigationConstants
import com.sisindia.ai.android.constants.PrefConstants
import com.sisindia.ai.android.databinding.FragmentCaptureVideoBinding
import com.sisindia.ai.android.room.entities.AttachmentEntity
import com.sisindia.ai.android.utils.FileUtils
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.destination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.parceler.Parcels
import timber.log.Timber
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class CaptureVideoFragmentV1 : IopsBaseFragment() {

    lateinit var viewModel: CaptureVideoViewModel
    lateinit var binding: FragmentCaptureVideoBinding
    private var displayId: Int = -1
    private var lensFacing: Int = CameraSelector.LENS_FACING_BACK
    private var preview: Preview? = null
    private var imageCapture: ImageCapture? = null
    private var imageAnalyzer: ImageAnalysis? = null
    private var camera: Camera? = null
    lateinit var file: File

    //    private var isSelfieRequested = false
    private var isComingFirstTime = true
    private lateinit var selfieTimer: CountDownTimer

    private var tts: TextToSpeech? = null
    private var isTtsInitialized = false  // Flag to check if TTS is ready

    override fun getLayoutResource(): Int = R.layout.fragment_capture_video

    companion object {
        private const val RATIO_4_3_VALUE = 4.0 / 3.0
        private const val RATIO_16_9_VALUE = 16.0 / 9.0

        @JvmStatic
        fun newInstance(): CaptureVideoFragmentV1 {
            return CaptureVideoFragmentV1()
        }

        @JvmStatic
        fun newInstanceForVideo(item: AttachmentEntity,
                                question: String?,
                                questionId: Int,
                                taskId: Int,
                                siteId: Int): CaptureVideoFragmentV1 {
            val fragment = CaptureVideoFragmentV1()
            fragment.arguments = Bundle().apply {
                putBoolean("IsVideoCallRequest", true)
                putString("VNC_QUESTION", question ?: "")
                putInt(QUESTION_MASTER_ID, questionId)
                putInt(VIDEO_CALL_TASK_ID, taskId)
                putInt(VIDEO_CALL_SITE_ID, siteId)
                putParcelable(AttachmentEntity::class.java.simpleName, Parcels.wrap(item))
            }
            return fragment
        }
    }

    override fun extractBundle() {
        if (arguments != null && requireArguments().getBoolean("IsVideoCallRequest")) {
//            isSelfieRequested = true
            lensFacing = CameraSelector.LENS_FACING_FRONT

            if (requireArguments().containsKey(AttachmentEntity::class.java.simpleName)) {
                val item = Parcels.unwrap<AttachmentEntity>(requireArguments().getParcelable(
                    AttachmentEntity::class.java.simpleName))
                viewModel.itemObs.set(item)
            }

            if (requireArguments().containsKey("VNC_QUESTION")) {
                viewModel.obsVNCQuestion.set(requireArguments().getString("VNC_QUESTION")!!)
            }

            if (requireArguments().containsKey(QUESTION_MASTER_ID)) {
                viewModel.obsQuestionId.set(requireArguments().getInt(QUESTION_MASTER_ID))
            }

            if (requireArguments().containsKey(VIDEO_CALL_TASK_ID)) {
                viewModel.obsTaskId.set(requireArguments().getInt(VIDEO_CALL_TASK_ID))
            }

            if (requireArguments().containsKey(VIDEO_CALL_SITE_ID)) {
                viewModel.obsSideId.set(requireArguments().getInt(VIDEO_CALL_SITE_ID))
            }
        }
    }

    override fun initViewModel() {
        viewModel = ViewModelProvider(requireActivity(),
            viewModelFactory)[CaptureVideoViewModel::class.java]
    }

    override fun initViewBinding(inflater: LayoutInflater, container: ViewGroup): View {
        binding =
            bindFragmentView(layoutResource, inflater, container) as FragmentCaptureVideoBinding
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        binding.executePendingBindings()
        return binding.root
    }

    private val displayManager by lazy {
        requireContext().getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    }

    private val cameraExecutor = Executors.newSingleThreadExecutor()

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) = view?.let { view ->
            if (displayId == this@CaptureVideoFragmentV1.displayId) {
                //                Timber.d("Rotation changed: ${view.display.rotation}")
                imageCapture?.targetRotation = view.display.rotation
                imageAnalyzer?.targetRotation = view.display.rotation
            }
        } ?: Unit
    }

    override fun initViewState() {
        liveData.observe(this) { message: Message ->
            when (message.what) {
                NavigationConstants.START_AUTO_CAPTURE_TIMER -> {
                    val cameraFlag = message.obj as String
                    cameraFlag.let {
                        if (cameraFlag == "B" && lensFacing != CameraSelector.LENS_FACING_BACK) {
                            try {
                                lensFacing = CameraSelector.LENS_FACING_BACK
                                bindCameraUseCases()
                            } catch (exc: Exception) {
                                exc.printStackTrace()
                            }
                        }
                    }
                    speakText()
                    initSelfieTimer()
                }
                NavigationConstants.SAY_THANK_YOU -> {
                    speakText()
                    lifecycleScope.launch {
                        delay(1500)
                        message.what = NavigationConstants.OPEN_VIRTUAL_NC_TASK_REJECT
                        liveData.postValue(message)
                    }
                }
            }
        }
    }

    override fun onCreated() {
        activity?.let {
            file = viewModel.getTempFileForImageV2(it)
        }

        displayManager.registerDisplayListener(displayListener, null)
        binding.viewFinder.post {
            if (binding.viewFinder.display != null) displayId = binding.viewFinder.display.displayId
            updateCameraUi()
            bindCameraUseCases()
        }

        tts = TextToSpeech(activity) { status ->
            if (status == TextToSpeech.SUCCESS) {
//                val result = tts?.setLanguage(Locale.US)
                val result: Int? = if (Prefs.getBoolean(PrefConstants.IS_HINDI_SELECTED)) {
                    tts?.setLanguage(Locale("hi", "IN"))
                } else {
//                    tts?.setLanguage(Locale.ENGLISH)
                    tts?.setLanguage(Locale("en", "IN"))
                }

                if (result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    isTtsInitialized = true

                    speakText()

                    if (isComingFirstTime) {
                        isComingFirstTime = false
                        initSelfieTimer()
                    }
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateCameraUi()
    }

    /** Declare and bind preview, capture and analysis use cases */
    private fun bindCameraUseCases() {

        // Get screen metrics used to setup camera for full screen resolution
        val metrics = DisplayMetrics().also { binding.viewFinder.display.getRealMetrics(it) }
        val screenAspectRatio = aspectRatio(metrics.widthPixels, metrics.heightPixels)
        val rotation = binding.viewFinder.display.rotation

        // Bind the CameraProvider to the LifeCycleOwner
        val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            preview = Preview.Builder()
                // We request aspect ratio but no resolution
                .setTargetAspectRatio(screenAspectRatio)
                // Set initial target rotation
                .setTargetRotation(rotation).build()

            // Attach the viewfinder's surface provider to preview use case
            preview?.setSurfaceProvider(binding.viewFinder.surfaceProvider) //Todo : Note @Jafar its {Causing build fail: so removed null as parameter}

            // ImageCapture
            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                // We request aspect ratio but no resolution to match preview commonMasterData, but letting
                // CameraX optimize for whatever specific resolution best fits our use cases
                .setTargetAspectRatio(screenAspectRatio)
                // Set initial target rotation, we will have to call this again if rotation changes
                // during the lifecycle of this use case
                .setTargetRotation(rotation).setFlashMode(ImageCapture.FLASH_MODE_AUTO).build()

            // ImageAnalysis
            imageAnalyzer = ImageAnalysis.Builder()
                // We request aspect ratio but no resolution
                .setTargetAspectRatio(screenAspectRatio)
                // Set initial target rotation, we will have to call this again if rotation changes
                // during the lifecycle of this use case
                .setTargetRotation(rotation).build()

            // Must unbind the use-cases before rebinding them
            cameraProvider.unbindAll()

            try {
                camera = cameraProvider.bindToLifecycle(this,
                    cameraSelector,
                    preview,
                    imageCapture,
                    imageAnalyzer)
            } catch (exc: Exception) {
                Timber.d("Use case binding failed $exc")
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        if (abs(previewRatio - RATIO_4_3_VALUE) <= abs(previewRatio - RATIO_16_9_VALUE)) {
            return AspectRatio.RATIO_4_3
        }
        return AspectRatio.RATIO_16_9
    }

    /** Method used to re-draw the camera UI controls, called every time configuration changes. */
    private fun updateCameraUi() {

        // Listener for button used to capture photo
        /*binding.fabCapture.setOnClickListener {
            if (isSelfieRequested) {
                viewModel.selfieLoader.set(View.VISIBLE)
                captureSelfiePicture()
            } else {
                viewModel.isLoading.set(View.VISIBLE)
                captureOtherTaskPictures()
            }
        }*/

        binding.ivFlash.setOnClickListener {
            //camera is OFF
            if (camera?.cameraInfo?.torchState?.value == 0)
                camera?.cameraControl?.enableTorch(true)
            else
                camera?.cameraControl?.enableTorch(false)
        }

        /*binding.ivSelfieTimer.setOnClickListener {
            initSelfieTimer()
            binding.fabCapture.visibility = View.INVISIBLE
        }*/

        binding.ivSwitchLens.setOnClickListener {
            lensFacing =
                if (CameraSelector.LENS_FACING_BACK == lensFacing) CameraSelector.LENS_FACING_FRONT
                else CameraSelector.LENS_FACING_BACK
            try {
                // Only bind use cases if we can query a camera with this orientation
                //                CameraX.getCameraWithLensFacing(lensFacing)
                bindCameraUseCases()
            } catch (exc: Exception) {
                // Do nothing
            }
        }
    }

    private fun initSelfieTimer() {
        binding.tvSelfieTimer.visibility = View.VISIBLE
        val selfieTimer = object : CountDownTimer(10000, 1000) {
            override fun onTick(millis: Long) {
                binding.tvSelfieTimer.text =
                    "Wait : ${String.format("%02d", TimeUnit.MILLISECONDS.toSeconds(millis))}"
            }

            override fun onFinish() {
                binding.tvSelfieTimer.visibility = View.GONE
                captureSelfiePicture()
            }
        }
        selfieTimer.start()
    }

    private fun captureSelfiePicture() {
        imageCapture?.let { imageCapture ->
            if (activity != null && FileUtils.createOrExistsDir(FileUtils.getRootPathV2(activity))) {
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file)
                    .setMetadata(ImageCapture.Metadata()).build()

                imageCapture.takePicture(outputOptions, cameraExecutor, object :
                    ImageCapture.OnImageSavedCallback {
                    override fun onError(exc: ImageCaptureException) {
                        Timber.d("Photo capture failed: ${exc.message}")
                    }

                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        CoroutineScope(Dispatchers.IO).launch {
                            val compressedImageFile =
                                Compressor.compress(requireActivity(), file) {
                                    // default(format = Bitmap.CompressFormat.JPEG, quality = 65)
                                    default(format = Bitmap.CompressFormat.WEBP, quality = 75)
                                    destination(file)
                                }
                            viewModel.onSelfieImageCaptured(compressedImageFile)
                        }
                    }
                })
            }
        }
    }

    private fun captureOtherTaskPictures() {

        // Get a stable reference of the modifiable image capture use case
        imageCapture?.let { imageCapture ->
            // Create output file to hold the image
//                    if (FileUtils.createOrExistsDir(FileUtils.DIR_ROOT)) {
            if (FileUtils.createOrExistsDir(FileUtils.getRootPathV2(activity))) {
                // Setup image capture metadata
                val metadata = ImageCapture.Metadata().apply {
                    // Mirror image when using the front camera
                    isReversedHorizontal = lensFacing == CameraSelector.LENS_FACING_FRONT
                }

                // Create output options object which contains file + metadata
                val outputOptions = ImageCapture.OutputFileOptions.Builder(file)
                    .setMetadata(metadata).build()

                // Setup image capture listener which is triggered after photo has been taken
                imageCapture.takePicture(outputOptions, cameraExecutor, object :
                    ImageCapture.OnImageSavedCallback {
                    override fun onError(exc: ImageCaptureException) {
                        Timber.d("Photo capture failed: ${exc.message}")
                    }

                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                        // val savedUri = output.savedUri ?: Uri.fromFile(file)
                        CoroutineScope(Dispatchers.IO).launch {
                            val compressedImageFile =
                                Compressor.compress(requireActivity(), file) {
                                    default(format = Bitmap.CompressFormat.WEBP,
                                        quality = 75)
                                    // default(format = Bitmap.CompressFormat.JPEG, quality = 70)
                                    destination(file)
                                }
                            viewModel.onImageCaptured(compressedImageFile)
                        }
                    }
                })
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelRunningTimer()
    }

    private fun cancelRunningTimer() {
        if (::selfieTimer.isInitialized) {
            selfieTimer.cancel()
        }
    }

    private fun speakText() {
        if (!isTtsInitialized) {
            Toast.makeText(activity, "TTS not ready", Toast.LENGTH_SHORT).show()
            return
        }

        val result: Int? = if (Prefs.getBoolean(PrefConstants.IS_HINDI_SELECTED)) {
            tts?.setLanguage(Locale("hi", "IN"))
        } else {
            tts?.setLanguage(Locale("en", "IN"))
        }

        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(activity, "Language not supported or missing data", Toast.LENGTH_SHORT).show()
            // Optionally prompt user to install language data
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
            startActivity(intent)
        } else {
            tts?.speak(viewModel.obsVNCQuestion.get(), TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    override fun onDestroyView() {
        tts?.stop()
        tts?.shutdown()
        cameraExecutor.shutdown()
        displayManager.unregisterDisplayListener(displayListener)
        super.onDestroyView()
    }

}