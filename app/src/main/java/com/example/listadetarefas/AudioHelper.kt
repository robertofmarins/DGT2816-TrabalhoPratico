package com.example.listadetarefas

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.content.pm.PackageManager

class AudioHelper(private val context: Context) {

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /**
     * Verifica se um tipo específico de saída de áudio está disponível.
     * Tipos comuns para Wear OS:
     * - AudioDeviceInfo.TYPE_BUILTIN_SPEAKER (Alto-falante interno)
     * - AudioDeviceInfo.TYPE_BLUETOOTH_A2DP (Fone/Headset Bluetooth)
     */
    fun audioOutputAvailable(type: Int): Boolean {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_AUDIO_OUTPUT)) {
            return false
        }

        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return devices.any { it.type == type }
    }

    /**
     * Retorna se existe qualquer saída de áudio conectada (alto-falante ou fone Bluetooth).
     */
    fun hasAnyAudioOutput(): Boolean {
        return audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) ||
               audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
    }
}
