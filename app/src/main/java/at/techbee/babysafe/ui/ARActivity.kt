package at.techbee.babysafe.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import at.techbee.babysafe.databinding.ActivityArBinding
import at.techbee.babysafe.model.BabysafeModel
import at.techbee.babysafe.objectdetection.ObjectDotAnimator
import at.techbee.babysafe.objectdetection.ObjectDotGraphic
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.mlkit.common.model.LocalModel
import com.google.mlkit.vision.camera.CameraSourceConfig
import com.google.mlkit.vision.camera.CameraXSource
import com.google.mlkit.vision.camera.DetectionTaskCallback
import com.google.mlkit.vision.objects.DetectedObject
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.objects.custom.CustomObjectDetectorOptions


/** Live preview demo app for ML Kit APIs using CameraXSource API.  */
class ARActivity :
    AppCompatActivity(),
    ActivityCompat.OnRequestPermissionsResultCallback {
    private var cameraXSource: CameraXSource? = null
    private var customObjectDetectorOptions: CustomObjectDetectorOptions? = null
    private lateinit var binding: ActivityArBinding


    //private var customObjectDetectorOptions: CustomObjectDetectorOptions? = null
    //private var targetResolution: Size? = null

    companion object {
        private const val TAG = "CameraXSourcePreview"
        private const val PERMISSION_REQUESTS = 1
        private val localModel: LocalModel = LocalModel.Builder().setAssetFilePath("custom_models/object_labeler.tflite").build()
        //LocalModel.Builder().setAssetFilePath("custom_models/efficientnet_lite4_fp32_2.tflite").build()
        //LocalModel.Builder().setAssetFilePath("custom_models/lite-model_imagenet_mobilenet_v3_large_100_224_classification_5_metadata_1.tflite").build()

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")
        binding = ActivityArBinding.inflate(layoutInflater)
        setContentView(binding.root)
        BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_HIDDEN

        val model = ViewModelProvider(this).get(BabysafeModel::class.java)

        binding.arClose.setOnClickListener {
            onBackPressed()
        }
    }


    public override fun onResume() {
        super.onResume()

        customObjectDetectorOptions = CustomObjectDetectorOptions.Builder(localModel)
            .setDetectorMode(CustomObjectDetectorOptions.STREAM_MODE)
            .enableClassification()
            //.enableMultipleObjects()
            .setClassificationConfidenceThreshold(0.9f)
            .setMaxPerObjectLabelCount(3)
            .build()


        val objectDetector: ObjectDetector = ObjectDetection.getClient(customObjectDetectorOptions!!)
        val detectionTaskCallback: DetectionTaskCallback<List<DetectedObject>> =
            DetectionTaskCallback<List<DetectedObject>> { detectionTask ->
                detectionTask
                    .addOnSuccessListener { results -> onDetectionTaskSuccess(results) }
                    .addOnFailureListener { e -> onDetectionTaskFailure(e) }
            }

        val builder: CameraSourceConfig.Builder = CameraSourceConfig.Builder(applicationContext, objectDetector, detectionTaskCallback)
            .setFacing(CameraSourceConfig.CAMERA_FACING_BACK)

        cameraXSource = CameraXSource(builder.build(), binding.arPreviewView)            //needUpdateGraphicOverlayImageSourceInfo = true

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), PERMISSION_REQUESTS)
        } else {
            cameraXSource?.start()
        }
    }



    override fun onPause() {
        super.onPause()
        cameraXSource?.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraXSource?.stop()

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        Log.i(TAG, "Permission granted!")
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), PERMISSION_REQUESTS)
            return
        } else {
            cameraXSource?.start()
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun onDetectionTaskSuccess(results: List<DetectedObject>) {
        binding.arGraphicOverlay.setCameraInfo(cameraXSource!!)
        binding.arGraphicOverlay.clear()
        Log.v(TAG, "Number of object been detected: " + results.size)
        results.forEach { detectedObject ->
            if(detectedObject.labels.isEmpty())
                return@forEach
            if(detectedObject.labels.firstOrNull()?.confidence?:0F < 0.5F)
                return@forEach
            val animator = ObjectDotAnimator(binding.arGraphicOverlay)
            val graphic = ObjectDotGraphic(binding.arGraphicOverlay, detectedObject, animator)

            binding.arGraphicOverlay.add(graphic)
            //animator.start()
        }
        /*
        graphicOverlay!!.add(
            InferenceInfoGraphic(
                graphicOverlay!!
            )
        )
         */

        binding.arGraphicOverlay.setOnTouchListener { view, motionEvent ->

            cameraXSource?.let { binding.arGraphicOverlay.setCameraInfo(it) }

            results.forEach { detectedObject ->
                if(detectedObject.labels.isEmpty())
                    return@forEach
                if(detectedObject.labels.firstOrNull()?.confidence?:0F < 0.5F)
                    return@forEach
                val rectOnScreen = binding.arGraphicOverlay.translateRect(detectedObject.boundingBox)
                if(rectOnScreen.contains(motionEvent.rawX, motionEvent.rawY)) {
                    Log.d("Touch", "Touch on boundingBox detected")
                    //binding.arBottomSheetText1.text = detectedObject.labels.firstOrNull()?.text
                    //binding.arBottomSheetText2.text = (detectedObject.labels.firstOrNull()?.confidence?: 0F * 100).toString()
                    BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_HALF_EXPANDED
                    return@setOnTouchListener true
                }
            }
            return@setOnTouchListener false
        }


        binding.arGraphicOverlay.postInvalidate()
    }

    private fun onDetectionTaskFailure(e: Exception) {
        binding.arGraphicOverlay.clear()
        binding.arGraphicOverlay.postInvalidate()
        Log.w("detectionTask", "Failed to process. Error: \n$e")
    }
}