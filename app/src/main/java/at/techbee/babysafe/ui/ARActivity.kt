package at.techbee.babysafe.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.preference.PreferenceManager
import at.techbee.babysafe.R
import at.techbee.babysafe.data.BabyDanger
import at.techbee.babysafe.databinding.ActivityArBinding
import at.techbee.babysafe.model.BabysafeModel
import at.techbee.babysafe.objectdetection.ObjectDotAnimator
import at.techbee.babysafe.objectdetection.ObjectDotGraphic
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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
    private lateinit var model: BabysafeModel
    private lateinit var checklistItemAdapter: ChecklistItemAdapter
    private var currentDetectedObjectList = listOf<BabyDanger>()

    private var cameraPermissionDeniedDialog: AlertDialog? = null


    private var settings: SharedPreferences? = null
    private var ignoreBanned = false
    private var ignoreUnlocked = false

    private var unlockAllDialogShownInSession = false

    private val localModel: LocalModel = LocalModel.Builder().setAssetFilePath("custom_models/object_labeler.tflite").build()
    //private var customObjectDetectorOptions: CustomObjectDetectorOptions? = null
    //private var targetResolution: Size? = null


    companion object {
        private const val TAG = "CameraXSourcePreview"
        private const val PERMISSION_REQUEST_CAMERA = 1
        const val SETTING_IGNORE_BANNED = "setting_ignore_banned"
        const val SETTING_IGNORE_UNLOCKED = "setting_ignore_unlocked"
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        setTheme(MainActivity.getUserTheme(this))
        settings = PreferenceManager.getDefaultSharedPreferences(this)
        ignoreBanned = settings?.getBoolean(SETTING_IGNORE_BANNED, false) ?: false
        ignoreUnlocked = settings?.getBoolean(SETTING_IGNORE_UNLOCKED, false) ?: false


        super.onCreate(savedInstanceState)

        binding = ActivityArBinding.inflate(layoutInflater)
        setContentView(binding.root)
        BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_HIDDEN    // initially the bottom sheet is hidden

        model = ViewModelProvider(this)[BabysafeModel::class.java]

        binding.arChecklistRecycler.setHasFixedSize(false)
        checklistItemAdapter = ChecklistItemAdapter(this, model)
        binding.arChecklistRecycler.adapter = checklistItemAdapter
        //binding.arChecklistRecycler.scheduleLayoutAnimation()

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), PERMISSION_REQUEST_CAMERA)

        binding.arClose.setOnClickListener {
            onBackPressed()
        }

        binding.arInfo.setOnClickListener {
            showFirstTimeDialog()
        }

        binding.arSettings.setOnClickListener {
            checklistItemAdapter.submitList(null)
            BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_EXPANDED
        }

        binding.arIgnoreBanned.isChecked = ignoreBanned
        binding.arIgnoreBanned.setOnCheckedChangeListener { _, checked ->
            ignoreBanned = checked
            settings?.edit()?.putBoolean(SETTING_IGNORE_BANNED, checked)?.apply()
        }

        binding.arIgnoreUnlocked.isChecked = ignoreUnlocked
        binding.arIgnoreUnlocked.setOnCheckedChangeListener { _, checked ->
            ignoreUnlocked = checked
            settings?.edit()?.putBoolean(SETTING_IGNORE_UNLOCKED, checked)?.apply()
        }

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
    }


    public override fun onResume() {
        super.onResume()
        startCameraXSource()

        model.babyDangersCurrentlyDisplayed.observe(this) {

            if(it.isNullOrEmpty())
                return@observe

            if(!currentDetectedObjectList.containsAll(it)) {
                currentDetectedObjectList = it

                if(ignoreUnlocked && model.babyDangersUnlocked.containsAll(it)) {
                    BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_COLLAPSED
                    checklistItemAdapter.submitList(it)
                }
                else if(ignoreBanned && model.babyDangersBanned.containsAll(it)) {
                    BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_COLLAPSED
                    checklistItemAdapter.submitList(it)
                } else {
                    checklistItemAdapter.submitList(null)
                    BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_HIDDEN
                    checklistItemAdapter.submitList(it)
                    BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_HALF_EXPANDED
                    binding.arChecklistRecycler.scheduleLayoutAnimation()
                    it.forEach { unlockedBabyDanger ->
                        model.udpateDangerUnlocked(unlockedBabyDanger)
                    }
                }
                showUnlockAllIfApplicable()
                checklistItemAdapter.notifyDataSetChanged()    // workaround as otherwise adapter won't refresh the view correctly
                //cameraXSource?.stop()
            } else {
                // if the same objects are detected, we show the collapsed bottom sheet
                BottomSheetBehavior.from(binding.arBottomSheet).state = BottomSheetBehavior.STATE_COLLAPSED
            }
        }

        BottomSheetBehavior.from(binding.arBottomSheet).addBottomSheetCallback(object: BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                if(newState == BottomSheetBehavior.STATE_HIDDEN || newState == BottomSheetBehavior.STATE_COLLAPSED)
                    startCameraXSource()
                else
                    cameraXSource?.stop()

                when(newState) {
                    BottomSheetBehavior.STATE_EXPANDED -> {
                        binding.arDragUp.visibility = View.GONE
                        binding.arDragUpText.visibility = View.GONE
                        binding.arDragDown.visibility = View.VISIBLE
                        binding.arDragDownText.visibility = View.VISIBLE
                    }
                    BottomSheetBehavior.STATE_COLLAPSED -> {
                        binding.arDragUp.visibility = View.VISIBLE
                        binding.arDragUpText.visibility = View.VISIBLE
                        binding.arDragDown.visibility = View.GONE
                        binding.arDragDownText.visibility = View.GONE
                    }
                    else -> {
                        binding.arDragUp.visibility = View.VISIBLE
                        binding.arDragUpText.visibility = View.VISIBLE
                        binding.arDragDown.visibility = View.VISIBLE
                        binding.arDragDownText.visibility = View.VISIBLE
                    }
                }
            }
            override fun onSlide(bottomSheet: View, slideOffset: Float) {  }

        })
    }



    override fun onPause() {
        super.onPause()
        cameraXSource?.stop()
        model.babyDangersCurrentlyDisplayed.removeObservers(this)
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
        if(requestCode == PERMISSION_REQUEST_CAMERA
            && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                cameraPermissionDeniedDialog?.dismiss()
                showFirstTimeDialog()
        }
        else if(requestCode == PERMISSION_REQUEST_CAMERA
            && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_DENIED) {
            showCameraPermissionDeniedDialog()
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun onDetectionTaskSuccess(results: List<DetectedObject>) {
        binding.arGraphicOverlay.setCameraInfo(cameraXSource!!)
        binding.arGraphicOverlay.clear()
        Log.v(TAG, "Number of object been detected: " + results.size)
        val babyDangers = mutableListOf<BabyDanger>()
        results.forEach { detectedObject ->
            if(detectedObject.labels.isEmpty())
                return@forEach

            detectedObject.labels.forEach { label ->
                babyDangers.addAll(BabyDanger.getDangersForObjectId(label.index))
            }

            val animator = ObjectDotAnimator(binding.arGraphicOverlay)
            val graphic = ObjectDotGraphic(binding.arGraphicOverlay, detectedObject, animator)

            if(babyDangers.isNotEmpty())                      // only show the dot if we recognized an object that we actually know
                binding.arGraphicOverlay.add(graphic)
            //animator.start()
        }
        if(model.babyDangersCurrentlyDisplayed.value?.containsAll(babyDangers) == false
            || BottomSheetBehavior.from(binding.arBottomSheet).state == BottomSheetBehavior.STATE_COLLAPSED
            || BottomSheetBehavior.from(binding.arBottomSheet).state == BottomSheetBehavior.STATE_HIDDEN) {                    // only if NOT all baby dangers are contained in the currently displayed list OR if the bottom sheet is hidden, we will update it

                // move banned dangers to the end
            val currentBabyDangersBanned = model.babyDangersBanned.filter { babyDangers.contains(it) }
            babyDangers.removeAll(currentBabyDangersBanned)
            babyDangers.addAll(currentBabyDangersBanned)

            if(!model.babyDangersUnlocked.containsAll(babyDangers))                                         // Show a Toast if new Dangers were unlocked!
                Toast.makeText(this, R.string.ar_toast_new_dangers_unlocked, Toast.LENGTH_SHORT).show()

            model.babyDangersCurrentlyDisplayed.postValue(babyDangers)
        }
            /*
        graphicOverlay!!.add(
            InferenceInfoGraphic(
                graphicOverlay!!
            )
        )
         */

        binding.arGraphicOverlay.postInvalidate()
    }

    private fun onDetectionTaskFailure(e: Exception) {
        binding.arGraphicOverlay.clear()
        binding.arGraphicOverlay.postInvalidate()
        Log.w("detectionTask", "Failed to process. Error: \n$e")
    }

    private fun startCameraXSource() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            cameraXSource?.start()
        else {
            showCameraPermissionDeniedDialog()
        }

    }

    /**
     * Shows a dialog with some information why the camera permission is required.
     * If the user declines, he is returned to the main activity.
     * If he clicks the positive button, he is forwarded to the permission screen for this app in the android settings.
     */
    private fun showCameraPermissionDeniedDialog() {
        if(cameraPermissionDeniedDialog == null)
            cameraPermissionDeniedDialog = MaterialAlertDialogBuilder(this)
                .setView(R.layout.dialog_camera_denied)
                .setPositiveButton(R.string.dialog_camera_permission_denied_permissions_button) { _, _ ->
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    val uri: Uri = Uri.fromParts("package", packageName, null)
                    intent.data = uri
                    startActivity(intent)
                }
                .setNegativeButton(R.string.dialog_camera_permission_denied_return_button) { _, _ ->
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                    startActivity(intent)
                }.create()
        if(cameraPermissionDeniedDialog?.isShowing == false)
            cameraPermissionDeniedDialog?.show()
    }

    /**
     * Shows a dialog with some info how to use the camera and AR functionality
     */
    private fun showFirstTimeDialog() {
        MaterialAlertDialogBuilder(this)
                .setView(R.layout.dialog_ar_first_time)
                .setPositiveButton(R.string.close) { _, _ ->
                    startCameraXSource()
                }.show()
    }

    /**
     * Show a dialog to allow the user to unlock all dangers once 70 % is reached.
     */
    private fun showUnlockAllIfApplicable() {

        if(!unlockAllDialogShownInSession     // show dialog only once per session
            && model.babyDangersUnlocked.size.toFloat() / BabyDanger.values().size.toFloat() in BabysafeModel.UNLOCK_ALL_THRESHOLD.. 0.99F ) {

            MaterialAlertDialogBuilder(this)
                .setView(R.layout.dialog_unlock_all)
                .setPositiveButton(R.string.checklist_unlock_button) { _, _ ->
                    BabyDanger.values().forEach {
                        model.udpateDangerUnlocked(it)
                    }
                }
                .setNeutralButton(R.string.cancel, null)
                .show()

            unlockAllDialogShownInSession = true
        }
    }
}