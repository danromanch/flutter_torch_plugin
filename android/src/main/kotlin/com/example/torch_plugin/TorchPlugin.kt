package com.example.torch_plugin

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

class TorchPlugin : FlutterPlugin, MethodCallHandler {
    private lateinit var channel: MethodChannel
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var isTorchOn = false

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, "torch_plugin")
        channel.setMethodCallHandler(this)
        cameraManager =
            binding.applicationContext.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = findBackCameraWithFlash()
    }

    override fun onMethodCall(call: MethodCall, result: Result) {
        when (call.method) {
            "onLight" -> {
                setTorch(true)
                result.success(null)
            }
            "offLight" -> {
                setTorch(false)
                result.success(null)
            }
            "toggleLight" -> {
                setTorch(!isTorchOn)
                result.success(null)
            }
            else -> result.notImplemented()
        }
    }

    private fun findBackCameraWithFlash(): String? =
        try {
            cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) ==
                    CameraCharacteristics.LENS_FACING_BACK
            }
        } catch (_: CameraAccessException) {
            null
        }

    private fun setTorch(enabled: Boolean) {
        val id = cameraId ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                cameraManager.setTorchMode(id, enabled)
                isTorchOn = enabled
            }
        } catch (_: CameraAccessException) {
            // flashlight unavailable or in use by another app
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }
}
