package com.example.listadetarefas

import android.content.Context
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var audioHelper: AudioHelper
    private lateinit var audioManager: AudioManager
    private var tts: TextToSpeech? = null
    
    private lateinit var txtAudioStatus: TextView
    private lateinit var listTasks: ListView
    private lateinit var btnAction: Button

    private val tasks = arrayOf(
        "Alerta: Evacuar Prédio A",
        "Refeitório: Manutenção 14h",
        "Uso Obrigatório de EPI",
        "Alerta: Ventos Fortes",
        "Mensagem do Supervisor"
    )

    private var selectedTask: String? = null
    private var isTtsInitialized = false

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            super.onAudioDevicesAdded(addedDevices)
            updateAudioStatusUI()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            super.onAudioDevicesRemoved(removedDevices)
            updateAudioStatusUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        audioHelper = AudioHelper(this)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        tts = TextToSpeech(this, this)

        txtAudioStatus = findViewById(R.id.txt_audio_status)
        listTasks = findViewById(R.id.list_tasks)
        btnAction = findViewById(R.id.btn_action)

        // Configurar a ListView com itens personalizados e estilo de cartão
        val adapter = ArrayAdapter(this, R.layout.list_item_task, R.id.txt_task_title, tasks)
        listTasks.adapter = adapter

        // Ao clicar em um item da lista, selecione-o e fornece feedback visual rápido
        listTasks.setOnItemClickListener { parent, view, position, id ->
            selectedTask = tasks[position]
            Toast.makeText(this, "Selecionado: ${selectedTask}", Toast.LENGTH_SHORT).show()
        }

        // Ao clicar no botão, executar a ação dependendo da disponibilidade de áudio
        btnAction.setOnClickListener {
            if (audioHelper.hasAnyAudioOutput()) {
                readSelectedTask()
            } else {
                Toast.makeText(this, getString(R.string.tts_no_device_warning), Toast.LENGTH_LONG).show()
                openBluetoothSettings()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Registrar callback dinâmico para fones Bluetooth e outros dispositivos
        audioManager.registerAudioDeviceCallback(audioDeviceCallback, null)
        updateAudioStatusUI()
    }

    override fun onPause() {
        super.onPause()
        // Desenvolver melhor prática: liberar listener quando fora de foco
        audioManager.unregisterAudioDeviceCallback(audioDeviceCallback)
    }

    override fun onDestroy() {
        if (tts != null) {
            tts?.stop()
            tts?.shutdown()
        }
        super.onDestroy()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("pt", "BR"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, getString(R.string.tts_init_failed), Toast.LENGTH_SHORT).show()
            } else {
                isTtsInitialized = true
            }
        } else {
            Toast.makeText(this, getString(R.string.tts_init_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateAudioStatusUI() {
        val hasSpeaker = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
        val hasBluetooth = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

        when {
            hasBluetooth -> {
                txtAudioStatus.text = "${getString(R.string.audio_status_title)} ${getString(R.string.status_bluetooth)}"
                txtAudioStatus.setTextColor(getColor(R.color.accent_teal))
                btnAction.text = getString(R.string.btn_read_alert)
            }
            hasSpeaker -> {
                txtAudioStatus.text = "${getString(R.string.audio_status_title)} ${getString(R.string.status_speaker)}"
                txtAudioStatus.setTextColor(getColor(R.color.white))
                btnAction.text = getString(R.string.btn_read_alert)
            }
            else -> {
                txtAudioStatus.text = "${getString(R.string.audio_status_title)} ${getString(R.string.status_none)}"
                txtAudioStatus.setTextColor(getColor(R.color.accent_magenta))
                btnAction.text = getString(R.string.btn_connect_bluetooth)
            }
        }
    }

    private fun readSelectedTask() {
        val textToSpeak = selectedTask ?: "Nenhum alerta selecionado. Por favor toque em um item da lista acima."
        if (isTtsInitialized) {
            Toast.makeText(this, getString(R.string.tts_speaking), Toast.LENGTH_SHORT).show()
            tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "DomaTTSID")
        } else {
            Toast.makeText(this, getString(R.string.tts_init_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun openBluetoothSettings() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("EXTRA_CONNECTION_ONLY", true)
            putExtra("EXTRA_CLOSE_ON_CONNECT", true)
            putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao abrir configurações de Bluetooth", Toast.LENGTH_SHORT).show()
        }
    }
}
