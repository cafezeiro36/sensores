package com.example.listadetarefas

import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager

/**
 * AudioHelper
 *
 * Classe utilitária responsável por toda a lógica de detecção de saídas de áudio
 * do dispositivo Wear OS, conforme descrito no Trabalho Prático.
 *
 * Funcionalidades:
 *  - Verificar se uma determinada saída de áudio (alto-falante interno ou
 *    fone Bluetooth A2DP) está disponível.
 *  - Registrar/cancelar um callback para detectar dinamicamente quando
 *    dispositivos de áudio são conectados ou desconectados.
 */
class AudioHelper(private val context: Context) {

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    // Guarda o callback registrado para que possamos cancelá-lo depois.
    private var deviceCallback: AudioDeviceCallback? = null

    /**
     * Verifica se uma saída de áudio do tipo informado está disponível.
     *
     * @param type Tipo do dispositivo de áudio. Ex.:
     *  - [AudioDeviceInfo.TYPE_BUILTIN_SPEAKER] -> alto-falante integrado
     *  - [AudioDeviceInfo.TYPE_BLUETOOTH_A2DP]  -> fone Bluetooth conectado
     * @return true se o dispositivo do tipo informado estiver disponível.
     */
    fun audioOutputAvailable(type: Int): Boolean {
        // Se o dispositivo não tem suporte a saída de áudio, retorna falso.
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_AUDIO_OUTPUT)) {
            return false
        }

        return audioManager
            .getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .any { it.type == type }
    }

    /**
     * Indica se há um alto-falante integrado disponível no dispositivo.
     */
    fun isSpeakerAvailable(): Boolean =
        audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)

    /**
     * Indica se há um fone de ouvido Bluetooth (A2DP) conectado.
     */
    fun isBluetoothHeadsetConnected(): Boolean =
        audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

    /**
     * Registra um callback para detecção dinâmica de dispositivos de áudio.
     * Conforme o Trabalho Prático, isso permite reagir quando um fone
     * Bluetooth é conectado ou desconectado em tempo real.
     *
     * @param onBluetoothConnected    chamado quando um fone Bluetooth é conectado.
     * @param onBluetoothDisconnected chamado quando um fone Bluetooth é desconectado.
     */
    fun registerDeviceCallback(
        onBluetoothConnected: () -> Unit,
        onBluetoothDisconnected: () -> Unit
    ) {
        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesAdded(addedDevices)
                if (isBluetoothHeadsetConnected()) {
                    // Um fone de ouvido Bluetooth acabou de ser conectado.
                    onBluetoothConnected()
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesRemoved(removedDevices)
                if (!isBluetoothHeadsetConnected()) {
                    // Um fone de ouvido Bluetooth não está mais conectado.
                    onBluetoothDisconnected()
                }
            }
        }
        deviceCallback = callback
        audioManager.registerAudioDeviceCallback(callback, null)
    }

    /**
     * Cancela o registro do callback de dispositivos de áudio.
     * Deve ser chamado no ciclo de vida da Activity (ex.: onDestroy)
     * para evitar vazamentos de memória.
     */
    fun unregisterDeviceCallback() {
        deviceCallback?.let { audioManager.unregisterAudioDeviceCallback(it) }
        deviceCallback = null
    }
}
