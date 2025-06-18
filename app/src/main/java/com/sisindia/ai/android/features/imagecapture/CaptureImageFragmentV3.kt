package com.sisindia.ai.android.features.imagecapture

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.sisindia.ai.android.R
import com.sisindia.ai.android.base.IopsBaseFragment
import com.sisindia.ai.android.databinding.FragmentImageCaptureV3Binding
import com.sisindia.ai.android.utils.FileUtils
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.destination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class CaptureImageFragmentV3 : IopsBaseFragment() {

    lateinit var viewModel: CaptureImageViewModel
    lateinit var binding: FragmentImageCaptureV3Binding
    private var displayId: Int = -1
    private var lensFacing: Int = CameraSelector.LENS_FACING_BACK
    private var preview: Preview? = null
    private var imageCapture: ImageCapture? = null
    private var imageAnalyzer: ImageAnalysis? = null
    private var camera: Camera? = null
    lateinit var file: File

    override fun getLayoutResource(): Int = R.layout.fragment_image_capture_v3

    companion object {
        private const val RATIO_4_3_VALUE = 4.0 / 3.0
        private const val RATIO_16_9_VALUE = 16.0 / 9.0

        @JvmStatic
        fun newInstance(): CaptureImageFragmentV3 {
            return CaptureImageFragmentV3()
        }
    }

    override fun extractBundle() {
        lensFacing = CameraSelector.LENS_FACING_FRONT
    }

    override fun initViewModel() {
        viewModel = ViewModelProvider(requireActivity(),
            viewModelFactory)[CaptureImageViewModel::class.java]
    }

    override fun initViewBinding(inflater: LayoutInflater, container: ViewGroup): View {
        binding =
            bindFragmentView(layoutResource, inflater, container) as FragmentImageCaptureV3Binding
        binding.vm = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        binding.executePendingBindings()
        return binding.root
    }

    private val displayManager by lazy {
        requireContext().getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    }

    /** Blocking camera operations are performed using this executor */
    private val cameraExecutor = Executors.newSingleThreadExecutor()

    /**
     * We need a display listener for orientation changes that do not trigger a configuration
     * change, for example if we choose to override commonMasterData change in manifest or for 180-degree
     * orientation changes.
     */
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = Unit
        override fun onDisplayRemoved(displayId: Int) = Unit
        override fun onDisplayChanged(displayId: Int) = view?.let { view ->
            if (displayId == this@CaptureImageFragmentV3.displayId) {
                imageCapture?.targetRotation = view.display.rotation
                imageAnalyzer?.targetRotation = view.display.rotation
            }
        } ?: Unit
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Shut down our background executor
        cameraExecutor.shutdown()
        // Unregister the broadcast receivers and listeners
        displayManager.unregisterDisplayListener(displayListener)
    }

    override fun initViewState() {}

    override fun onCreated() {
        file = viewModel.getTempFileForImageV2(activity)
        // Every time the orientation of device changes, update rotation for use cases
        displayManager.registerDisplayListener(displayListener, null)
        // Wait for the views to be properly laid out
        binding.viewFinder.post {
            // Keep track of the display in which this view is attached
            if (binding.viewFinder.display != null) displayId = binding.viewFinder.display.displayId
            // Build UI controls
            updateCameraUi()
            // Bind use cases
            bindCameraUseCases()
        }
    }

    /**
     * Inflate camera controls and update the UI manually upon commonMasterData changes to avoid removing
     * and re-adding the view finder from the view hierarchy; this provides a seamless rotation
     * transition on devices that support it.
     *
     * NOTE: The flag is supported starting in Android 8 but there still is a small flash on the
     * screen for devices that run Android 9 or below.
     */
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

    /**
     *  [androidx.camera.core.ImageAnalysisConfig] requires enum value of
     *  [androidx.camera.core.AspectRatio]. Currently it has values of 4:3 & 16:9.
     *
     *  Detecting the most suitable ratio for dimensions provided in @params by counting absolute
     *  of preview ratio to one of the provided values.
     *
     *  @param width - preview width
     *  @param height - preview height
     *  @return suitable aspect ratio
     */
    private fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        if (abs(previewRatio - RATIO_4_3_VALUE) <= abs(previewRatio - RATIO_16_9_VALUE)) {
            return AspectRatio.RATIO_4_3
        }
        return AspectRatio.RATIO_16_9
    }

    /** Method used to re-draw the camera UI controls, called every time configuration changes. */
    private fun updateCameraUi() {

        binding.fabCapture.setOnClickListener {
            viewModel.isLoading.set(View.VISIBLE)
            captureOtherTaskPictures()
        }

        binding.ivFlash.setOnClickListener {
            if (camera?.cameraInfo?.torchState?.value == 0)
                camera?.cameraControl?.enableTorch(true)
            else
                camera?.cameraControl?.enableTorch(false)
        }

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

    private fun captureOtherTaskPictures() {

        imageCapture?.let { imageCapture ->
            if (FileUtils.createOrExistsDir(FileUtils.getRootPathV2(activity))) {
                val metadata = ImageCapture.Metadata().apply {
//                    isReversedHorizontal = lensFacing == CameraSelector.LENS_FACING_FRONT
                    isReversedHorizontal = false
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
}